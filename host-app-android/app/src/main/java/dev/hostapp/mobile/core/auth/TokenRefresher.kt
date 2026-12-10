package dev.hostapp.mobile.core.auth

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single-flight refresh. Бэкенд ротирует refresh: старый токен сразу недействителен,
 * поэтому параллельные 401 должны дожидаться одного запроса, а новая пара сохраняется
 * до повторного вызова.
 */
class TokenRefresher(
    private val session: SessionManager,
    private val store: TokenStore,
    private val gateway: RefreshGateway,
) {
    private val mutex = Mutex()

    /** Для Authenticator: новый access или `null`, если повторять нечем. */
    suspend fun refreshAfterUnauthorized(failedAccessToken: String?): String? = mutex.withLock {
        val current = session.accessToken()
        if (current != null && current != failedAccessToken) return@withLock current
        (refreshLocked() as? RefreshOutcome.Success)?.pair?.accessToken
    }

    /** Для восстановления сессии при старте. */
    suspend fun restore(): RefreshOutcome = mutex.withLock { refreshLocked() }

    /** Выход ждёт текущий refresh и берёт самый свежий токен. */
    suspend fun <T> exclusive(block: suspend () -> T): T = mutex.withLock { block() }

    private suspend fun refreshLocked(): RefreshOutcome {
        val generation = session.generation()
        val token = store.readRefreshToken() ?: return RefreshOutcome.NoToken
        val result = gateway.refresh(token)
        val pair = result.getOrNull() ?: return handleFailure(result.exceptionOrNull()?.asAppError(), generation)
        if (generation != session.generation()) return RefreshOutcome.Stale
        store.saveRefreshToken(pair.refreshToken)
        session.updateAccessToken(pair.accessToken)
        return RefreshOutcome.Success(pair)
    }

    private suspend fun handleFailure(error: AppError?, generation: Int): RefreshOutcome {
        val rejected = error is AppError.Unauthorized || error is AppError.Validation || error is AppError.Forbidden
        if (!rejected) return RefreshOutcome.Unavailable(error ?: AppError.Unknown())
        if (generation != session.generation()) return RefreshOutcome.Stale
        store.clear()
        session.endSession(expired = true)
        return RefreshOutcome.Rejected
    }
}
