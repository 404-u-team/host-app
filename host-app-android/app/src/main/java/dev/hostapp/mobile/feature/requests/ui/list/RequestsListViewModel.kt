package dev.hostapp.mobile.feature.requests.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestsQuery
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterDraft
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterEvent
import dev.hostapp.mobile.feature.requests.ui.RequestsFilters
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import dev.hostapp.mobile.feature.requests.ui.RequestsSegment
import dev.hostapp.mobile.feature.requests.ui.toArchiveFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Состояние списка заявок поверх [RequestsRepository].
 *
 * Первая страница грузится в `init`, поиск дебаунсится на [QUERY_DEBOUNCE_MS],
 * сегмент «Активные | Архив | Все» превращается в `archive`-фильтр запроса.
 * Фильтры листа живут в [RequestsFilters] и применяются только по событию
 * [RequestsFilterEvent.Apply]; справочник ОС подгружается при открытии листа.
 * Ошибки не стирают уже показанный список: они уходят в [RequestsListUiState.banner].
 */
@HiltViewModel
class RequestsListViewModel @Inject constructor(
    private val repository: RequestsRepository,
    private val referencesRepository: ReferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RequestsListUiState())
    val state: StateFlow<RequestsListUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var queryJob: Job? = null
    private var referencesJob: Job? = null

    /** Номер актуального запроса первой страницы: результаты устаревших запросов игнорируются. */
    private var generation = 0

    /** Последняя успешно загруженная страница (нужна для `loadMore`). */
    private var loadedPage = 0

    init {
        loadFirstPage()
    }

    fun onQueryChange(value: String) {
        if (_state.value.query == value) return
        _state.update { it.copy(query = value) }
        queryJob?.cancel()
        queryJob = viewModelScope.launch {
            delay(QUERY_DEBOUNCE_MS)
            loadFirstPage()
        }
    }

    fun onSegmentChange(segment: RequestsSegment) {
        if (_state.value.segment == segment) return
        queryJob?.cancel()
        _state.update { it.copy(segment = segment) }
        loadFirstPage()
    }

    fun onRefresh() {
        queryJob?.cancel()
        loadFirstPage(refreshing = true)
    }

    fun onRetry() {
        queryJob?.cancel()
        loadFirstPage()
    }

    fun onLoadMore() {
        val current = _state.value
        if (!current.canLoadMore || current.loadingMore || current.refreshing) return
        if (current.mode == RequestsListMode.LOADING || current.mode == RequestsListMode.ERROR) return
        if (loadJob?.isActive == true) return

        val nextPage = loadedPage + 1
        val requestGeneration = generation
        _state.update { it.copy(loadingMore = true, canLoadMore = false, banner = null) }
        loadJob = viewModelScope.launch {
            applyResult(repository.list(queryFor(nextPage)), append = true, requestGeneration = requestGeneration)
        }
    }

    /** Единая точка входа для событий листа фильтров. */
    fun onFilterEvent(event: RequestsFilterEvent) {
        when (event) {
            RequestsFilterEvent.Open -> openFilters()
            RequestsFilterEvent.Dismiss -> _state.update {
                it.copy(filterSheet = it.filterSheet.copy(open = false))
            }
            RequestsFilterEvent.Apply -> applyFilters()
            RequestsFilterEvent.Reset -> resetFilters()
            RequestsFilterEvent.RetryReferences -> loadReferences()
            is RequestsFilterEvent.Update -> _state.update {
                it.copy(filterSheet = it.filterSheet.copy(draft = event.draft))
            }
        }
    }

    private fun openFilters() {
        _state.update { current ->
            current.copy(
                filterSheet = current.filterSheet.copy(
                    open = true,
                    draft = RequestsFilterDraft.of(current.filters),
                ),
            )
        }
        loadReferencesIfNeeded()
    }

    private fun applyFilters() {
        val sheet = _state.value.filterSheet
        if (!sheet.draft.isValid) return
        _state.update { current ->
            current.copy(
                filters = sheet.draft.toFilters(),
                filterSheet = current.filterSheet.copy(open = false),
            )
        }
        queryJob?.cancel()
        loadFirstPage()
    }

    /** «Сбросить» очищает и фильтры, и поиск, закрывает лист и грузит список заново. */
    private fun resetFilters() {
        queryJob?.cancel()
        _state.update { current ->
            current.copy(
                query = "",
                filters = RequestsFilters(),
                filterSheet = current.filterSheet.copy(
                    open = false,
                    draft = RequestsFilterDraft(),
                ),
            )
        }
        loadFirstPage()
    }

    private fun loadReferencesIfNeeded() {
        val sheet = _state.value.filterSheet
        if (sheet.references.isNotEmpty() || sheet.referencesLoading) return
        loadReferences()
    }

    private fun loadReferences() {
        if (_state.value.filterSheet.referencesLoading) return
        _state.update { current ->
            current.copy(
                filterSheet = current.filterSheet.copy(
                    referencesLoading = true,
                    referencesError = null,
                ),
            )
        }
        referencesJob?.cancel()
        referencesJob = viewModelScope.launch {
            referencesRepository.list().fold(
                onSuccess = { references ->
                    _state.update { current ->
                        current.copy(
                            filterSheet = current.filterSheet.copy(
                                references = references.filter { it.enabled },
                                referencesLoading = false,
                                referencesError = null,
                            ),
                        )
                    }
                },
                onFailure = {
                    // Справочник не критичен: остальные фильтры остаются доступны,
                    // а в секции ОС показываем сообщение и кнопку «Повторить».
                    _state.update { current ->
                        current.copy(
                            filterSheet = current.filterSheet.copy(
                                referencesLoading = false,
                                referencesError = REFERENCES_ERROR,
                            ),
                        )
                    }
                },
            )
        }
    }

    private fun loadFirstPage(refreshing: Boolean = false) {
        loadJob?.cancel()
        val requestGeneration = ++generation
        _state.update { current ->
            val keepList = refreshing && current.items.isNotEmpty()
            current.copy(
                mode = if (keepList) current.mode else RequestsListMode.LOADING,
                refreshing = keepList,
                loadingMore = false,
                // Пока грузится новая выборка, догружать старую нельзя.
                canLoadMore = if (keepList) current.canLoadMore else false,
                banner = null,
            )
        }
        loadJob = viewModelScope.launch {
            applyResult(
                repository.list(queryFor(page = 0)),
                append = false,
                requestGeneration = requestGeneration,
            )
        }
    }

    private fun applyResult(result: Result<Paged<Request>>, append: Boolean, requestGeneration: Int) {
        // Пока запрос летел, выборку могли сменить: устаревший ответ не должен затирать состояние.
        if (requestGeneration != generation) return
        val paged = result.getOrNull()
        if (paged != null) {
            loadedPage = paged.page
            val items = if (append) {
                (_state.value.items + paged.items).distinctBy { it.id }
            } else {
                paged.items.distinctBy { it.id }
            }
            _state.update { current ->
                current.copy(
                    items = items,
                    mode = if (items.isEmpty()) RequestsListMode.EMPTY else RequestsListMode.NORMAL,
                    banner = null,
                    refreshing = false,
                    loadingMore = false,
                    // `last` — единственный надёжный признак конца; пустая страница тоже конец.
                    canLoadMore = !paged.last && paged.items.isNotEmpty(),
                )
            }
            return
        }
        val banner = (result.exceptionOrNull()?.asAppError() ?: AppError.Unknown()).toBanner()
        _state.update { current ->
            current.copy(
                // Список уже показан — оставляем его и показываем плашку; иначе экран ошибки.
                mode = if (current.items.isEmpty()) RequestsListMode.ERROR else RequestsListMode.NORMAL,
                banner = banner,
                refreshing = false,
                loadingMore = false,
                // Неудачная догрузка не должна навсегда запретить повторную попытку.
                canLoadMore = append || current.canLoadMore,
            )
        }
    }

    private fun queryFor(page: Int): RequestsQuery {
        val current = _state.value
        val filters = current.filters
        return RequestsQuery(
            q = current.query.trim().ifEmpty { null },
            referenceId = filters.referenceId,
            status = filters.status,
            urgent = if (filters.urgentOnly) true else null,
            priority = filters.priority,
            tag = filters.tag.trim().ifEmpty { null },
            archive = current.segment.toArchiveFilter(),
            cpu = filters.cpu,
            // Оператор без числа ничего не фильтрует — не отправляем его.
            cpuOp = filters.cpuOp.takeIf { filters.cpu != null },
            sort = filters.sort,
            direction = filters.direction,
            page = page,
            size = PAGE_SIZE,
        )
    }

    companion object {
        const val QUERY_DEBOUNCE_MS = 300L
        const val PAGE_SIZE = 20
        const val REFERENCES_ERROR = "Не удалось загрузить список ОС"
    }
}
