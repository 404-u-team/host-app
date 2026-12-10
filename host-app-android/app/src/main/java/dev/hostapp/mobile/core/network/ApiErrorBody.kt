package dev.hostapp.mobile.core.network

import kotlinx.serialization.Serializable

/** Тело ошибки бэкенда: `ApiError {status, code, message, fields, correlationId}`. Все поля необязательны. */
@Serializable
internal data class ApiErrorBody(
    val status: Int? = null,
    val code: String? = null,
    val message: String? = null,
    val fields: Map<String, String>? = null,
    val correlationId: String? = null,
)
