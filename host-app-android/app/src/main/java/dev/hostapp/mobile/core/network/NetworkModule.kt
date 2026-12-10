package dev.hostapp.mobile.core.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.hostapp.mobile.BuildConfig
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.TokenRefresher
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Два клиента: [PlainClient] без токена (login, refresh, logout, legacy `/auth/...`)
 * и [AuthedClient] с Bearer и Authenticator.
 * Клиенты нельзя собирать через `newBuilder()`: у них должны быть разные Dispatcher, иначе запросы,
 * ждущие refresh в Authenticator, займут лимит запросов на хост и сам refresh не уйдёт (взаимная блокировка).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun json(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    @PlainClient
    fun plainOkHttp(): OkHttpClient = baseClient().build()

    @Provides
    @Singleton
    @AuthedClient
    fun authedOkHttp(session: SessionManager, refresher: TokenRefresher): OkHttpClient = baseClient()
        .addInterceptor(AuthHeaderInterceptor(session::accessToken))
        .authenticator(TokenAuthenticator(refresher))
        .build()

    @Provides
    @Singleton
    @PlainClient
    fun plainRetrofit(@PlainClient client: OkHttpClient, json: Json): Retrofit = retrofit(client, json)

    @Provides
    @Singleton
    @AuthedClient
    fun authedRetrofit(@AuthedClient client: OkHttpClient, json: Json): Retrofit = retrofit(client, json)

    private fun baseClient() = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)

    private fun retrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
