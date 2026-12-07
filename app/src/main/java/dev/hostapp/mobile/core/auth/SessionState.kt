package dev.hostapp.mobile.core.auth

import dev.hostapp.mobile.core.network.AppError

sealed interface SessionState {
    /** Идёт восстановление сессии из сохранённого refresh. */
    data object Restoring : SessionState

    /** Не удалось восстановить из-за сети или сервера; refresh сохранён. */
    data class RestoreFailed(val error: AppError) : SessionState

    /** [expired] = сессия закончилась сама (refresh отклонён), нужно показать сообщение. */
    data class LoggedOut(val expired: Boolean = false) : SessionState

    data class Active(val user: UserProfile) : SessionState
}
