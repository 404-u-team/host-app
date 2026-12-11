package dev.hostapp.mobile.feature.analytics.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsRepository
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * Сводная аналитика поверх [AnalyticsRepository].
 *
 * Вкладка грузится лениво: `init` ничего не запрашивает, первый запрос уходит
 * из [ensureLoaded] при открытии раздела. Справочник ОС нужен только для подписей
 * разбивки, поэтому грузится параллельно и best effort — его ошибка не скрывает сводку.
 *
 * Неудачное обновление не стирает уже показанные данные: они переживают
 * [AnalyticsUiState.refreshing] и ошибка уходит в [AnalyticsUiState.refreshError].
 */
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: AnalyticsRepository,
    private val referencesRepository: ReferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AnalyticsUiState())
    val state: StateFlow<AnalyticsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Первая загрузка уже запускалась: повторный `ensureLoaded` из `init`/рекомпозиции — no-op. */
    private var started = false

    /** Первый запрос только при открытии раздела; `retry` после ошибки — отдельный вход. */
    fun ensureLoaded() {
        if (started) return
        loadFirst()
    }

    /**
     * Pull-to-refresh: при пустом состоянии ведёт себя как [retry],
     * иначе показывает индикатор поверх старых цифр и не стирает их при ошибке.
     */
    fun refresh() {
        if (loadJob?.isActive == true || _state.value.refreshing) return
        if (_state.value.summary == null) {
            loadFirst()
            return
        }
        refreshContent()
    }

    /** Повторная первая загрузка после [AnalyticsMode.ERROR]. */
    fun retry() {
        if (loadJob?.isActive == true) return
        loadFirst()
    }

    fun onRefreshErrorShown() = _state.update { it.copy(refreshError = null) }

    fun onRefreshSuccessShown() = _state.update { it.copy(refreshSucceeded = false) }

    private fun loadFirst() {
        started = true
        _state.update { current ->
            current.copy(
                mode = AnalyticsMode.LOADING,
                refreshing = false,
                firstLoadError = null,
                refreshError = null,
                refreshSucceeded = false,
            )
        }
        loadJob = viewModelScope.launch {
            val (result, names) = loadSummaryAndReferences()
            result.fold(
                onSuccess = { summary ->
                    _state.update { current ->
                        current.copy(
                            mode = if (summary.total > 0) AnalyticsMode.CONTENT else AnalyticsMode.EMPTY,
                            summary = summary,
                            referenceNames = names,
                            refreshing = false,
                            firstLoadError = null,
                            refreshError = null,
                            updatedAtLabel = nowLabel(),
                        )
                    }
                },
                onFailure = { error ->
                    val appError = error.asAppError()
                    _state.update { current ->
                        if (appError is AppError.Forbidden) {
                            current.copy(
                                mode = AnalyticsMode.FORBIDDEN,
                                refreshing = false,
                                firstLoadError = null,
                                refreshError = null,
                            )
                        } else {
                            current.copy(
                                mode = AnalyticsMode.ERROR,
                                refreshing = false,
                                firstLoadError = appError.toBanner(),
                            )
                        }
                    }
                },
            )
        }
    }

    private fun refreshContent() {
        _state.update { current ->
            current.copy(refreshing = true, refreshError = null, refreshSucceeded = false)
        }
        loadJob = viewModelScope.launch {
            val (result, names) = loadSummaryAndReferences()
            result.fold(
                onSuccess = { summary ->
                    _state.update { current ->
                        current.copy(
                            mode = if (summary.total > 0) AnalyticsMode.CONTENT else AnalyticsMode.EMPTY,
                            summary = summary,
                            // Пустой справочник не должен затирать уже показанные подписи.
                            referenceNames = names.ifEmpty { current.referenceNames },
                            refreshing = false,
                            refreshError = null,
                            refreshSucceeded = true,
                            updatedAtLabel = nowLabel(),
                        )
                    }
                },
                onFailure = { error ->
                    val appError = error.asAppError()
                    _state.update { current ->
                        if (appError is AppError.Forbidden) {
                            // Права могли отозвать между запросами: экран переходит в 403.
                            current.copy(
                                mode = AnalyticsMode.FORBIDDEN,
                                refreshing = false,
                                firstLoadError = null,
                                refreshError = null,
                            )
                        } else {
                            // Старые summary и referenceNames остаются на месте.
                            current.copy(
                                refreshing = false,
                                refreshError = appError.toBanner(),
                            )
                        }
                    }
                },
            )
        }
    }

    /** Сводка и справочник параллельно; справочник best effort — его ошибка даёт пустой map. */
    private suspend fun loadSummaryAndReferences(): Pair<Result<AnalyticsSummary>, Map<String, String>> =
        coroutineScope {
            val summaryDeferred = async { repository.summary() }
            val namesDeferred = async {
                referencesRepository.list().getOrNull()
                    .orEmpty()
                    .associate { it.code to it.name }
            }
            summaryDeferred.await() to namesDeferred.await()
        }

    private fun nowLabel(): String = LocalTime.now().format(TIME_FORMAT)

    private companion object {
        val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
