package dev.hostapp.mobile.feature.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.AuthValidators
import dev.hostapp.mobile.feature.auth.domain.PendingSignup
import dev.hostapp.mobile.feature.auth.ui.EventChannel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val pendingSignup: PendingSignup,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val eventChannel = EventChannel<LoginEvent>()
    val events = eventChannel.events

    private var lockJob: Job? = null

    fun onLoginChange(value: String) = _state.update { it.copy(login = value, loginError = null, offerVerifyEmail = false) }

    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null) }

    fun submit() {
        val current = _state.value
        if (current.loading || current.locked) return
        val loginError = AuthValidators.login(current.login)
        val passwordError = AuthValidators.currentPassword(current.password)
        if (loginError != null || passwordError != null) {
            _state.update { it.copy(loginError = loginError, passwordError = passwordError) }
            return
        }
        _state.update { it.copy(loading = true, banner = null, offerVerifyEmail = false) }
        viewModelScope.launch {
            val result = repository.login(current.login.trim(), current.password)
            val error = result.exceptionOrNull()?.asAppError()
            _state.update { it.copy(loading = false) }
            if (error != null) handleError(error)
        }
    }

    fun onVerifyEmailClick() {
        val current = _state.value
        pendingSignup.set(current.login.trim(), current.password)
        eventChannel.send(LoginEvent.OpenVerifyEmail)
    }

    private fun handleError(error: AppError) {
        when {
            error is AppError.RateLimited -> {
                _state.update { it.copy(banner = ErrorBanner(RATE_LIMIT_TEXT, correlationId = error.correlationId)) }
                startLock(error.retryAfterSeconds)
            }
            error is AppError.Unauthorized && error.message.startsWith(UNVERIFIED_PREFIX) ->
                _state.update { it.copy(banner = ErrorBanner(error.message, correlationId = error.correlationId), offerVerifyEmail = true) }
            error is AppError.Validation && error.fields.isNotEmpty() ->
                _state.update {
                    it.copy(loginError = error.fields["login"], passwordError = error.fields["password"], banner = null)
                }
            else -> _state.update { it.copy(banner = error.toBanner()) }
        }
    }

    private fun startLock(seconds: Int) {
        lockJob?.cancel()
        lockJob = viewModelScope.launch {
            var left = seconds
            while (left > 0) {
                _state.update { it.copy(lockSecondsLeft = left) }
                delay(1_000)
                left--
            }
            _state.update { it.copy(lockSecondsLeft = 0, banner = null) }
        }
    }

    companion object {
        const val RATE_LIMIT_TEXT = "Слишком много попыток входа. Подождите, пока закончится таймер."

        /** У бэкенда нет отдельного кода для неподтверждённого email: узнаём по началу сообщения. */
        const val UNVERIFIED_PREFIX = "Подтвердите email"
    }
}
