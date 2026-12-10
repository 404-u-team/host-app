package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.feature.auth.data.dto.ChangePasswordRequest
import dev.hostapp.mobile.feature.auth.data.dto.TokenPairDto
import dev.hostapp.mobile.feature.auth.data.dto.UserViewDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Эндпоинты `/api/auth/...` с авторизацией: authed-клиент. */
interface AccountApi {
    @GET("api/auth/me")
    suspend fun me(): UserViewDto

    /** Возвращает новую пару токенов, старый refresh перестаёт работать. */
    @POST("api/auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): TokenPairDto
}
