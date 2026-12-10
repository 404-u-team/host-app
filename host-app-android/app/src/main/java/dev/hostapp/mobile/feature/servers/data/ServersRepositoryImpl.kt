package dev.hostapp.mobile.feature.servers.data

import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServerDraft
import dev.hostapp.mobile.feature.servers.domain.ServersRepository

/**
 * Репозиторий legacy `/servers` поверх [ServersApi].
 * Все вызовы идут через [apiCall], поэтому наружу отдаются только `Result` с `AppException`.
 */
class ServersRepositoryImpl(
    private val api: ServersApi,
) : ServersRepository {

    /** Дополнительно сортируем по hostname без учёта регистра, не полагаясь только на порядок бэкенда. */
    override suspend fun list(): Result<List<Server>> = apiCall {
        api.list()
            .map { it.toDomain() }
            .sortedBy { it.hostname.lowercase() }
    }

    override suspend fun get(id: String): Result<Server> = apiCall {
        api.get(id).toDomain()
    }

    override suspend fun update(id: String, draft: ServerDraft): Result<Server> = apiCall {
        api.update(id, draft.toDto()).toDomain()
    }

    override suspend fun delete(id: String): Result<Unit> = apiCall {
        api.delete(id)
    }
}
