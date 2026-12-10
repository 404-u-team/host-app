package dev.hostapp.mobile.feature.requests.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.core.network.AuthedClient
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import retrofit2.Retrofit
import javax.inject.Singleton

/** Hilt-биндинги слоя данных заявок: современные `/api/requests` требуют Bearer. */
@Module
@InstallIn(SingletonComponent::class)
object RequestsDataModule {
    @Provides
    @Singleton
    fun requestsApi(@AuthedClient retrofit: Retrofit): RequestsApi = retrofit.create(RequestsApi::class.java)

    @Provides
    @Singleton
    fun requestsRepository(api: RequestsApi): RequestsRepository = RequestsRepositoryImpl(api)
}
