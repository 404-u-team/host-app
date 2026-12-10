package dev.hostapp.mobile.feature.references.data

import dev.hostapp.mobile.feature.references.data.dto.ReferenceViewDto
import dev.hostapp.mobile.feature.references.domain.OsReference

fun ReferenceViewDto.toDomain() = OsReference(
    id = id,
    code = code,
    name = name,
    enabled = enabled,
)
