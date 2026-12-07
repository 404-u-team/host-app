package dev.hostapp.mobile.core.auth

/** Вызов `POST /api/auth/refresh`; реализация живёт в feature/auth/data. */
interface RefreshGateway {
    /** Failure содержит `AppException` с `AppError`. */
    suspend fun refresh(refreshToken: String): Result<TokenPair>
}
