package dev.hostapp.mobile.feature.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Корневая ViewModel: восстанавливает сессию при старте и отдаёт `SessionState` навигации. */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val session: SessionManager,
    private val repository: AuthRepository,
) : ViewModel() {

    val state: StateFlow<SessionState> = session.state

    init {
        restore()
    }

    fun restore() {
        viewModelScope.launch { repository.restoreSession() }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    /** Сообщение «Сессия истекла» показано: сбрасываем флаг, чтобы оно не повторялось. */
    fun consumeExpired() = session.acknowledgeExpired()
}
