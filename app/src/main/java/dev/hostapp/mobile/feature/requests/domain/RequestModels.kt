package dev.hostapp.mobile.feature.requests.domain

/**
 * Доменные модели заявок, выровненные по OpenAPI (`/api/requests`).
 * DTO с snake_case/wire-именами появятся в слое data; здесь только контракт.
 */

enum class RequestStatus { CREATED, APPROVED, REJECTED, COMPLETED, CANCELLED }

enum class RequestType { CREATE, CHANGE, CANCEL }

enum class Priority { STANDARD, HIGH }

/** Значение query-параметра `archive`: активные, архивные или все заявки. */
enum class ArchiveFilter { ACTIVE, ARCHIVED, ALL }

/** Оператор сравнения для фильтра по числу ядер (`cpuOp`). */
enum class CpuOp { EQ, GT, GTE, LT, LTE }

/** Поле сортировки списка; wire-имена (`createdAt`, `externalId`, ...) маппит слой data. */
enum class RequestSort { CREATED_AT, UPDATED_AT, CPU, RAM, TITLE, EXTERNAL_ID, PRIORITY }

enum class SortDirection { ASC, DESC }

/** Заявка в том виде, в котором её отдаёт `RequestView`. */
data class Request(
    val id: String,
    val externalId: String,
    val title: String,
    val description: String,
    val ownerId: String,
    val referenceId: String?,
    val referenceCode: String?,
    val os: String,
    val serverId: String?,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
    val status: RequestStatus,
    val type: RequestType,
    val urgent: Boolean,
    val priority: Priority,
    val archived: Boolean,
    val tags: List<String>,
    val createdAt: String,
    val updatedAt: String,
    /** Версия для оптимистичной блокировки; мутирующие операции обязаны её передавать. */
    val version: Long,
)

/** Полезная нагрузка формы создания/редактирования (`RequestData`). */
data class RequestDraft(
    val externalId: String?,
    val title: String,
    val description: String,
    val referenceId: String,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
    val urgent: Boolean,
    val tags: List<String>,
)

/** Фильтры и пагинация списка заявок. */
data class RequestsQuery(
    val q: String? = null,
    val referenceId: String? = null,
    val status: RequestStatus? = null,
    val urgent: Boolean? = null,
    val priority: Priority? = null,
    val tag: String? = null,
    val archive: ArchiveFilter = ArchiveFilter.ACTIVE,
    val cpu: Int? = null,
    val cpuOp: CpuOp? = null,
    val sort: RequestSort = RequestSort.CREATED_AT,
    val direction: SortDirection = SortDirection.DESC,
    val page: Int = 0,
    val size: Int = 20,
)

/** Страница результатов постраничного API. */
data class Paged<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val last: Boolean,
)
