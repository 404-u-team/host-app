package dev.hostapp.mobile.testutil

import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.TokenRefresher
import dev.hostapp.mobile.core.network.AuthHeaderInterceptor
import dev.hostapp.mobile.core.network.TokenAuthenticator
import dev.hostapp.mobile.feature.auth.data.AccountApi
import dev.hostapp.mobile.feature.auth.data.ApiRefreshGateway
import dev.hostapp.mobile.feature.auth.data.AuthApi
import dev.hostapp.mobile.feature.auth.data.AuthRepositoryImpl
import dev.hostapp.mobile.feature.auth.data.LegacyAuthApi
import kotlinx.serialization.json.Json
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Весь сетевой стек (два клиента, Authenticator, refresher, репозиторий) поверх MockWebServer. */
class AuthTestEnv(refreshToken: String? = null) : AutoCloseable {
    val server = MockWebServer()
    val session = SessionManager()
    val store = FakeTokenStore(refreshToken)

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private lateinit var plainRetrofit: Retrofit
    private lateinit var authedRetrofit: Retrofit

    lateinit var authApi: AuthApi
    lateinit var legacyApi: LegacyAuthApi
    lateinit var accountApi: AccountApi
    lateinit var refresher: TokenRefresher
    lateinit var repository: AuthRepositoryImpl

    fun start(dispatcher: Dispatcher): AuthTestEnv {
        server.dispatcher = dispatcher
        server.start()
        build()
        return this
    }

    fun start(handler: (RecordedRequest) -> MockResponse): AuthTestEnv = start(object : Dispatcher() {
        override fun dispatch(request: RecordedRequest): MockResponse = handler(request)
    })

    private fun build() {
        val plain = OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build()
        plainRetrofit = retrofit(plain)
        authApi = plainRetrofit.create(AuthApi::class.java)
        legacyApi = plainRetrofit.create(LegacyAuthApi::class.java)
        refresher = TokenRefresher(session, store, ApiRefreshGateway(authApi))
        // отдельный Dispatcher: иначе 5 запросов в Authenticator займут все слоты хоста, и refresh не сможет уйти
        val authed = OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(AuthHeaderInterceptor(session::accessToken))
            .authenticator(TokenAuthenticator(refresher))
            .build()
        authedRetrofit = retrofit(authed)
        accountApi = authedRetrofit.create(AccountApi::class.java)
        repository = AuthRepositoryImpl(authApi, accountApi, legacyApi, session, store, refresher)
    }

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    override fun close() = server.close()
}

fun jsonResponse(code: Int, body: String, vararg headers: Pair<String, String>): MockResponse =
    MockResponse.Builder().code(code).addHeader("Content-Type", "application/json").apply {
        headers.forEach { (k, v) -> addHeader(k, v) }
    }.body(body).build()
