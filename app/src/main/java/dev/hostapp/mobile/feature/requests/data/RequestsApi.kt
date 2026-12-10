package dev.hostapp.mobile.feature.requests.data

import dev.hostapp.mobile.feature.requests.data.dto.BulkInputDto
import dev.hostapp.mobile.feature.requests.data.dto.BulkResultDto
import dev.hostapp.mobile.feature.requests.data.dto.PageRequestDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestDataDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestUpdateInputDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestViewDto
import dev.hostapp.mobile.feature.requests.data.dto.VersionInputDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Современные эндпоинты `/api/requests`, вызываются authed-клиентом (Bearer + авто-refresh).
 * Query-параметры принимают уже готовые wire-строки: перечисление домена в строку бэкенда
 * переводит слой мапперов, Retrofit лишь пропускает `null`-значения.
 */
interface RequestsApi {
    /** Страница заявок; `null`-фильтры не попадают в запрос. */
    @GET("api/requests")
    suspend fun list(
        @Query("q") q: String? = null,
        @Query("referenceId") referenceId: String? = null,
        @Query("status") status: String? = null,
        @Query("urgent") urgent: Boolean? = null,
        @Query("priority") priority: String? = null,
        @Query("tag") tag: String? = null,
        @Query("archive") archive: String,
        @Query("cpu") cpu: Int? = null,
        @Query("cpuOp") cpuOp: String? = null,
        @Query("sort") sort: String,
        @Query("direction") direction: String,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): PageRequestDto

    /** Создание заявки (201), доступно ролям `EDITOR` и `ADMIN`. */
    @POST("api/requests")
    suspend fun create(@Body body: RequestDataDto): RequestViewDto

    @GET("api/requests/{id}")
    suspend fun get(@Path("id") id: String): RequestViewDto

    /** Изменение заявки; `version` обязателен, иначе бэкенд ответит 409 `VERSION_CONFLICT`. */
    @PUT("api/requests/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body body: RequestUpdateInputDto,
    ): RequestViewDto

    /** `DELETE` в OpenAPI означает отправку в архив, а не удаление записи. */
    @DELETE("api/requests/{id}")
    suspend fun archive(
        @Path("id") id: String,
        @Query("version") version: Long,
    ): RequestViewDto

    @POST("api/requests/{id}/restore")
    suspend fun restore(
        @Path("id") id: String,
        @Body body: VersionInputDto,
    ): RequestViewDto

    /** Окончательное удаление архивной заявки, только ADMIN. Ответ — 204 без тела. */
    @DELETE("api/requests/{id}/permanent")
    suspend fun deletePermanently(@Path("id") id: String)

    /**
     * Массовые операции (`ARCHIVE`, `RESTORE`, `SET_STATUS`, `ADD_TAG`, `REMOVE_TAG`);
     * `SET_STATUS` доступна только `ADMIN`. Результат приходит по каждой заявке отдельно.
     */
    @POST("api/requests/bulk")
    suspend fun bulk(@Body body: BulkInputDto): BulkResultDto
}
