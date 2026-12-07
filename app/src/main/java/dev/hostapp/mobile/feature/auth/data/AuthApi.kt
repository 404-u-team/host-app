package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.feature.auth.data.dto.LoginRequest
import dev.hostapp.mobile.feature.auth.data.dto.RefreshRequest
import dev.hostapp.mobile.feature.auth.data.dto.TokenPairDto
import retrofit2.http.Body
import retrofit2.http.POST

/** Публичные эндпоинты `/api/auth/...`: вызываются plain-клиентом, без Bearer. */
interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenPairDto

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenPairDto

    @POST("api/auth/logout")
    suspend fun logout(@Body body: RefreshRequest)
}
