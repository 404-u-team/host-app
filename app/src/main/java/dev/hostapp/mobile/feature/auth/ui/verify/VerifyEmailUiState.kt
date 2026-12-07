package dev.hostapp.mobile.feature.auth.ui.verify

import dev.hostapp.mobile.core.ui.error.ErrorBanner

data class VerifyEmailUiState(
    val email: String = "",
    val code: String = "",
    val codeError: String? = null,
    val banner: ErrorBanner? = null,
    val loading: Boolean = false,
    val resendLoading: Boolean = false,
    /** Секунд до следующей повторной отправки (после успешной отправки); 0 — можно слать. */
    val resendCooldown: Int = 0,
) {
    val canResend: Boolean get() = !loading && !resendLoading && resendCooldown == 0
}

sealed interface VerifyEmailEvent {
    /** Нет данных регистрации (например, процесс пересоздан): вернуться ко входу. */
    data object BackToLogin : VerifyEmailEvent

    data class ShowMessage(val text: String) : VerifyEmailEvent
}
