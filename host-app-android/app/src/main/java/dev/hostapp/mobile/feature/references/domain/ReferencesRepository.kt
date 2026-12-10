package dev.hostapp.mobile.feature.references.domain

/**
 * Контракт справочников (`/api/references`).
 * [includeDisabled] учитывается бэкендом только для роли ADMIN.
 */
interface ReferencesRepository {
    suspend fun list(includeDisabled: Boolean = false): Result<List<OsReference>>
}
