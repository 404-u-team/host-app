package dev.hostapp.mobile.feature.servers.data

import dev.hostapp.mobile.feature.servers.data.dto.LegacyServerViewDto
import dev.hostapp.mobile.feature.servers.data.dto.LegacyUpdateServerInputDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Legacy-эндпоинты `/servers` (без префикса `/api`), вызываются authed-клиентом.
 * Отдельного POST нет: создание сервера идёт через заявки.
 */
interface ServersApi {
    /** Все доступные серверы; бэкенд отдаёт их уже отсортированными по hostname. */
    @GET("servers")
    suspend fun list(): List<LegacyServerViewDto>

    @GET("servers/{uuid}")
    suspend fun get(@Path("uuid") id: String): LegacyServerViewDto

    /** Изменение сервера, только ADMIN. */
    @PUT("servers/{uuid}")
    suspend fun update(
        @Path("uuid") id: String,
        @Body body: LegacyUpdateServerInputDto,
    ): LegacyServerViewDto

    /** Удаление сервера вместе со связанными заявками, только ADMIN. Ответ — 204 без тела. */
    @DELETE("servers/{uuid}")
    suspend fun delete(@Path("uuid") id: String)
}
