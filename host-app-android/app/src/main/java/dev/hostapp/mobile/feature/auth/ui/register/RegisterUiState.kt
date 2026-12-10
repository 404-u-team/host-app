package dev.hostapp.mobile.feature.auth.ui.register

import dev.hostapp.mobile.core.ui.error.ErrorBanner

data class RegisterUiState(
    val name: String = "",
    val surname: String = "",
    val email: String = "",
    val password: String = "",
    val repeat: String = "",
    val nameError: String? = null,
    val surnameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val repeatError: String? = null,
    val banner: ErrorBanner? = null,
    val loading: Boolean = false,
)

sealed interface RegisterEvent {
    /** Код отправлен (или нужно запросить его заново): открыть подтверждение email. */
    data object OpenVerifyEmail : RegisterEvent
}
