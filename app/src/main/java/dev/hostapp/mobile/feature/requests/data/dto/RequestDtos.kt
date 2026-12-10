package dev.hostapp.mobile.feature.requests.data.dto

import kotlinx.serialization.Serializable

/**
 * `RequestView` (`/api/requests`): поля camelCase, как в OpenAPI.
 * `referenceId`, `referenceCode` и `serverId` бывают `null`; глобальный `Json` кодирует/декодирует
 * с `ignoreUnknownKeys = true` и `explicitNulls = false`, поэтому необязательные поля можно не слать.
 */
@Serializable
data class RequestViewDto(
    val id: String,
    val externalId: String,
    val title: String,
    val description: String,
    val ownerId: String,
    val referenceId: String? = null,
    val referenceCode: String? = null,
    val os: String,
    val serverId: String? = null,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
    val status: String,
    val type: String,
    val urgent: Boolean = false,
    val priority: String = "STANDARD",
    val archived: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: String,
    val updatedAt: String,
    val version: Long,
)

/**
 * `RequestData` — тело создания и вложенная часть `RequestUpdateInput`.
 * `externalId` может отсутствовать: тогда бэкенд генерирует его сам.
 */
@Serializable
data class RequestDataDto(
    val externalId: String? = null,
    val title: String,
    val description: String,
    val referenceId: String,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
    val urgent: Boolean,
    val tags: List<String>,
)

/** `RequestUpdateInput` (`PUT /api/requests/{id}`): данные формы плюс версия для оптимистичной блокировки. */
@Serializable
data class RequestUpdateInputDto(
    val data: RequestDataDto,
    val version: Long,
)

/** `VersionInput` (`POST /api/requests/{id}/restore`). */
@Serializable
data class VersionInputDto(val version: Long)

/**
 * `BulkInput` (`POST /api/requests/bulk`): список id, действие и параметр действия.
 * `status` обязателен для `SET_STATUS`, `tag` — для `ADD_TAG`/`REMOVE_TAG`; необязательные
 * поля с `null` не попадают в тело (`explicitNulls = false`).
 */
@Serializable
data class BulkInputDto(
    val ids: List<String>,
    val action: String,
    val status: String? = null,
    val tag: String? = null,
)

/** `BulkError`: причина, по которой конкретная заявка не была изменена. */
@Serializable
data class BulkErrorDto(
    val id: String,
    val message: String,
)

/** `BulkResult`: id успешно обработанных заявок и ошибки по остальным. */
@Serializable
data class BulkResultDto(
    val succeeded: List<String> = emptyList(),
    val errors: List<BulkErrorDto> = emptyList(),
)

/**
 * Spring Page в форме `PageRequestView`: `content` плюс метаданные пагинации.
 * Остальные поля страницы (`pageable`, `sort`, `first`, `empty`, ...) не нужны и отбрасываются.
 */
@Serializable
data class PageRequestDto(
    val content: List<RequestViewDto> = emptyList(),
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val number: Int = 0,
    val size: Int = 0,
    val last: Boolean = true,
)
