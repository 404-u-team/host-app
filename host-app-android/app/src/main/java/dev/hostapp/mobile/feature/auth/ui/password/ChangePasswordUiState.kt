package dev.hostapp.mobile.feature.auth.ui.password

import dev.hostapp.mobile.core.ui.error.ErrorBanner

data class ChangePasswordUiState(
    val current: String = "",
    val new: String = "",
    val repeat: String = "",
    val currentError: String? = null,
    val newError: String? = null,
    val repeatError: String? = null,
    val banner: ErrorBanner? = null,
    val loading: Boolean = false,
)
