package dev.hostapp.mobile.feature.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val login: String, val password: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)

/** `TokenPair` бэкенда. */
@Serializable
data class TokenPairDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val mustChangePassword: Boolean = false,
)

/** `UserView` бэкенда; id и даты приходят строками. */
@Serializable
data class UserViewDto(
    val id: String,
    val name: String,
    val surname: String,
    val login: String,
    val roles: List<String> = emptyList(),
    val active: Boolean = true,
    val mustChangePassword: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
