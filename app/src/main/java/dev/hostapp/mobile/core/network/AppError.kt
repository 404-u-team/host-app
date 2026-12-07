package dev.hostapp.mobile.core.network

/** Единая модель ошибки для UI и репозиториев. */
sealed class AppError {
    abstract val message: String
    open val correlationId: String? get() = null

    /** Нет связи, обрыв, неизвестный хост. */
    data class Network(override val message: String = "Нет связи с сервером") : AppError()

    data class Timeout(override val message: String = "Сервер не ответил вовремя") : AppError()

    data class Unauthorized(
        override val message: String,
        override val correlationId: String? = null,
    ) : AppError()

    data class Forbidden(
        override val message: String,
        val code: String? = null,
        override val correlationId: String? = null,
    ) : AppError()

    /** 403 PASSWORD_CHANGE_REQUIRED: нужно сменить временный пароль. */
    data class PasswordChangeRequired(
        override val message: String,
        override val correlationId: String? = null,
    ) : AppError()

    data class NotFound(
        override val message: String,
        override val correlationId: String? = null,
    ) : AppError()

    data class Conflict(
        override val message: String,
        val versionConflict: Boolean = false,
        override val correlationId: String? = null,
    ) : AppError()

    /** 400: ошибки полей (`fields`) и/или общее сообщение. */
    data class Validation(
        override val message: String,
        val fields: Map<String, String> = emptyMap(),
        override val correlationId: String? = null,
    ) : AppError()

    /** 429 TOO_MANY_ATTEMPTS. */
    data class RateLimited(
        override val message: String,
        val retryAfterSeconds: Int,
        override val correlationId: String? = null,
    ) : AppError()

    /** 5xx и прочие неожиданные статусы. */
    data class Server(
        val status: Int,
        override val message: String,
        val code: String? = null,
        override val correlationId: String? = null,
    ) : AppError()

    data class Unknown(override val message: String = "Что-то пошло не так") : AppError()
}

/** Исключение-обёртка, чтобы нести [AppError] через `Result.failure`. */
class AppException(val error: AppError) : RuntimeException(error.message)
