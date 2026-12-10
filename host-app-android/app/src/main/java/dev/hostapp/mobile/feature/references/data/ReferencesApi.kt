package dev.hostapp.mobile.feature.references.data

import dev.hostapp.mobile.feature.references.data.dto.ReferenceViewDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Эндпоинты `/api/references`: authed-клиент. */
interface ReferencesApi {
    /** Записи справочника, отсортированные по имени. */
    @GET("api/references")
    suspend fun list(@Query("includeDisabled") includeDisabled: Boolean = false): List<ReferenceViewDto>
}
