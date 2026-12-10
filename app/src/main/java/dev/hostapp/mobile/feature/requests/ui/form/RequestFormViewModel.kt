package dev.hostapp.mobile.feature.requests.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Разовые события формы: интегратор решает, куда перейти и какой показать snackbar. */
sealed interface RequestFormEvent {
    /** [created] = true для `POST`, false для `PUT`. */
    data class Saved(val request: Request, val created: Boolean) : RequestFormEvent
}

/**
 * Форма создания и редактирования заявки.
 *
 * Создание: пустой черновик, `POST /api/requests`. Редактирование: `start(requestId)`
 * подгружает заявку и сохраняет [Request.version], `PUT /api/requests/{id}`.
 * Ошибки 403/404/409 обрабатываются отдельно, 409 с `VERSION_CONFLICT` поднимает
 * [RequestFormUiState.versionConflict] для диалога «обновите карточку».
 */
@HiltViewModel
class RequestFormViewModel @Inject constructor(
    private val requests: RequestsRepository,
    private val references: ReferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RequestFormUiState())
    val state: StateFlow<RequestFormUiState> = _state.asStateFlow()

    private val _events = Channel<RequestFormEvent>(Channel.BUFFERED)
    val events: Flow<RequestFormEvent> = _events.receiveAsFlow()

    private var started = false

    /** Вызывается один раз из Route: `null` — создание, иначе загрузка заявки. */
    fun start(requestId: String?) {
        if (started) return
        started = true
        loadReferences()
        if (requestId.isNullOrBlank()) {
            _state.update { it.copy(mode = RequestFormMode.CREATE, requestId = null, version = null) }
        } else {
            _state.update { it.copy(mode = RequestFormMode.EDIT, requestId = requestId) }
            loadRequest(requestId)
        }
    }

    fun onExternalIdChange(value: String) =
        _state.update { it.copy(externalId = value, errors = it.errors.copy(externalId = null)) }

    fun onTitleChange(value: String) =
        _state.update { it.copy(title = value, errors = it.errors.copy(title = null)) }

    fun onDescriptionChange(value: String) =
        _state.update { it.copy(description = value, errors = it.errors.copy(description = null)) }

    fun onReferenceSelect(referenceId: String) =
        _state.update { it.copy(referenceId = referenceId, errors = it.errors.copy(referenceId = null)) }

    fun onCpuChange(value: Int) =
        _state.update { it.copy(cpuCores = value, errors = it.errors.copy(cpuCores = null)) }

    fun onRamChange(value: Int) =
        _state.update { it.copy(ramGb = value, errors = it.errors.copy(ramGb = null)) }

    fun onDiskChange(value: Int) =
        _state.update { it.copy(diskGb = value, errors = it.errors.copy(diskGb = null)) }

    fun onUrgentChange(value: Boolean) = _state.update { it.copy(urgent = value) }

    fun onTagInputChange(value: String) =
        _state.update { it.copy(tagInput = value, errors = it.errors.copy(tags = null)) }

    fun onAddTag(raw: String) {
        val s = _state.value
        val error = RequestDraftValidator.tagError(raw, s.tags)
        if (error != null) {
            _state.update { it.copy(errors = it.errors.copy(tags = error)) }
            return
        }
        val tag = RequestDraftValidator.normalizeTag(raw) ?: return
        _state.update {
            it.copy(tags = it.tags + tag, tagInput = "", errors = it.errors.copy(tags = null))
        }
    }

    fun onRemoveTag(tag: String) =
        _state.update { it.copy(tags = it.tags.filterNot { it == tag }, errors = it.errors.copy(tags = null)) }

    /** Повторная загрузка после сетевой ошибки: заявки в режиме редактирования или списка ОС. */
    fun retryLoad() {
        val s = _state.value
        if (s.mode == RequestFormMode.EDIT && s.requestId != null) {
            loadRequest(s.requestId)
        } else {
            loadReferences()
        }
    }

    fun loadReferences() {
        _state.update { it.copy(referencesLoading = true, referencesError = null) }
        viewModelScope.launch {
            references.list()
                .onSuccess { list ->
                    val sorted = list.sortedWith(
                        compareByDescending<OsReference> { it.enabled }.thenBy { it.name.lowercase() },
                    )
                    _state.update { it.copy(references = sorted, referencesLoading = false, referencesError = null) }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            referencesLoading = false,
                            referencesError = "Не удалось загрузить список ОС",
                        )
                    }
                }
        }
    }

    /** Обновление карточки по кнопке из диалога конфликта версий. */
    fun reloadAfterConflict() {
        _state.update { it.copy(versionConflict = false) }
        val id = _state.value.requestId ?: return
        loadRequest(id)
    }

    fun dismissVersionConflict() = _state.update { it.copy(versionConflict = false) }

    fun submit() {
        val s = _state.value
        if (s.saving || s.initialLoading || s.loadError != null) return
        if (s.mode == RequestFormMode.EDIT && (s.requestId == null || s.version == null)) {
            _state.update {
                it.copy(banner = ErrorBanner("Не удалось сохранить", "Заявка не загружена. Повторите попытку."))
            }
            return
        }
        val draft = s.toDraft()
        val errors = RequestDraftValidator.validate(draft)
        if (errors.hasAny) {
            _state.update { it.copy(errors = errors, banner = null, notFound = false) }
            return
        }

        _state.update { it.copy(saving = true, banner = null, notFound = false, errors = RequestFormFieldErrors()) }
        viewModelScope.launch {
            val result = if (s.mode == RequestFormMode.CREATE) {
                requests.create(draft)
            } else {
                requests.update(s.requestId!!, draft, s.version!!)
            }
            result
                .onSuccess { request ->
                    _state.update { current ->
                        current.copy(
                            saving = false,
                            version = request.version,
                            savedExternalId = request.externalId,
                        )
                    }
                    _events.send(RequestFormEvent.Saved(request, created = s.mode == RequestFormMode.CREATE))
                }
                .onFailure { error ->
                    handleError(error.asAppError())
                }
        }
    }

    private fun loadRequest(id: String) {
        _state.update { it.copy(initialLoading = true, loadError = null, loadNotFound = false) }
        viewModelScope.launch {
            requests.get(id)
                .onSuccess { request ->
                    _state.update {
                        it.copy(
                            initialLoading = false,
                            loadError = null,
                            loadNotFound = false,
                            version = request.version,
                            savedExternalId = request.externalId,
                            externalId = request.externalId,
                            title = request.title,
                            description = request.description,
                            referenceId = request.referenceId,
                            cpuCores = request.cpuCores,
                            ramGb = request.ramGb,
                            diskGb = request.diskGb,
                            urgent = request.urgent,
                            tags = RequestDraftValidator.normalizeTags(request.tags),
                            tagInput = "",
                            errors = RequestFormFieldErrors(),
                            banner = null,
                        )
                    }
                }
                .onFailure { error ->
                    val appError = error.asAppError()
                    if (appError is AppError.NotFound) {
                        _state.update {
                            it.copy(
                                initialLoading = false,
                                loadNotFound = true,
                                loadError = null,
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(initialLoading = false, loadError = appError.toFormBanner())
                        }
                    }
                }
        }
    }

    private fun handleError(error: AppError) {
        when (error) {
            is AppError.Validation -> {
                val fieldErrors = error.fields.toFieldErrors()
                _state.update {
                    it.copy(
                        saving = false,
                        errors = fieldErrors,
                        banner = if (fieldErrors.hasAny) null else error.toBanner(),
                    )
                }
            }
            is AppError.Conflict -> {
                if (error.versionConflict) {
                    _state.update { it.copy(saving = false, versionConflict = true, banner = null) }
                } else {
                    _state.update { it.copy(saving = false, banner = error.toFormBanner()) }
                }
            }
            is AppError.NotFound -> _state.update {
                it.copy(
                    saving = false,
                    notFound = true,
                    banner = ErrorBanner(
                        title = "Заявка не найдена",
                        text = "Возможно, её удалили или перенесли в архив.",
                        correlationId = error.correlationId,
                    ),
                )
            }
            else -> _state.update { it.copy(saving = false, banner = error.toFormBanner()) }
        }
    }

    /**
     * Ключи `fields` у `PUT` могут быть как `title`, так и `data.title`,
     * поэтому поле ищется по точному имени или по суффиксу после точки.
     */
    private fun Map<String, String>.toFieldErrors(): RequestFormFieldErrors {
        fun pick(name: String): String? =
            entries.firstOrNull { (key, _) -> key == name || key.endsWith(".$name") }?.value
        return RequestFormFieldErrors(
            externalId = pick("externalId"),
            title = pick("title"),
            description = pick("description"),
            referenceId = pick("referenceId"),
            cpuCores = pick("cpuCores"),
            ramGb = pick("ramGb"),
            diskGb = pick("diskGb"),
            tags = pick("tags"),
        )
    }

    private fun AppError.toFormBanner(): ErrorBanner = when (this) {
        is AppError.Forbidden -> ErrorBanner(
            title = "Недостаточно прав",
            text = "Это действие доступно редактору или администратору.",
            correlationId = correlationId,
        )
        is AppError.NotFound -> ErrorBanner(
            title = "Заявка не найдена",
            text = "Возможно, её удалили или перенесли в архив.",
            correlationId = correlationId,
        )
        else -> toBanner()
    }
}
