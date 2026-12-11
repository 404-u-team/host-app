package dev.hostapp.mobile.feature.analytics.data

import dev.hostapp.mobile.feature.analytics.data.dto.AnalyticsSummaryDto
import retrofit2.http.GET

/** Эндпоинты `/api/analytics`: authed-клиент, только `ADMIN`. */
interface AnalyticsApi {
    /** Сводная аналитика по всем заявкам. */
    @GET("api/analytics/summary")
    suspend fun summary(): AnalyticsSummaryDto
}
