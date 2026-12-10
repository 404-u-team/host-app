package dev.hostapp.mobile.feature.requests.data

import dev.hostapp.mobile.feature.requests.data.dto.PageRequestDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestDataDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestViewDto
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.SortDirection

/**
 * `RequestView` -> [Request]. `id`/`ownerId`/`referenceId` остаются строками UUID,
 * `createdAt`/`updatedAt` — исходные ISO-строки без переформатирования.
 *
 * Неизвестное значение enum'а (например, бэкенд добавил новый статус) не роняет всю страницу:
 * маппинг подставляет безопасное значение по умолчанию и продолжает работу.
 */
fun RequestViewDto.toDomain() = Request(
    id = id,
    externalId = externalId,
    title = title,
    description = description,
    ownerId = ownerId,
    referenceId = referenceId,
    referenceCode = referenceCode,
    os = os,
    serverId = serverId,
    cpuCores = cpuCores,
    ramGb = ramGb,
    diskGb = diskGb,
    status = status.toRequestStatus(),
    type = type.toRequestType(),
    urgent = urgent,
    priority = priority.toPriority(),
    archived = archived,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
    version = version,
)

/** `PageRequestView` -> [Paged]: `number` в ответе — индекс страницы, он же `page` домена. */
fun PageRequestDto.toDomain() = Paged(
    items = content.map { it.toDomain() },
    page = number,
    size = size,
    totalElements = totalElements,
    totalPages = totalPages,
    last = last,
)

/** [RequestDraft] -> `RequestData`: ровно те поля, которые ждёт бэкенд. */
fun RequestDraft.toDto() = RequestDataDto(
    externalId = externalId,
    title = title,
    description = description,
    referenceId = referenceId,
    cpuCores = cpuCores,
    ramGb = ramGb,
    diskGb = diskGb,
    urgent = urgent,
    tags = tags,
)

/** Значения `status` совпадают с именами констант домена. */
internal fun RequestStatus.wire(): String = name

internal fun Priority.wire(): String = name

internal fun ArchiveFilter.wire(): String = name

internal fun CpuOp.wire(): String = name

/** Wire-имена полей сортировки (`createdAt`, `externalId`, ...), а не имена констант домена. */
internal fun RequestSort.wire(): String = when (this) {
    RequestSort.CREATED_AT -> "createdAt"
    RequestSort.UPDATED_AT -> "updatedAt"
    RequestSort.CPU -> "cpu"
    RequestSort.RAM -> "ram"
    RequestSort.TITLE -> "title"
    RequestSort.EXTERNAL_ID -> "externalId"
    RequestSort.PRIORITY -> "priority"
}

/** Направление сортировки в API — строчными (`asc`/`desc`). */
internal fun SortDirection.wire(): String = when (this) {
    SortDirection.ASC -> "asc"
    SortDirection.DESC -> "desc"
}

private fun String.toRequestStatus(): RequestStatus =
    enumOrFallback(RequestStatus.entries, RequestStatus.CREATED)

private fun String.toRequestType(): RequestType =
    enumOrFallback(RequestType.entries, RequestType.CREATE)

private fun String.toPriority(): Priority =
    enumOrFallback(Priority.entries, Priority.STANDARD)

private inline fun <T : Enum<T>> String.enumOrFallback(values: List<T>, fallback: T): T {
    val normalized = trim()
    return values.firstOrNull { it.name.equals(normalized, ignoreCase = true) } ?: fallback
}
