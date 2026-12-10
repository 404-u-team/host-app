package dev.hostapp.mobile.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

private val errorJson = Json { ignoreUnknownKeys = true; isLenient = true }

const val DEFAULT_RETRY_AFTER_SECONDS = 900
private const val CORRELATION_HEADER = "X-Correlation-ID"

/** Превращает любое исключение сетевого слоя в [AppError]. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is HttpException -> httpError()
    is SocketTimeoutException -> AppError.Timeout()
    is IOException -> AppError.Network()
    is SerializationException -> AppError.Unknown("Неожиданный ответ сервера")
    else -> AppError.Unknown()
}

/** Оборачивает вызов API в [Result], отдавая наружу только [AppException]. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(AppException(e.toAppError()))
}

fun Throwable.asAppError(): AppError = toAppError()

private fun HttpException.httpError(): AppError {
    val body = readBody()
    val correlation = body?.correlationId ?: response()?.headers()?.get(CORRELATION_HEADER)
    val text = body?.message?.takeIf { it.isNotBlank() }
    return when (val status = code()) {
        401 -> AppError.Unauthorized(text ?: "Войдите снова", correlation)
        403 -> if (body?.code == "PASSWORD_CHANGE_REQUIRED") {
            AppError.PasswordChangeRequired(text ?: "Сначала смените временный пароль", correlation)
        } else {
            AppError.Forbidden(text ?: "Недостаточно прав", body?.code, correlation)
        }
        404 -> AppError.NotFound(text ?: "Не найдено", correlation)
        409 -> AppError.Conflict(text ?: "Конфликт данных", body?.code == "VERSION_CONFLICT", correlation)
        400 -> AppError.Validation(text ?: "Проверьте введённые данные", body?.fields.orEmpty(), correlation)
        429 -> AppError.RateLimited(
            message = text ?: "Слишком много попыток",
            retryAfterSeconds = response()?.headers()?.get("Retry-After")?.toIntOrNull()
                ?: DEFAULT_RETRY_AFTER_SECONDS,
            correlationId = correlation,
        )
        else -> AppError.Server(status, text ?: "Ошибка сервера ($status)", body?.code, correlation)
    }
}

private fun HttpException.readBody(): ApiErrorBody? {
    val raw = runCatching { response()?.errorBody()?.string() }.getOrNull()
    if (raw.isNullOrBlank()) return null
    return runCatching { errorJson.decodeFromString<ApiErrorBody>(raw) }.getOrNull()
}
