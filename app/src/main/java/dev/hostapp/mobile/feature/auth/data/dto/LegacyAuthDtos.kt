package dev.hostapp.mobile.feature.auth.data.dto

import kotlinx.serialization.Serializable

/** Legacy `/auth/...` (регистрация и подтверждение email). Токенов эти ответы не содержат. */
@Serializable
data class RegisterRequest(
    val name: String,
    val surname: String,
    val email: String,
    val password: String,
)

@Serializable
data class VerifyEmailRequest(val email: String, val code: String)

@Serializable
data class ResendCodeRequest(val email: String, val password: String)

@Serializable
data class RegisterResponseDto(
    val id: String? = null,
    val name: String? = null,
    val surname: String? = null,
    val email: String? = null,
    val verificationRequired: Boolean = false,
)
