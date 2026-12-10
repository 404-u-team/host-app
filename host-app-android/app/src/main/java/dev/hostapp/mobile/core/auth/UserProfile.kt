package dev.hostapp.mobile.core.auth

import java.util.UUID

enum class Role { VIEWER, EDITOR, ADMIN }

/** Профиль текущего пользователя (`GET /api/auth/me`). */
data class UserProfile(
    val id: UUID,
    val name: String,
    val surname: String,
    val login: String,
    val roles: Set<Role>,
    val active: Boolean,
    val mustChangePassword: Boolean,
) {
    /** Приоритет как в вебе: ADMIN > EDITOR > VIEWER. */
    val primaryRole: Role
        get() = listOf(Role.ADMIN, Role.EDITOR, Role.VIEWER).firstOrNull { it in roles } ?: Role.VIEWER

    val fullName: String get() = "$name $surname".trim()
}

/** Пара токенов; `expiresInSeconds` — срок жизни access. */
data class TokenPair(
    val accessToken: String,
    val refreshToken: String,
    val expiresInSeconds: Long,
    val mustChangePassword: Boolean,
)
