package dev.hostapp.mobile.feature.auth.ui.register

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val pendingSignup: PendingSignup,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val eventChannel = EventChannel<RegisterEvent>()
    val events = eventChannel.events

    fun onNameChange(v: String) = _state.update { it.copy(name = v, nameError = null) }
    fun onSurnameChange(v: String) = _state.update { it.copy(surname = v, surnameError = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null) }
    fun onRepeatChange(v: String) = _state.update { it.copy(repeat = v, repeatError = null) }

    fun submit() {
        val s = _state.value
        if (s.loading) return
        val checked = s.copy(
            nameError = AuthValidators.name(s.name),
            surnameError = AuthValidators.surname(s.surname),
            emailError = AuthValidators.email(s.email),
            passwordError = AuthValidators.newPassword(s.password),
            repeatError = AuthValidators.repeat(s.password, s.repeat),
        )
        if (listOf(checked.nameError, checked.surnameError, checked.emailError, checked.passwordError, checked.repeatError).any { it != null }) {
            _state.value = checked
            return
        }
        _state.update { it.copy(loading = true, banner = null) }
        val email = s.email.trim()
        viewModelScope.launch {
            val result = repository.register(s.name.trim(), s.surname.trim(), email, s.password)
            _state.update { it.copy(loading = false) }
            result.fold(
                onSuccess = { onRegistered(it.verificationRequired, email, s.password) },
                onFailure = { handleError(it.asAppError()) },
            )
        }
    }

    private suspend fun onRegistered(verificationRequired: Boolean, email: String, password: String) {
        if (verificationRequired) {
            pendingSignup.set(email, password)
            eventChannel.send(RegisterEvent.OpenVerifyEmail)
            return
        }
        // Подтверждение почты на сервере отключено: сразу входим теми же данными.
        _state.update { it.copy(loading = true) }
        val login = repository.login(email, password)
        _state.update { it.copy(loading = false) }
        if (login.isFailure) {
            _state.update { it.copy(banner = ErrorBanner("Аккаунт создан. Войдите с вашим email и паролем.")) }
        }
    }

    private fun handleError(error: AppError) {
        when {
            error is AppError.Conflict ->
                _state.update { it.copy(emailError = "Пользователь с таким email уже зарегистрирован") }
            error is AppError.Validation && error.fields.isNotEmpty() -> _state.update {
                it.copy(
                    nameError = error.fields["name"],
                    surnameError = error.fields["surname"],
                    emailError = error.fields["email"],
                    passwordError = error.fields["password"],
                )
            }
            error is AppError.Validation && error.message.contains("email", ignoreCase = true) ->
                _state.update { it.copy(emailError = error.message) }
            else -> _state.update { it.copy(banner = error.toBanner()) }
        }
    }
}
