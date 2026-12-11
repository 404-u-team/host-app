package dev.hostapp.mobile.feature.analytics.domain

/**
 * Сводка `/api/analytics/summary` (`AnalyticsSummary`).
 *
 * Все счётчики — `Long`, как `int64` в OpenAPI. [averageCpu] необязателен:
 * бэкенд отдаёт `null`, когда заявок нет или у них не заполнен CPU.
 * Разбивки включают архивные заявки и в сумме дают [total].
 */
data class AnalyticsSummary(
    val total: Long,
    val active: Long,
    val archived: Long,
    val urgent: Long,
    val averageCpu: Double?,
    val byReference: List<AnalyticsBucket>,
    val byStatus: List<AnalyticsBucket>,
    val byPriority: List<AnalyticsBucket>,
)

/**
 * Одна строка разбивки. [key] — сырое значение API: `CREATED`, `STANDARD`
 * или код справочника (`DEBIAN12`). `null` означает «Без справочника».
 * Подписи и цвета навешивает UI-слой.
 */
data class AnalyticsBucket(
    val key: String?,
    val count: Long,
)
