package dev.hostapp.mobile.feature.servers.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServersRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Ключ nav-аргумента, по которому [ServerDetailViewModel] получает id сервера. */
const val SERVER_DETAIL_ID_ARG = "serverId"

/** Одноразовые события экрана: список или навигация должны узнать об изменении. */
sealed interface ServerDetailEvent {
    data class Updated(val server: Server) : ServerDetailEvent

    data object Deleted : ServerDetailEvent
}

/**
 * Детальный экран legacy-сервера: загрузка по UUID, правка (только ADMIN) и удаление
 * вместе со связанными заявками. Все ошибки слоя data приходят как [AppError] в `Result`.
 */
@HiltViewModel
class ServerDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ServersRepository,
    session: SessionManager,
) : ViewModel() {

    private val serverId: String = savedStateHandle.get<String>(SERVER_DETAIL_ID_ARG).orEmpty()

    private val _state = MutableStateFlow(ServerDetailUiState())
    val state: StateFlow<ServerDetailUiState> = _state.asStateFlow()

    private val eventChannel = Channel<ServerDetailEvent>(Channel.BUFFERED)
    val events: Flow<ServerDetailEvent> = eventChannel.receiveAsFlow()

    private var loading = false

    init {
        // Роль может прийти позже восстановления сессии, поэтому следим за состоянием.
        viewModelScope.launch {
            session.state.collect { sessionState ->
                _state.update { it.copy(canManage = sessionState.canManageServers()) }
            }
        }
        load()
    }

    fun retry() = load()

    fun onEdit() {
        val current = _state.value
        val server = current.server ?: return
        if (!current.canManage || current.saving || current.deleting) return
        _state.update {
            it.copy(mode = ServerDetailMode.EDIT, form = ServerFormState.from(server), banner = null, bannerActionLabel = null)
        }
    }

    fun onCancelEdit() {
        val current = _state.value
        if (current.saving) return
        val server = current.server
        _state.update {
            it.copy(
                mode = if (server != null) ServerDetailMode.READ else ServerDetailMode.ERROR,
                form = server?.let(ServerFormState::from) ?: ServerFormState(),
                banner = null,
                bannerActionLabel = null,
            )
        }
    }

    fun onHostnameChange(value: String) = _state.update {
        it.copy(form = it.form.copy(hostname = value, hostnameError = null))
    }

    fun onIpv4Change(value: String) = _state.update {
        it.copy(form = it.form.copy(ipv4Text = value))
    }

    fun onIpv6Change(value: String) = _state.update {
        it.copy(form = it.form.copy(ipv6Text = value))
    }

    fun onCpuChange(value: Int) = _state.update {
        it.copy(form = it.form.copy(cpuCores = value, cpuCoresError = null))
    }

    fun onRamChange(value: Int) = _state.update {
        it.copy(form = it.form.copy(ramGb = value, ramGbError = null))
    }

    fun onDiskChange(value: Int) = _state.update {
        it.copy(form = it.form.copy(diskGb = value, diskGbError = null))
    }

    fun save() {
        val current = _state.value
        if (current.mode != ServerDetailMode.EDIT || current.saving || current.deleting) return
        val validated = validate(current.form)
        if (validated.hasErrors) {
            _state.update { it.copy(form = validated) }
            return
        }
        _state.update { it.copy(form = validated, saving = true, banner = null, bannerActionLabel = null) }
        viewModelScope.launch {
            val result = repository.update(serverId, validated.toDraft())
            result.fold(
                onSuccess = { server ->
                    _state.update {
                        it.copy(
                            mode = ServerDetailMode.READ,
                            server = server,
                            form = ServerFormState.from(server),
                            saving = false,
                            banner = null,
                            bannerActionLabel = null,
                            message = "Изменения сохранены",
                        )
                    }
                    eventChannel.trySend(ServerDetailEvent.Updated(server))
                },
                onFailure = { error -> handleSaveError(error.asAppError()) },
            )
        }
    }

    fun requestDelete() {
        val current = _state.value
        if (!current.canManage || current.server == null || current.saving || current.deleting) return
        _state.update { it.copy(deleteDialogVisible = true) }
    }

    fun dismissDelete() {
        if (_state.value.deleting) return
        _state.update { it.copy(deleteDialogVisible = false) }
    }

    fun confirmDelete() {
        val current = _state.value
        if (!current.canManage || current.server == null || current.deleting) return
        _state.update { it.copy(deleting = true, banner = null, bannerActionLabel = null) }
        viewModelScope.launch {
            repository.delete(serverId).fold(
                onSuccess = {
                    _state.update { it.copy(deleting = false, deleteDialogVisible = false) }
                    eventChannel.trySend(ServerDetailEvent.Deleted)
                },
                onFailure = { error -> handleDeleteError(error.asAppError()) },
            )
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    private fun load() {
        if (loading) return
        if (serverId.isBlank()) {
            _state.update {
                it.copy(
                    mode = ServerDetailMode.ERROR,
                    notFound = true,
                    banner = ErrorBanner(
                        title = "Сервер не найден",
                        text = "Откройте сервер из списка ещё раз.",
                    ),
                )
            }
            return
        }
        loading = true
        _state.update {
            it.copy(
                mode = ServerDetailMode.LOADING,
                banner = null,
                bannerActionLabel = null,
                notFound = false,
                saving = false,
                deleting = false,
                deleteDialogVisible = false,
            )
        }
        viewModelScope.launch {
            val result = repository.get(serverId)
            loading = false
            result.fold(
                onSuccess = { server ->
                    _state.update {
                        it.copy(
                            mode = ServerDetailMode.READ,
                            server = server,
                            form = ServerFormState.from(server),
                            banner = null,
                            bannerActionLabel = null,
                            notFound = false,
                            saving = false,
                            deleting = false,
                            deleteDialogVisible = false,
                        )
                    }
                },
                onFailure = { error ->
                    val appError = error.asAppError()
                    _state.update {
                        if (appError is AppError.NotFound) {
                            it.copy(
                                mode = ServerDetailMode.ERROR,
                                server = null,
                                banner = notFoundBanner(appError),
                                bannerActionLabel = null,
                                notFound = true,
                            )
                        } else {
                            it.copy(
                                mode = ServerDetailMode.ERROR,
                                banner = appError.toBanner(),
                                bannerActionLabel = null,
                                notFound = false,
                            )
                        }
                    }
                },
            )
        }
    }

    private fun handleSaveError(error: AppError) {
        when (error) {
            is AppError.NotFound -> _state.update {
                it.copy(
                    mode = ServerDetailMode.ERROR,
                    saving = false,
                    notFound = true,
                    banner = ErrorBanner(
                        title = "Сервер не найден",
                        text = "Возможно, его удалили, пока вы редактировали.",
                        correlationId = error.correlationId,
                    ),
                    bannerActionLabel = null,
                )
            }
            is AppError.Forbidden -> _state.update {
                it.copy(
                    mode = ServerDetailMode.READ,
                    saving = false,
                    banner = ErrorBanner(
                        title = "Недостаточно прав",
                        text = "Изменять серверы может только администратор.",
                        correlationId = error.correlationId,
                    ),
                    bannerActionLabel = null,
                )
            }
            is AppError.Conflict -> _state.update {
                it.copy(
                    mode = ServerDetailMode.READ,
                    saving = false,
                    banner = ErrorBanner(
                        title = "Данные изменились",
                        text = "Пока вы редактировали, сервер обновил другой пользователь. Обновите карточку.",
                        correlationId = error.correlationId,
                    ),
                    bannerActionLabel = "Обновить",
                )
            }
            is AppError.Validation -> _state.update { state ->
                val form = state.form.copy(
                    hostnameError = error.fields["hostname"],
                    cpuCoresError = error.fields["cpu_cores"] ?: error.fields["cpuCores"],
                    ramGbError = error.fields["ram_gb"] ?: error.fields["ramGb"],
                    diskGbError = error.fields["disk_gb"] ?: error.fields["diskGb"],
                )
                val mapped = form.hostnameError != null || form.cpuCoresError != null ||
                    form.ramGbError != null || form.diskGbError != null
                state.copy(
                    saving = false,
                    form = form,
                    banner = if (mapped) {
                        null
                    } else {
                        ErrorBanner(
                            title = "Проверьте данные",
                            text = error.message,
                            correlationId = error.correlationId,
                        )
                    },
                    bannerActionLabel = null,
                )
            }
            else -> _state.update {
                it.copy(saving = false, banner = error.toBanner(), bannerActionLabel = null)
            }
        }
    }

    private fun handleDeleteError(error: AppError) {
        when (error) {
            is AppError.NotFound -> _state.update {
                it.copy(
                    mode = ServerDetailMode.ERROR,
                    deleting = false,
                    deleteDialogVisible = false,
                    notFound = true,
                    banner = ErrorBanner(
                        title = "Сервер не найден",
                        text = "Возможно, его уже удалили.",
                        correlationId = error.correlationId,
                    ),
                    bannerActionLabel = null,
                )
            }
            is AppError.Forbidden -> _state.update {
                it.copy(
                    mode = ServerDetailMode.READ,
                    deleting = false,
                    deleteDialogVisible = false,
                    banner = ErrorBanner(
                        title = "Недостаточно прав",
                        text = "Удалять серверы может только администратор.",
                        correlationId = error.correlationId,
                    ),
                    bannerActionLabel = null,
                )
            }
            else -> _state.update {
                it.copy(
                    mode = ServerDetailMode.READ,
                    deleting = false,
                    deleteDialogVisible = false,
                    banner = error.toBanner(),
                    bannerActionLabel = null,
                )
            }
        }
    }

    /** Локальная проверка до сети: пустой hostname и неположительные ресурсы. */
    private fun validate(form: ServerFormState): ServerFormState = form.copy(
        hostnameError = if (form.hostname.isBlank()) "Укажите hostname" else null,
        cpuCoresError = if (form.cpuCores < 1) "Введите целое число больше нуля" else null,
        ramGbError = if (form.ramGb < 1) "Введите целое число больше нуля" else null,
        diskGbError = if (form.diskGb < 1) "Введите целое число больше нуля" else null,
    )

    private fun notFoundBanner(error: AppError): ErrorBanner = ErrorBanner(
        title = "Сервер не найден",
        text = "Возможно, его удалили или ссылка устарела.",
        correlationId = error.correlationId,
    )

    private fun SessionState.canManageServers(): Boolean =
        (this as? SessionState.Active)?.user?.roles?.contains(Role.ADMIN) == true
}
