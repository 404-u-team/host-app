package dev.hostapp.mobile.feature.requests.ui.detail

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType

/** Что показывает экран: скелетон, карточку, экран ошибки или «не найдено». */
enum class RequestDetailStatus { LOADING, CONTENT, ERROR, NOT_FOUND }

/** Выполняемая сейчас мутация; блокирует повторные нажатия и включает лоадер кнопки. */
enum class RequestDetailAction { ARCHIVE, RESTORE, DELETE_PERMANENT, CHANGE_STATUS }

/** Опасные действия, которые сначала спрашивают подтверждение. */
enum class RequestDetailConfirmation { ARCHIVE, DELETE_PERMANENT }

/**
 * Состояние экрана заявки. [request] хранит последнюю успешно загруженную карточку: при ошибке
 * обновления или конфликте версий данные не прячем, а показываем плашку сверху.
 */
data class RequestDetailUiState(
    val requestId: String = "",
    val status: RequestDetailStatus = RequestDetailStatus.LOADING,
    val request: Request? = null,
    val banner: ErrorBanner? = null,
    /** 409 `VERSION_CONFLICT`: карточка устарела, предлагаем перечитать её. */
    val versionConflict: Boolean = false,
    val runningAction: RequestDetailAction? = null,
    val pendingConfirmation: RequestDetailConfirmation? = null,
    /** ADMIN-возможность приходит из навигатора, а не из карточки заявки. */
    val canManageStatus: Boolean = false,
    val statusPickerVisible: Boolean = false,
    /** Статус, выбранный в диалоге, но ещё не отправленный. */
    val selectedStatus: RequestStatus? = null,
) {
    val loading: Boolean get() = status == RequestDetailStatus.LOADING

    val busy: Boolean get() = runningAction != null

    /** Редактирование: активная заявка в статусе CREATED, кроме типа CANCEL. */
    val canEdit: Boolean get() = !busy && request?.isEditable() == true

    val canArchive: Boolean get() = !busy && request?.archived == false

    val canRestore: Boolean get() = !busy && request?.archived == true

    /** Окончательное удаление доступно только для архивной заявки; роль проверяет бэкенд. */
    val canDeletePermanently: Boolean get() = !busy && request?.archived == true

    /** Смена статуса — только ADMIN; остальные правила (403/409) проверяет бэкенд. */
    val canChangeStatus: Boolean get() = canManageStatus && !busy && request != null

    /** Текущий статус не предлагаем: менять его на себя бессмысленно и бэкенд это отклонит. */
    val statusOptions: List<RequestStatus>
        get() = request?.let { current -> RequestStatus.entries.filter { it != current.status } }.orEmpty()

    val canConfirmStatus: Boolean
        get() = !busy && selectedStatus != null && selectedStatus != request?.status

    val showActionPanel: Boolean get() = status == RequestDetailStatus.CONTENT && request != null
}

/** Правило редактируемости из OpenAPI: активная, CREATED и не CANCEL. */
fun Request.isEditable(): Boolean =
    !archived && status == RequestStatus.CREATED && type != RequestType.CANCEL

/** Одноразовые события: снэкбар и навигация после успешной мутации. */
sealed interface RequestDetailEvent {
    data class ShowMessage(val message: String) : RequestDetailEvent

    /** Пользователь нажал «Изменить»: навигатор открывает форму. */
    data class EditRequest(val request: Request) : RequestDetailEvent

    /** Заявка удалена навсегда: навигатор возвращает к списку. */
    data class Deleted(val externalId: String) : RequestDetailEvent
}
