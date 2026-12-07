package dev.hostapp.mobile.feature.auth.ui.verify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
class VerifyEmailViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val pendingSignup: PendingSignup,
) : ViewModel() {

    private val _state = MutableStateFlow(VerifyEmailUiState(email = pendingSignup.current?.email.orEmpty()))
    val state: StateFlow<VerifyEmailUiState> = _state.asStateFlow()

    private val eventChannel = EventChannel<VerifyEmailEvent>()
    val events = eventChannel.events

    private var cooldownJob: Job? = null

    /** Email уже подтверждён, но вход не удался: повторять verify нельзя, только вход. */
    private var verified = false

    init {
        if (pendingSignup.current == null) eventChannel.send(VerifyEmailEvent.BackToLogin)
    }

    /** Код, для которого уже запускалась автоотправка: повторный ввод того же кода её не повторяет. */
    private var autoSubmittedCode: String? = null

    fun onCodeChange(value: String) {
        val code = value.filter(Char::isDigit).take(AuthValidators.CODE_LENGTH)
        _state.update { it.copy(code = code, codeError = null) }
        if (code.length < AuthValidators.CODE_LENGTH) {
            autoSubmittedCode = null
            return
        }
        if (autoSubmittedCode == code || _state.value.loading) return
        autoSubmittedCode = code
        submit()
    }

    fun submit() {
        val pending = pendingSignup.current ?: return eventChannel.send(VerifyEmailEvent.BackToLogin)
        val current = _state.value
        if (current.loading) return
        if (!verified) {
            val error = AuthValidators.code(current.code)
            if (error != null) {
                _state.update { it.copy(codeError = error) }
                return
            }
        }
        _state.update { it.copy(loading = true, banner = null) }
        viewModelScope.launch {
            if (!verified) {
                val result = repository.verifyEmail(pending.email, current.code)
                val error = result.exceptionOrNull()?.asAppError()
                if (error != null) {
                    _state.update { it.copy(loading = false, banner = error.toBanner()) }
                    return@launch
                }
                verified = true
            }
            val login = repository.login(pending.email, pending.password)
            _state.update { it.copy(loading = false) }
            val loginError = login.exceptionOrNull()?.asAppError()
            if (loginError == null) {
                pendingSignup.clear()
            } else {
                val base = loginError.toBanner()
                _state.update { it.copy(banner = base.copy(title = "Email подтверждён, но войти не удалось")) }
            }
        }
    }

    fun resend() {
        val pending = pendingSignup.current ?: return eventChannel.send(VerifyEmailEvent.BackToLogin)
        if (!_state.value.canResend) return
        _state.update { it.copy(resendLoading = true, banner = null) }
        viewModelScope.launch {
            val result = repository.resendCode(pending.email, pending.password)
            _state.update { it.copy(resendLoading = false) }
            val error = result.exceptionOrNull()?.asAppError()
            if (error == null) {
                eventChannel.send(VerifyEmailEvent.ShowMessage("Код отправлен на ${pending.email}"))
                startCooldown()
            } else {
                _state.update { it.copy(banner = error.toBanner()) }
            }
        }
    }

    fun onBackToLogin() {
        pendingSignup.clear()
    }

    private fun startCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            var left = RESEND_COOLDOWN_SECONDS
            while (left > 0) {
                _state.update { it.copy(resendCooldown = left) }
                delay(1_000)
                left--
            }
            _state.update { it.copy(resendCooldown = 0) }
        }
    }

    companion object {
        /** Бэкенд не принимает повторную отправку чаще раза в 60 секунд. */
        const val RESEND_COOLDOWN_SECONDS = 60
    }
}
