package dev.hostapp.mobile.feature.auth.ui.login

import dev.hostapp.mobile.core.ui.error.ErrorBanner

data class LoginUiState(
    val login: String = "",
    val password: String = "",
    val loginError: String? = null,
    val passwordError: String? = null,
    val banner: ErrorBanner? = null,
    val loading: Boolean = false,
    /** Секунд до конца блокировки после 429; 0 — вход доступен. */
    val lockSecondsLeft: Int = 0,
    /** Сервер сказал, что email не подтверждён: показываем кнопку перехода к подтверждению. */
    val offerVerifyEmail: Boolean = false,
) {
    val locked: Boolean get() = lockSecondsLeft > 0
}

sealed interface LoginEvent {
    data object OpenVerifyEmail : LoginEvent
}
