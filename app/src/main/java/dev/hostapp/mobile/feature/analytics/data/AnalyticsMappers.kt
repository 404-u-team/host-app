package dev.hostapp.mobile.feature.analytics.data

import dev.hostapp.mobile.feature.analytics.data.dto.AnalyticsSummaryDto
import dev.hostapp.mobile.feature.analytics.data.dto.BucketDto
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsBucket
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary

fun AnalyticsSummaryDto.toDomain() = AnalyticsSummary(
    total = total,
    active = active,
    archived = archived,
    urgent = urgent,
    averageCpu = averageCpu,
    byReference = byReference.map { it.toDomain() },
    byStatus = byStatus.map { it.toDomain() },
    byPriority = byPriority.map { it.toDomain() },
)

fun BucketDto.toDomain() = AnalyticsBucket(
    key = key,
    count = count,
)
