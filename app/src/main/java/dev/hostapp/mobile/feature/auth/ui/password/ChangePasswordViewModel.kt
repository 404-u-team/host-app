package dev.hostapp.mobile.feature.auth.ui.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.AuthValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Принудительная смена временного пароля. После успеха сессия обновляется сама, экран закрывается по `SessionState`. */
@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()

    fun onCurrentChange(v: String) = _state.update { it.copy(current = v, currentError = null) }
    fun onNewChange(v: String) = _state.update { it.copy(new = v, newError = null) }
    fun onRepeatChange(v: String) = _state.update { it.copy(repeat = v, repeatError = null) }

    fun submit() {
        val s = _state.value
        if (s.loading) return
        val currentError = AuthValidators.currentPassword(s.current)
        val newError = AuthValidators.newPassword(s.new) ?: AuthValidators.differsFromCurrent(s.current, s.new)
        val repeatError = AuthValidators.repeat(s.new, s.repeat)
        if (currentError != null || newError != null || repeatError != null) {
            _state.update { it.copy(currentError = currentError, newError = newError, repeatError = repeatError) }
            return
        }
        _state.update { it.copy(loading = true, banner = null) }
        viewModelScope.launch {
            val result = repository.changePassword(s.current, s.new)
            _state.update { it.copy(loading = false) }
            result.exceptionOrNull()?.asAppError()?.let(::handleError)
        }
    }

    private fun handleError(error: AppError) {
        when {
            error is AppError.Validation && error.fields.isNotEmpty() -> _state.update {
                it.copy(currentError = error.fields["currentPassword"], newError = error.fields["newPassword"])
            }
            error is AppError.Validation || error is AppError.Unauthorized ->
                _state.update { it.copy(currentError = error.message) }
            else -> _state.update { it.copy(banner = error.toBanner()) }
        }
    }
}
