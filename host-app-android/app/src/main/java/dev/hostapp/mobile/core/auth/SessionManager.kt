package dev.hostapp.mobile.core.auth

import dev.hostapp.mobile.core.network.AppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Состояние сессии в памяти. Access-токен хранится только здесь.
 * [generation] растёт при входе, смене пароля и выходе: устаревшие результаты refresh отбрасываются.
 */
@Singleton
class SessionManager @Inject constructor() {
    private val _state = MutableStateFlow<SessionState>(SessionState.Restoring)
    private val access = AtomicReference<String?>(null)
    private val generationCounter = AtomicInteger(0)

    val state: StateFlow<SessionState> = _state.asStateFlow()

    fun accessToken(): String? = access.get()

    fun generation(): Int = generationCounter.get()

    fun markRestoring() {
        _state.value = SessionState.Restoring
    }

    fun markRestoreFailed(error: AppError) {
        _state.value = SessionState.RestoreFailed(error)
    }

    /** Новая сессия (вход, смена пароля): новый access и новое поколение. */
    fun beginSession(accessToken: String) {
        generationCounter.incrementAndGet()
        access.set(accessToken)
    }

    /** Результат refresh: меняется только access, поколение то же. */
    fun updateAccessToken(accessToken: String) {
        access.set(accessToken)
    }

    fun activate(user: UserProfile) {
        _state.value = SessionState.Active(user)
    }

    fun endSession(expired: Boolean) {
        generationCounter.incrementAndGet()
        access.set(null)
        _state.value = SessionState.LoggedOut(expired)
    }

    fun acknowledgeExpired() {
        if ((_state.value as? SessionState.LoggedOut)?.expired == true) {
            _state.value = SessionState.LoggedOut(expired = false)
        }
    }
}
