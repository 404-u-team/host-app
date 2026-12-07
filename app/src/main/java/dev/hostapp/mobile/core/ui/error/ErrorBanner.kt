package dev.hostapp.mobile.core.ui.error

import dev.hostapp.mobile.core.network.AppError

/** Готовый к показу текст ошибки. Тексты по STYLEGUIDE §7. */
data class ErrorBanner(
    val text: String,
    val title: String? = null,
    val correlationId: String? = null,
)

fun AppError.toBanner(): ErrorBanner = when (this) {
    is AppError.Network -> ErrorBanner(
        title = "Нет связи с сервером",
        text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
    )
    is AppError.Timeout -> ErrorBanner(
        title = "Сервер не отвечает",
        text = "Проверьте интернет или VPN и повторите попытку.",
    )
    is AppError.Server -> ErrorBanner(
        title = "Что-то пошло не так",
        text = if (code == EMAIL_DELIVERY_FAILED) message else "Мы уже знаем об ошибке.",
        correlationId = correlationId,
    )
    is AppError.Forbidden -> ErrorBanner(
        title = "Недостаточно прав",
        text = "У вашей роли нет доступа к этому действию.",
        correlationId = correlationId,
    )
    else -> ErrorBanner(text = message, correlationId = correlationId)
}

private const val EMAIL_DELIVERY_FAILED = "EMAIL_DELIVERY_FAILED"
