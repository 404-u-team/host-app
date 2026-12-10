package dev.hostapp.mobile.feature.requests.ui.form

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.requests.domain.RequestDraft

/** Режим формы: создание новой заявки или редактирование существующей. */
enum class RequestFormMode { CREATE, EDIT }

/** Ошибки полей формы; `null` — поле валидно. */
data class RequestFormFieldErrors(
    val externalId: String? = null,
    val title: String? = null,
    val description: String? = null,
    val referenceId: String? = null,
    val cpuCores: String? = null,
    val ramGb: String? = null,
    val diskGb: String? = null,
    val tags: String? = null,
) {
    val hasAny: Boolean
        get() = externalId != null ||
            title != null ||
            description != null ||
            referenceId != null ||
            cpuCores != null ||
            ramGb != null ||
            diskGb != null ||
            tags != null
}

/**
 * Состояние формы заявки. Текстовые поля хранятся строками, чтобы не терять ввод
 * при ошибках; в [RequestDraft] они превращаются через [toDraft].
 */
data class RequestFormUiState(
    val mode: RequestFormMode = RequestFormMode.CREATE,
    val requestId: String? = null,
    /** Версия загруженной заявки для `PUT`; в режиме создания всегда `null`. */
    val version: Long? = null,
    /** ID, с которым заявка пришла с сервера: нужен для заголовка и подсказок. */
    val savedExternalId: String? = null,
    val initialLoading: Boolean = false,
    val loadError: ErrorBanner? = null,
    val loadNotFound: Boolean = false,
    val externalId: String = "",
    val title: String = "",
    val description: String = "",
    val referenceId: String? = null,
    val references: List<OsReference> = emptyList(),
    val referencesLoading: Boolean = false,
    val referencesError: String? = null,
    val cpuCores: Int = RequestDraftDefaults.CPU_CORES,
    val ramGb: Int = RequestDraftDefaults.RAM_GB,
    val diskGb: Int = RequestDraftDefaults.DISK_GB,
    val urgent: Boolean = false,
    val tags: List<String> = emptyList(),
    val tagInput: String = "",
    val errors: RequestFormFieldErrors = RequestFormFieldErrors(),
    val banner: ErrorBanner? = null,
    val saving: Boolean = false,
    /** 409 VERSION_CONFLICT: показываем диалог «данные изменились». */
    val versionConflict: Boolean = false,
    /** 404 при сохранении: заявку удалили, пока пользователь редактировал. */
    val notFound: Boolean = false,
) {
    val editing: Boolean get() = mode == RequestFormMode.EDIT

    /** Список ОС ещё не готов — выбирать нечего. */
    val referencePickerEnabled: Boolean
        get() = !saving && !referencesLoading && references.isNotEmpty()
}

/**
 * Черновик запроса из полей формы. Описание API требует строкой, поэтому пустое
 * значение отправляется как `""`, а не как `null`; `externalId` наоборот — `null`.
 */
fun RequestFormUiState.toDraft(): RequestDraft = RequestDraft(
    externalId = RequestDraftValidator.normalizeExternalId(externalId),
    title = title.trim(),
    description = description.trim(),
    referenceId = referenceId.orEmpty(),
    cpuCores = cpuCores,
    ramGb = ramGb,
    diskGb = diskGb,
    urgent = urgent,
    tags = RequestDraftValidator.normalizeTags(tags),
)
