package dev.hostapp.mobile.feature.references.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.core.network.AuthedClient
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReferencesDataModule {
    @Provides
    @Singleton
    fun referencesApi(@AuthedClient retrofit: Retrofit): ReferencesApi = retrofit.create(ReferencesApi::class.java)

    @Provides
    @Singleton
    fun referencesRepository(api: ReferencesApi): ReferencesRepository = ReferencesRepositoryImpl(api)
}
