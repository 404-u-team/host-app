package dev.hostapp.mobile.feature.references.data.dto

import kotlinx.serialization.Serializable

/** `ReferenceView` бэкенда: запись справочника ОС, id приходит строкой UUID. */
@Serializable
data class ReferenceViewDto(
    val id: String,
    val code: String,
    val name: String,
    val enabled: Boolean,
)
