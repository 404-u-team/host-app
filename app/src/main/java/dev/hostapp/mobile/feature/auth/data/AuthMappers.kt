package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.TokenPair
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.auth.data.dto.RegisterResponseDto
import dev.hostapp.mobile.feature.auth.data.dto.TokenPairDto
import dev.hostapp.mobile.feature.auth.data.dto.UserViewDto
import dev.hostapp.mobile.feature.auth.domain.RegistrationResult
import java.util.UUID

fun TokenPairDto.toDomain() = TokenPair(accessToken, refreshToken, expiresIn, mustChangePassword)

fun UserViewDto.toDomain() = UserProfile(
    id = UUID.fromString(id),
    name = name,
    surname = surname,
    login = login,
    roles = roles.mapNotNull { runCatching { Role.valueOf(it) }.getOrNull() }.toSet(),
    active = active,
    mustChangePassword = mustChangePassword,
)

fun RegisterResponseDto.toDomain() = RegistrationResult(
    email = email.orEmpty(),
    verificationRequired = verificationRequired,
)
