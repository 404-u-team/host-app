package dev.hostapp.mobile.feature.analytics.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.core.network.AuthedClient
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsRepository
import retrofit2.Retrofit
import javax.inject.Singleton

/** Hilt-биндинги слоя данных аналитики: `/api/analytics` требует Bearer. */
@Module
@InstallIn(SingletonComponent::class)
object AnalyticsDataModule {
    @Provides
    @Singleton
    fun analyticsApi(@AuthedClient retrofit: Retrofit): AnalyticsApi = retrofit.create(AnalyticsApi::class.java)

    @Provides
    @Singleton
    fun analyticsRepository(api: AnalyticsApi): AnalyticsRepository = AnalyticsRepositoryImpl(api)
}
