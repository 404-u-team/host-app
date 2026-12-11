package dev.hostapp.mobile.feature.analytics.data

import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsRepository
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary

/**
 * Репозиторий сводной аналитики поверх [AnalyticsApi].
 * Все вызовы идут через [apiCall], поэтому наружу отдаются только `Result` с `AppException`.
 */
class AnalyticsRepositoryImpl(
    private val api: AnalyticsApi,
) : AnalyticsRepository {

    override suspend fun summary(): Result<AnalyticsSummary> = apiCall { api.summary().toDomain() }
}
