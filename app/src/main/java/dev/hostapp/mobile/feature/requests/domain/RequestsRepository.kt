package dev.hostapp.mobile.feature.requests.domain

/**
 * Контракт работы с заявками (`/api/requests`).
 * Мутирующие операции принимают [Request.version] для оптимистичной блокировки.
 */
interface RequestsRepository {
    suspend fun list(query: RequestsQuery): Result<Paged<Request>>

    suspend fun get(id: String): Result<Request>

    suspend fun create(draft: RequestDraft): Result<Request>

    suspend fun update(id: String, draft: RequestDraft, version: Long): Result<Request>

    suspend fun archive(id: String, version: Long): Result<Request>

    suspend fun restore(id: String, version: Long): Result<Request>

    suspend fun deletePermanently(id: String): Result<Unit>
}
