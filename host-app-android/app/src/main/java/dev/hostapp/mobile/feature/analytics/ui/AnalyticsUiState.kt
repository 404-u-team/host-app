package dev.hostapp.mobile.feature.analytics.ui

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary

/** Базовое состояние экрана аналитики. */
enum class AnalyticsMode {
    /** Первая загрузка: скелетон, если она длится дольше 300 мс. */
    LOADING,
    /** Данные есть. */
    CONTENT,
    /** `total = 0` — показываем пустое состояние вместо героя. */
    EMPTY,
    /** Первая загрузка не удалась, показывать нечего. */
    ERROR,
    /** 403: сводка по всем заявкам недоступна роли. */
    FORBIDDEN,
}

/**
 * Состояние вкладки «Аналитика».
 *
 * [summary] и [referenceNames] переживают неудачное обновление — данные не стираются.
 * [firstLoadError] показывается вместо контента, [refreshError] — снэкбаром поверх старых цифр.
 * [updatedAtLabel] — локальное время последнего успешного ответа, «10:42».
 */
data class AnalyticsUiState(
    val mode: AnalyticsMode = AnalyticsMode.LOADING,
    val summary: AnalyticsSummary? = null,
    val referenceNames: Map<String, String> = emptyMap(),
    val refreshing: Boolean = false,
    val firstLoadError: ErrorBanner? = null,
    val refreshError: ErrorBanner? = null,
    val updatedAtLabel: String? = null,
    val refreshSucceeded: Boolean = false,
)
