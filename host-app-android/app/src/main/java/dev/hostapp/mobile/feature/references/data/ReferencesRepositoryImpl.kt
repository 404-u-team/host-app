package dev.hostapp.mobile.feature.references.data

import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository

class ReferencesRepositoryImpl(
    private val api: ReferencesApi,
) : ReferencesRepository {

    override suspend fun list(includeDisabled: Boolean): Result<List<OsReference>> =
        apiCall { api.list(includeDisabled).map { it.toDomain() } }
}
