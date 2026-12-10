package dev.hostapp.mobile.core.network

import dev.hostapp.mobile.testutil.Fixtures
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class ErrorMapperTest {

    private fun http(code: Int, body: String, vararg headers: Pair<String, String>): HttpException {
        val raw = okhttp3.Response.Builder()
            .request(Request.Builder().url("http://localhost/").build())
            .protocol(Protocol.HTTP_1_1).code(code).message("x")
            .apply { headers.forEach { (k, v) -> header(k, v) } }
            .build()
        return HttpException(Response.error<Any>(body.toResponseBody("application/json".toMediaType()), raw))
    }

    @Test fun `400 с полями превращается в Validation`() {
        val e = http(400, Fixtures.apiError(400, "VALIDATION_ERROR", "Ошибка", """{"newPassword":"слишком короткий"}"""))
            .toAppError() as AppError.Validation
        assertEquals("слишком короткий", e.fields["newPassword"])
        assertEquals("corr-1", e.correlationId)
    }

    @Test fun `400 BAD_REQUEST без полей несёт сообщение сервера`() {
        val e = http(400, Fixtures.apiError(400, "BAD_REQUEST", "Неверный код подтверждения")).toAppError()
        assertEquals("Неверный код подтверждения", e.message)
        assertTrue(e is AppError.Validation)
    }

    @Test fun `401 это Unauthorized`() {
        val e = http(401, Fixtures.apiError(401, "UNAUTHORIZED", "Неверный логин или пароль")).toAppError()
        assertEquals(AppError.Unauthorized("Неверный логин или пароль", "corr-1"), e)
    }

    @Test fun `403 PASSWORD_CHANGE_REQUIRED отличается от обычного 403`() {
        val required = http(403, Fixtures.apiError(403, "PASSWORD_CHANGE_REQUIRED", "Смените пароль")).toAppError()
        val forbidden = http(403, Fixtures.apiError(403, "FORBIDDEN", "Нет прав")).toAppError()
        assertTrue(required is AppError.PasswordChangeRequired)
        assertTrue(forbidden is AppError.Forbidden)
    }

    @Test fun `404 и 409`() {
        assertTrue(http(404, Fixtures.apiError(404, "NOT_FOUND", "нет")).toAppError() is AppError.NotFound)
        val conflict = http(409, Fixtures.apiError(409, "VERSION_CONFLICT", "версия")).toAppError() as AppError.Conflict
        assertTrue(conflict.versionConflict)
        val exists = http(409, Fixtures.apiError(409, "CONFLICT", "User already exists")).toAppError() as AppError.Conflict
        assertEquals(false, exists.versionConflict)
    }

    @Test fun `429 читает Retry-After`() {
        val e = http(429, Fixtures.apiError(429, "TOO_MANY_ATTEMPTS", "Много попыток"), "Retry-After" to "120")
            .toAppError() as AppError.RateLimited
        assertEquals(120, e.retryAfterSeconds)
    }

    @Test fun `429 без заголовка берёт 900 секунд`() {
        val e = http(429, Fixtures.apiError(429, "TOO_MANY_ATTEMPTS", "Много попыток")).toAppError() as AppError.RateLimited
        assertEquals(DEFAULT_RETRY_AFTER_SECONDS, e.retryAfterSeconds)
    }

    @Test fun `503 EMAIL_DELIVERY_FAILED это Server с кодом`() {
        val e = http(503, Fixtures.apiError(503, "EMAIL_DELIVERY_FAILED", "Письмо не отправлено")).toAppError() as AppError.Server
        assertEquals(503, e.status)
        assertEquals("EMAIL_DELIVERY_FAILED", e.code)
    }

    @Test fun `тело не JSON и correlation id из заголовка`() {
        val e = http(500, "<html>boom</html>", "X-Correlation-ID" to "hdr-9").toAppError() as AppError.Server
        assertEquals("hdr-9", e.correlationId)
        assertEquals("Ошибка сервера (500)", e.message)
    }

    @Test fun `сетевые исключения`() {
        assertTrue(IOException("x").toAppError() is AppError.Network)
        assertTrue(SocketTimeoutException().toAppError() is AppError.Timeout)
        assertTrue(SerializationException("x").toAppError() is AppError.Unknown)
        assertTrue(IllegalStateException().toAppError() is AppError.Unknown)
    }

    @Test fun `apiCall оборачивает ошибку в AppException`() = runTest {
        val result = apiCall<Unit> { throw IOException() }
        assertTrue((result.exceptionOrNull() as AppException).error is AppError.Network)
    }
}
