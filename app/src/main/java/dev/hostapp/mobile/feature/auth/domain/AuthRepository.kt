package dev.hostapp.mobile.feature.auth.domain

import dev.hostapp.mobile.core.auth.UserProfile

/** Failure во всех методах содержит `AppException` с `AppError`. */
interface AuthRepository {
    /** Восстановление сессии из сохранённого refresh; результат отражается в `SessionManager`. */
    suspend fun restoreSession()

    suspend fun login(login: String, password: String): Result<UserProfile>

    suspend fun logout()

    suspend fun changePassword(current: String, new: String): Result<UserProfile>

    suspend fun register(name: String, surname: String, email: String, password: String): Result<RegistrationResult>

    suspend fun verifyEmail(email: String, code: String): Result<RegistrationResult>

    suspend fun resendCode(email: String, password: String): Result<RegistrationResult>
}
