package dev.hostapp.mobile.feature.analytics.data.dto

import kotlinx.serialization.Serializable

/**
 * `AnalyticsSummary` (`/api/analytics/summary`): поля camelCase, как в OpenAPI.
 * `averageCpu` приходит `null`, когда заявок нет или у них не заполнен CPU.
 */
@Serializable
data class AnalyticsSummaryDto(
    val total: Long,
    val active: Long,
    val archived: Long,
    val urgent: Long,
    val averageCpu: Double? = null,
    val byReference: List<BucketDto>,
    val byStatus: List<BucketDto>,
    val byPriority: List<BucketDto>,
)

/** `Bucket`: сырое значение разбивки и количество. `key` может быть `null` — «Без справочника». */
@Serializable
data class BucketDto(
    val key: String? = null,
    val count: Long,
)
