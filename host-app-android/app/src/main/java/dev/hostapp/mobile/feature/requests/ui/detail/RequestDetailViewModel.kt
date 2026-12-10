package dev.hostapp.mobile.feature.requests.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Загружает заявку по id и выполняет действия детального экрана.
 *
 * Версия для оптимистичной блокировки всегда берётся из последней успешно загруженной карточки
 * ([Request.version]); после archive/restore локальное состояние заменяется ответом сервера,
 * поэтому следующая мутация уходит уже с новой версией.
 */
@HiltViewModel
class RequestDetailViewModel @Inject constructor(
    private val repository: RequestsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RequestDetailUiState())
    val state: StateFlow<RequestDetailUiState> = _state.asStateFlow()

    private val eventChannel = Channel<RequestDetailEvent>(Channel.BUFFERED)
    val events: Flow<RequestDetailEvent> = eventChannel.receiveAsFlow()

    private var loadedRequestId: String? = null
    private var loadJob: Job? = null

    /** Вызывается роутой один раз на id; повторный вызов с тем же id не перезагружает карточку. */
    fun load(requestId: String) {
        if (requestId.isBlank()) return
        val sameRequest = loadedRequestId == requestId
        if (sameRequest && (loadJob?.isActive == true || _state.value.status == RequestDetailStatus.CONTENT)) {
            return
        }
        if (!sameRequest) {
            loadedRequestId = requestId
            // Роль пришла из навигатора раньше загрузки: при смене заявки её не теряем.
            _state.value = RequestDetailUiState(
                requestId = requestId,
                canManageStatus = _state.value.canManageStatus,
            )
        }
        fetch(requestId)
    }

    /** ADMIN-возможность приходит из навигатора (`UserProfile.roles` содержит `Role.ADMIN`). */
    fun setCanManageStatus(canManage: Boolean) {
        _state.update { it.copy(canManageStatus = canManage) }
    }

    /** «Повторить» после ошибки и «Обновить карточку» после конфликта версий. */
    fun reload() {
        val id = loadedRequestId ?: _state.value.requestId
        if (id.isBlank()) return
        fetch(id)
    }

    private fun fetch(id: String) {
        loadJob?.cancel()
        val hasContent = _state.value.status == RequestDetailStatus.CONTENT && _state.value.request != null
        _state.update {
            it.copy(
                status = if (hasContent) RequestDetailStatus.CONTENT else RequestDetailStatus.LOADING,
                banner = if (hasContent) it.banner else null,
                versionConflict = false,
            )
        }
        loadJob = viewModelScope.launch {
            repository.get(id).fold(
                onSuccess = { request ->
                    _state.update {
                        it.copy(
                            status = RequestDetailStatus.CONTENT,
                            request = request,
                            banner = null,
                            versionConflict = false,
                        )
                    }
                },
                onFailure = { throwable -> handleLoadFailure(throwable.asAppError()) },
            )
        }
    }

    private fun handleLoadFailure(error: AppError) {
        if (error is AppError.NotFound) {
            _state.update {
                it.copy(
                    status = RequestDetailStatus.NOT_FOUND,
                    request = null,
                    banner = null,
                    versionConflict = false,
                    pendingConfirmation = null,
                )
            }
            return
        }
        val banner = error.toBanner()
        val hasContent = _state.value.status == RequestDetailStatus.CONTENT && _state.value.request != null
        _state.update {
            if (hasContent) {
                it.copy(banner = banner, versionConflict = false)
            } else {
                it.copy(
                    status = RequestDetailStatus.ERROR,
                    request = null,
                    banner = banner,
                    versionConflict = false,
                )
            }
        }
    }

    fun onEditRequested() {
        val request = _state.value.request ?: return
        if (!_state.value.canEdit) return
        eventChannel.trySend(RequestDetailEvent.EditRequest(request))
    }

    /** «В архив» спрашивает подтверждение; сама мутация — в [confirmAction]. */
    fun onArchiveRequested() {
        if (!_state.value.canArchive) return
        _state.update { it.copy(pendingConfirmation = RequestDetailConfirmation.ARCHIVE) }
    }

    fun onPermanentDeleteRequested() {
        if (!_state.value.canDeletePermanently) return
        _state.update { it.copy(pendingConfirmation = RequestDetailConfirmation.DELETE_PERMANENT) }
    }

    fun dismissConfirmation() {
        _state.update { it.copy(pendingConfirmation = null) }
    }

    fun confirmAction() {
        when (_state.value.pendingConfirmation) {
            RequestDetailConfirmation.ARCHIVE -> archive()
            RequestDetailConfirmation.DELETE_PERMANENT -> deletePermanently()
            null -> Unit
        }
    }

    fun restore() {
        val request = _state.value.request ?: return
        if (!_state.value.canRestore) return
        _state.update {
            it.copy(runningAction = RequestDetailAction.RESTORE, banner = null, versionConflict = false)
        }
        viewModelScope.launch {
            repository.restore(request.id, request.version).fold(
                onSuccess = { updated -> applyUpdated(updated, "Заявка восстановлена") },
                onFailure = { throwable -> handleActionFailure(throwable.asAppError()) },
            )
        }
    }

    /** «Изменить статус» открывает выбор; сам запрос — только после подтверждения. */
    fun onStatusChangeRequested() {
        if (!_state.value.canChangeStatus) return
        _state.update {
            it.copy(
                statusPickerVisible = true,
                selectedStatus = null,
                banner = null,
                versionConflict = false,
            )
        }
    }

    fun onStatusSelected(status: RequestStatus) {
        val current = _state.value
        if (!current.statusPickerVisible || current.busy) return
        if (status == current.request?.status) return
        _state.update { it.copy(selectedStatus = status) }
    }

    fun dismissStatusPicker() {
        if (_state.value.runningAction == RequestDetailAction.CHANGE_STATUS) return
        _state.update { it.copy(statusPickerVisible = false, selectedStatus = null) }
    }

    fun confirmStatusChange() {
        val current = _state.value
        val request = current.request ?: return
        val target = current.selectedStatus ?: return
        if (!current.canChangeStatus || target == request.status) return
        _state.update {
            it.copy(
                statusPickerVisible = false,
                selectedStatus = null,
                runningAction = RequestDetailAction.CHANGE_STATUS,
                banner = null,
                versionConflict = false,
            )
        }
        viewModelScope.launch {
            repository.setStatus(request.id, target).fold(
                onSuccess = { updated ->
                    applyUpdated(
                        updated,
                        "Статус изменён: «${RequestStatusLabels.of(updated.status.name)}»",
                    )
                },
                onFailure = { throwable -> handleActionFailure(throwable.asAppError()) },
            )
        }
    }

    private fun archive() {
        val request = _state.value.request ?: return
        if (!_state.value.canArchive) {
            _state.update { it.copy(pendingConfirmation = null) }
            return
        }
        _state.update {
            it.copy(
                pendingConfirmation = null,
                runningAction = RequestDetailAction.ARCHIVE,
                banner = null,
                versionConflict = false,
            )
        }
        viewModelScope.launch {
            repository.archive(request.id, request.version).fold(
                onSuccess = { updated -> applyUpdated(updated, "Заявка перенесена в архив") },
                onFailure = { throwable -> handleActionFailure(throwable.asAppError()) },
            )
        }
    }

    private fun deletePermanently() {
        val request = _state.value.request ?: return
        if (!_state.value.canDeletePermanently) {
            _state.update { it.copy(pendingConfirmation = null) }
            return
        }
        _state.update {
            it.copy(
                pendingConfirmation = null,
                runningAction = RequestDetailAction.DELETE_PERMANENT,
                banner = null,
                versionConflict = false,
            )
        }
        viewModelScope.launch {
            repository.deletePermanently(request.id).fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            status = RequestDetailStatus.NOT_FOUND,
                            request = null,
                            runningAction = null,
                            banner = null,
                            versionConflict = false,
                        )
                    }
                    // Сначала навигация, потом снэкбар: коллектор не должен задерживать переход.
                    eventChannel.send(RequestDetailEvent.Deleted(request.externalId))
                    eventChannel.send(RequestDetailEvent.ShowMessage("Заявка удалена навсегда"))
                },
                onFailure = { throwable -> handleActionFailure(throwable.asAppError()) },
            )
        }
    }

    private fun applyUpdated(updated: Request, message: String) {
        _state.update {
            it.copy(
                status = RequestDetailStatus.CONTENT,
                request = updated,
                runningAction = null,
                pendingConfirmation = null,
                banner = null,
                versionConflict = false,
            )
        }
        eventChannel.trySend(RequestDetailEvent.ShowMessage(message))
    }

    private fun handleActionFailure(error: AppError) {
        when (error) {
            is AppError.Conflict -> {
                val banner = if (error.versionConflict) {
                    ErrorBanner(
                        title = VERSION_CONFLICT_TITLE,
                        text = VERSION_CONFLICT_TEXT,
                    )
                } else {
                    error.toBanner()
                }
                _state.update {
                    it.copy(
                        runningAction = null,
                        pendingConfirmation = null,
                        versionConflict = error.versionConflict,
                        banner = banner,
                    )
                }
                eventChannel.trySend(
                    RequestDetailEvent.ShowMessage(
                        if (error.versionConflict) VERSION_CONFLICT_SNACKBAR else banner.text,
                    ),
                )
            }

            is AppError.NotFound -> {
                _state.update {
                    it.copy(
                        status = RequestDetailStatus.NOT_FOUND,
                        request = null,
                        runningAction = null,
                        pendingConfirmation = null,
                        banner = null,
                        versionConflict = false,
                    )
                }
                eventChannel.trySend(RequestDetailEvent.ShowMessage("Заявка не найдена"))
            }

            is AppError.Forbidden -> {
                val banner = error.toBanner()
                _state.update {
                    it.copy(
                        runningAction = null,
                        pendingConfirmation = null,
                        versionConflict = false,
                        banner = banner,
                    )
                }
                eventChannel.trySend(RequestDetailEvent.ShowMessage(banner.title ?: "Недостаточно прав"))
            }

            else -> {
                val banner = error.toBanner()
                _state.update {
                    it.copy(
                        runningAction = null,
                        pendingConfirmation = null,
                        versionConflict = false,
                        banner = banner,
                    )
                }
                eventChannel.trySend(RequestDetailEvent.ShowMessage(banner.text))
            }
        }
    }

    private companion object {
        const val VERSION_CONFLICT_TITLE = "Данные изменились"
        const val VERSION_CONFLICT_TEXT = "Пока вы редактировали, заявку обновил другой пользователь."
        const val VERSION_CONFLICT_SNACKBAR = "Данные изменились, обновите карточку"
    }
}
