package dev.hostapp.mobile.core.ui.status

/**
 * Подписи статусов заявки.
 * Цвет для APPROVED берётся из токена statusInProgress, имя токена не меняем.
 */
object RequestStatusLabels {
    const val CREATED = "Новая"
    const val APPROVED = "Одобрена"
    const val COMPLETED = "Выполнена"
    const val REJECTED = "Отклонена"
    const val CANCELLED = "Отменена"

    fun of(status: String): String = when (status) {
        "CREATED" -> CREATED
        "APPROVED" -> APPROVED
        "COMPLETED" -> COMPLETED
        "REJECTED" -> REJECTED
        "CANCELLED" -> CANCELLED
        else -> status
    }
}
