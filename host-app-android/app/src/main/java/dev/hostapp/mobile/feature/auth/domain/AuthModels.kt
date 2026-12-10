package dev.hostapp.mobile.feature.auth.domain

/** Ответ legacy-регистрации: есть ли шаг подтверждения email. */
data class RegistrationResult(val email: String, val verificationRequired: Boolean)
