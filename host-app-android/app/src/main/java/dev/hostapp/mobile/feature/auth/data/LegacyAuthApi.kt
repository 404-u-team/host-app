package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.feature.auth.data.dto.RegisterRequest
import dev.hostapp.mobile.feature.auth.data.dto.RegisterResponseDto
import dev.hostapp.mobile.feature.auth.data.dto.ResendCodeRequest
import dev.hostapp.mobile.feature.auth.data.dto.VerifyEmailRequest
import retrofit2.http.Body
import retrofit2.http.POST

/** Публичные legacy-эндпоинты без префикса `/api`. */
interface LegacyAuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponseDto

    @POST("auth/verify-email")
    suspend fun verifyEmail(@Body body: VerifyEmailRequest): RegisterResponseDto

    @POST("auth/resend-email-code")
    suspend fun resendCode(@Body body: ResendCodeRequest): RegisterResponseDto
}
