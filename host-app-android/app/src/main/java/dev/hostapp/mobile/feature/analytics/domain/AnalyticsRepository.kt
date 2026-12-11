package dev.hostapp.mobile.feature.analytics.domain

/** Контракт сводной аналитики (`/api/analytics/summary`). */
interface AnalyticsRepository {
    suspend fun summary(): Result<AnalyticsSummary>
}
