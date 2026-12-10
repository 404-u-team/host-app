package dev.hostapp.mobile.feature.requests.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestsQuery
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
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
 * Ошибки не стирают уже показанный список: они уходят в [RequestsListUiState.banner].
 */
@HiltViewModel
class RequestsListViewModel @Inject constructor(
    private val repository: RequestsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RequestsListUiState())
    val state: StateFlow<RequestsListUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var queryJob: Job? = null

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
        return RequestsQuery(
            q = current.query.trim().ifEmpty { null },
            archive = current.segment.toArchiveFilter(),
            page = page,
            size = PAGE_SIZE,
        )
    }

    companion object {
        const val QUERY_DEBOUNCE_MS = 300L
        const val PAGE_SIZE = 20
    }
}
