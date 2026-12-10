package dev.hostapp.mobile.feature.auth.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.core.auth.DataStoreTokenStore
import dev.hostapp.mobile.core.auth.KeystoreSecretCipher
import dev.hostapp.mobile.core.auth.RefreshGateway
import dev.hostapp.mobile.core.auth.SecretCipher
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.TokenRefresher
import dev.hostapp.mobile.core.auth.TokenStore
import dev.hostapp.mobile.core.network.AuthedClient
import dev.hostapp.mobile.core.network.PlainClient
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthDataModule {
    @Provides
    @Singleton
    fun secretCipher(): SecretCipher = KeystoreSecretCipher()

    @Provides
    @Singleton
    fun tokenStore(dataStore: DataStore<Preferences>, cipher: SecretCipher): TokenStore =
        DataStoreTokenStore(dataStore, cipher)

    @Provides
    @Singleton
    fun authApi(@PlainClient retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun legacyAuthApi(@PlainClient retrofit: Retrofit): LegacyAuthApi = retrofit.create(LegacyAuthApi::class.java)

    @Provides
    @Singleton
    fun accountApi(@AuthedClient retrofit: Retrofit): AccountApi = retrofit.create(AccountApi::class.java)

    @Provides
    @Singleton
    fun refreshGateway(api: AuthApi): RefreshGateway = ApiRefreshGateway(api)

    @Provides
    @Singleton
    fun tokenRefresher(session: SessionManager, store: TokenStore, gateway: RefreshGateway) =
        TokenRefresher(session, store, gateway)

    @Provides
    @Singleton
    fun authRepository(
        authApi: AuthApi,
        accountApi: AccountApi,
        legacyApi: LegacyAuthApi,
        session: SessionManager,
        store: TokenStore,
        refresher: TokenRefresher,
    ): AuthRepository = AuthRepositoryImpl(authApi, accountApi, legacyApi, session, store, refresher)
}
