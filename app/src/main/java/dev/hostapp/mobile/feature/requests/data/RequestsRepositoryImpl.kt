package dev.hostapp.mobile.feature.requests.data

import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.feature.requests.data.dto.RequestUpdateInputDto
import dev.hostapp.mobile.feature.requests.data.dto.VersionInputDto
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import dev.hostapp.mobile.feature.requests.domain.RequestsQuery
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository

/**
 * Репозиторий `/api/requests` поверх [RequestsApi].
 * Все вызовы идут через [apiCall], поэтому наружу отдаются только `Result` с `AppException`;
 * 409 `VERSION_CONFLICT` превращается в `AppError.Conflict(versionConflict = true)` силами `ErrorMapper`.
 */
class RequestsRepositoryImpl(
    private val api: RequestsApi,
) : RequestsRepository {

    override suspend fun list(query: RequestsQuery): Result<Paged<Request>> = apiCall {
        api.list(
            q = query.q,
            referenceId = query.referenceId,
            status = query.status?.wire(),
            urgent = query.urgent,
            priority = query.priority?.wire(),
            tag = query.tag,
            archive = query.archive.wire(),
            cpu = query.cpu,
            cpuOp = query.cpuOp?.wire(),
            sort = query.sort.wire(),
            direction = query.direction.wire(),
            page = query.page,
            size = query.size,
        ).toDomain()
    }

    override suspend fun get(id: String): Result<Request> = apiCall {
        api.get(id).toDomain()
    }

    override suspend fun create(draft: RequestDraft): Result<Request> = apiCall {
        api.create(draft.toDto()).toDomain()
    }

    override suspend fun update(id: String, draft: RequestDraft, version: Long): Result<Request> = apiCall {
        api.update(id, RequestUpdateInputDto(data = draft.toDto(), version = version)).toDomain()
    }

    override suspend fun archive(id: String, version: Long): Result<Request> = apiCall {
        api.archive(id, version).toDomain()
    }

    override suspend fun restore(id: String, version: Long): Result<Request> = apiCall {
        api.restore(id, VersionInputDto(version)).toDomain()
    }

    override suspend fun deletePermanently(id: String): Result<Unit> = apiCall {
        api.deletePermanently(id)
    }
}
