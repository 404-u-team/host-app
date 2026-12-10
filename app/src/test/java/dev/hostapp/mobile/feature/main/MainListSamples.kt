package dev.hostapp.mobile.feature.main

import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.ui.ServersListMode
import dev.hostapp.mobile.feature.servers.ui.ServersListUiState

/**
 * Демо-данные для скриншот-тестов каркаса. В приложении списки всегда приходят
 * из ViewModel, поэтому фикстуры живут только в тестовом source set.
 */
fun sampleRequests(user: UserProfile): List<Request> {
    val owner = user.id.toString()
    fun request(
        id: String,
        externalId: String,
        title: String,
        os: String,
        status: RequestStatus,
        type: RequestType,
        createdAt: String,
        updatedAt: String = createdAt,
        urgent: Boolean = false,
        archived: Boolean = false,
        tags: List<String> = emptyList(),
    ) = Request(
        id = id,
        externalId = externalId,
        title = title,
        description = title,
        ownerId = owner,
        referenceId = null,
        referenceCode = null,
        os = os,
        serverId = null,
        cpuCores = 4,
        ramGb = 8,
        diskGb = 100,
        status = status,
        type = type,
        urgent = urgent,
        priority = if (urgent) Priority.HIGH else Priority.STANDARD,
        archived = archived,
        tags = tags,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = 1,
    )
    return listOf(
        request(
            id = "00000000-0000-4000-8000-000000000042",
            externalId = "REQ-1042",
            title = "Доступ к базе analytics",
            os = "Ubuntu 24.04",
            status = RequestStatus.CREATED,
            type = RequestType.CREATE,
            createdAt = "2026-12-08T09:15:00Z",
            urgent = true,
            tags = listOf("analytics"),
        ),
        request(
            id = "00000000-0000-4000-8000-000000000041",
            externalId = "REQ-1041",
            title = "Обновление Nginx",
            os = "Debian 12",
            status = RequestStatus.APPROVED,
            type = RequestType.CHANGE,
            createdAt = "2026-12-07T14:40:00Z",
            updatedAt = "2026-12-08T08:05:00Z",
            tags = listOf("edge"),
        ),
        request(
            id = "00000000-0000-4000-8000-000000000039",
            externalId = "REQ-1039",
            title = "Перезапуск worker",
            os = "Ubuntu 22.04",
            status = RequestStatus.COMPLETED,
            type = RequestType.CHANGE,
            createdAt = "2026-12-05T11:20:00Z",
            archived = true,
        ),
        request(
            id = "00000000-0000-4000-8000-000000000035",
            externalId = "REQ-1035",
            title = "Открыть порт 5432",
            os = "Ubuntu 24.04",
            status = RequestStatus.REJECTED,
            type = RequestType.CREATE,
            createdAt = "2026-12-02T16:10:00Z",
            archived = true,
        ),
        request(
            id = "00000000-0000-4000-8000-000000000030",
            externalId = "REQ-1030",
            title = "Расширить диск",
            os = "Debian 12",
            status = RequestStatus.CANCELLED,
            type = RequestType.CANCEL,
            createdAt = "2026-11-28T10:00:00Z",
            archived = true,
        ),
    )
}

fun sampleRequestsState(user: UserProfile): RequestsListUiState =
    RequestsListUiState(mode = RequestsListMode.NORMAL, items = sampleRequests(user))

fun sampleServers(): List<Server> = listOf(
    Server(
        id = "00000000-0000-4000-8000-000000000101",
        hostname = "srv-analytics-01",
        os = "Ubuntu 24.04",
        ipv4Addresses = listOf("10.0.12.14"),
        ipv6Addresses = emptyList(),
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        createdAt = "2026-01-12T08:00:00Z",
        updatedAt = "2026-12-08T09:15:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000102",
        hostname = "srv-edge-02",
        os = "Debian 12",
        ipv4Addresses = listOf("10.0.12.22", "10.0.12.23"),
        ipv6Addresses = emptyList(),
        cpuCores = 4,
        ramGb = 8,
        diskGb = 80,
        createdAt = "2026-02-03T10:30:00Z",
        updatedAt = "2026-12-07T14:40:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000103",
        hostname = "srv-app-03",
        os = "Ubuntu 22.04",
        ipv4Addresses = listOf("10.0.12.31"),
        ipv6Addresses = emptyList(),
        cpuCores = 4,
        ramGb = 16,
        diskGb = 200,
        createdAt = "2026-03-21T12:00:00Z",
        updatedAt = "2026-12-05T11:20:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000104",
        hostname = "srv-db-01",
        os = "Ubuntu 24.04",
        ipv4Addresses = listOf("10.0.12.40"),
        ipv6Addresses = emptyList(),
        cpuCores = 16,
        ramGb = 64,
        diskGb = 2000,
        createdAt = "2026-01-05T09:00:00Z",
        updatedAt = "2026-12-02T16:10:00Z",
    ),
)

fun sampleServersState(): ServersListUiState = ServersListUiState(mode = ServersListMode.NORMAL, items = sampleServers())
