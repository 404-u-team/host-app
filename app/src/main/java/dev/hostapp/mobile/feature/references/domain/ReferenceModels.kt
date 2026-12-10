package dev.hostapp.mobile.feature.references.domain

/** Запись справочника ОС (`ReferenceView`, `/api/references`). */
data class OsReference(
    val id: String,
    val code: String,
    val name: String,
    val enabled: Boolean,
)
