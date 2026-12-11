package dev.hostapp.mobile.feature.analytics

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsBucket
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsMode
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsUiState

/**
 * Канонические данные аналитики для тестов и скриншотов.
 * Цифры совпадают с `design/content.json`: 68 заявок, 14 активных, 54 в архиве,
 * 7 срочных, средний CPU 6,4. Разбивки в сумме дают 68.
 */

private fun bucket(key: String?, count: Long) = AnalyticsBucket(key = key, count = count)

fun sampleAnalyticsSummary(): AnalyticsSummary = AnalyticsSummary(
    total = 68,
    active = 14,
    archived = 54,
    urgent = 7,
    averageCpu = 6.4,
    byStatus = listOf(
        bucket("CREATED", 5),
        bucket("APPROVED", 4),
        bucket("COMPLETED", 41),
        bucket("REJECTED", 12),
        bucket("CANCELLED", 6),
    ),
    byReference = listOf(
        bucket("UBUNTU2404", 24),
        bucket("DEBIAN12", 18),
        bucket("UBUNTU2204", 15),
        bucket("WINDOWS2022", 5),
        bucket(null, 6),
    ),
    byPriority = listOf(
        bucket("STANDARD", 59),
        bucket("HIGH", 9),
    ),
)

fun sampleAnalyticsReferenceNames(): Map<String, String> = mapOf(
    "UBUNTU2404" to "Ubuntu 24.04 LTS",
    "DEBIAN12" to "Debian 12",
    "UBUNTU2204" to "Ubuntu 22.04 LTS",
    "WINDOWS2022" to "Windows Server 2022",
)

fun sampleAnalyticsLongOsNames(): Map<String, String> =
    sampleAnalyticsReferenceNames() + ("WINDOWS2022" to "Windows Server 2022 Datacenter Evaluation")

fun sampleAnalyticsState(
    summary: AnalyticsSummary = sampleAnalyticsSummary(),
    referenceNames: Map<String, String> = sampleAnalyticsReferenceNames(),
): AnalyticsUiState = AnalyticsUiState(
    mode = AnalyticsMode.CONTENT,
    summary = summary,
    referenceNames = referenceNames,
    updatedAtLabel = "10:42",
)

fun sampleAnalyticsLongOsState(): AnalyticsUiState = sampleAnalyticsState(
    referenceNames = sampleAnalyticsLongOsNames(),
)

fun sampleAnalyticsNoCpuState(): AnalyticsUiState = sampleAnalyticsState(
    summary = sampleAnalyticsSummary().copy(averageCpu = null),
)

fun sampleAnalyticsRefreshingState(): AnalyticsUiState = sampleAnalyticsState().copy(refreshing = true)

fun sampleAnalyticsRefreshErrorState(): AnalyticsUiState = sampleAnalyticsState().copy(
    updatedAtLabel = "10:38",
    refreshError = ErrorBanner(
        title = "Не удалось обновить",
        text = "Не удалось обновить · данные на 10:38",
    ),
)

fun sampleAnalyticsLoadingState(): AnalyticsUiState = AnalyticsUiState(mode = AnalyticsMode.LOADING)

fun sampleAnalyticsEmptyState(): AnalyticsUiState = AnalyticsUiState(
    mode = AnalyticsMode.EMPTY,
    summary = AnalyticsSummary(
        total = 0,
        active = 0,
        archived = 0,
        urgent = 0,
        averageCpu = null,
        byReference = emptyList(),
        byStatus = emptyList(),
        byPriority = emptyList(),
    ),
)

fun sampleAnalyticsForbiddenState(): AnalyticsUiState = AnalyticsUiState(mode = AnalyticsMode.FORBIDDEN)

fun sampleAnalyticsErrorState(): AnalyticsUiState = AnalyticsUiState(
    mode = AnalyticsMode.ERROR,
    firstLoadError = ErrorBanner(
        title = "Не удалось загрузить сводку",
        text = "Проверьте соединение и попробуйте ещё раз. Цифры, которые вы уже видели, останутся на экране.",
    ),
)
