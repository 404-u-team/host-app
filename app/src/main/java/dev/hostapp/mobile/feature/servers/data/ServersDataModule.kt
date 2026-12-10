package dev.hostapp.mobile.feature.servers.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.core.network.AuthedClient
import dev.hostapp.mobile.feature.servers.domain.ServersRepository
import retrofit2.Retrofit
import javax.inject.Singleton

/** Hilt-биндинги слоя данных серверов: legacy `/servers` требует Bearer. */
@Module
@InstallIn(SingletonComponent::class)
object ServersDataModule {
    @Provides
    @Singleton
    fun serversApi(@AuthedClient retrofit: Retrofit): ServersApi = retrofit.create(ServersApi::class.java)

    @Provides
    @Singleton
    fun serversRepository(api: ServersApi): ServersRepository = ServersRepositoryImpl(api)
}
