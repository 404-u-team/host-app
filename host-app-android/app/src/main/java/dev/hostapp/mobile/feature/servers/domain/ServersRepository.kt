package dev.hostapp.mobile.feature.servers.domain

/**
 * Контракт работы с серверами (legacy `/servers`).
 * Создание сервера идёт через бизнес-поток заявок, отдельного POST здесь нет.
 */
interface ServersRepository {
    suspend fun list(): Result<List<Server>>

    suspend fun get(id: String): Result<Server>

    suspend fun update(id: String, draft: ServerDraft): Result<Server>

    suspend fun delete(id: String): Result<Unit>
}
