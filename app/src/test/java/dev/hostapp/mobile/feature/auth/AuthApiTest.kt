package dev.hostapp.mobile.feature.auth

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.feature.auth.data.dto.ChangePasswordRequest
import dev.hostapp.mobile.feature.auth.data.dto.LoginRequest
import dev.hostapp.mobile.feature.auth.data.dto.RefreshRequest
import dev.hostapp.mobile.feature.auth.data.dto.RegisterRequest
import dev.hostapp.mobile.feature.auth.data.dto.ResendCodeRequest
import dev.hostapp.mobile.feature.auth.data.dto.VerifyEmailRequest
import dev.hostapp.mobile.feature.auth.data.toDomain
import dev.hostapp.mobile.testutil.AuthTestEnv
import dev.hostapp.mobile.testutil.Fixtures
import dev.hostapp.mobile.testutil.jsonResponse
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Контракт клиента с эндпоинтами: пути, тела запросов, разбор ответов и ошибок. */
class AuthApiTest {
    private var next: MockResponse = jsonResponse(200, "{}")
    private val seen = mutableListOf<RecordedRequest>()
    private val env = AuthTestEnv().start { seen += it; next }

    @After fun tearDown() = env.close()

    @Test fun `login шлёт login и password и разбирает TokenPair`() = runBlocking {
        next = jsonResponse(200, Fixtures.tokenPair("acc", "ref", mustChange = true, expiresIn = 900))
        val pair = env.authApi.login(LoginRequest("ivan", "secret-password-1")).toDomain()
        val request = seen.single()
        assertEquals("POST", request.method)
        assertEquals("/api/auth/login", request.url.encodedPath)
        assertEquals("""{"login":"ivan","password":"secret-password-1"}""", request.body?.utf8())
        assertEquals("acc", pair.accessToken)
        assertEquals("ref", pair.refreshToken)
        assertEquals(900, pair.expiresInSeconds)
        assertTrue(pair.mustChangePassword)
    }

    @Test fun `refresh и logout`() = runBlocking {
        next = jsonResponse(200, Fixtures.tokenPair("a2", "r2"))
        env.authApi.refresh(RefreshRequest("r1"))
        assertEquals("/api/auth/refresh", seen.last().url.encodedPath)
        assertEquals("""{"refreshToken":"r1"}""", seen.last().body?.utf8())
        next = MockResponse.Builder().code(204).build()
        env.authApi.logout(RefreshRequest("r2"))
        assertEquals("/api/auth/logout", seen.last().url.encodedPath)
    }

    @Test fun `me разбирает UserView с ролями и неизвестными полями`() = runBlocking {
        next = jsonResponse(200, Fixtures.userView(roles = """["EDITOR","VIEWER","SUPERUSER"]""").replace("{", "{\"extra\":1,"))
        val user = env.accountApi.me().toDomain()
        assertEquals("Иван Петров", user.fullName)
        assertEquals(setOf(dev.hostapp.mobile.core.auth.Role.EDITOR, dev.hostapp.mobile.core.auth.Role.VIEWER), user.roles)
        assertEquals(dev.hostapp.mobile.core.auth.Role.EDITOR, user.primaryRole)
        assertEquals("/api/auth/me", seen.single().url.encodedPath)
    }

    @Test fun `change-password отдаёт новую пару`() = runBlocking {
        next = jsonResponse(200, Fixtures.tokenPair("a3", "r3"))
        val pair = env.accountApi.changePassword(ChangePasswordRequest("old-password-1", "new-password-12")).toDomain()
        assertEquals("r3", pair.refreshToken)
        assertEquals(
            """{"currentPassword":"old-password-1","newPassword":"new-password-12"}""",
            seen.single().body?.utf8(),
        )
    }

    @Test fun `legacy register идёт без префикса api и без токенов в ответе`() = runBlocking {
        next = jsonResponse(201, Fixtures.registerResponse())
        val result = env.legacyApi.register(RegisterRequest("Иван", "Петров", "ivan@example.com", "long-password-1")).toDomain()
        assertEquals("/auth/register", seen.single().url.encodedPath)
        assertEquals(
            """{"name":"Иван","surname":"Петров","email":"ivan@example.com","password":"long-password-1"}""",
            seen.single().body?.utf8(),
        )
        assertEquals("ivan@example.com", result.email)
        assertTrue(result.verificationRequired)
        assertEquals(null, seen.single().headers["Authorization"])
    }

    @Test fun `verify-email и resend-email-code`() = runBlocking {
        next = jsonResponse(200, Fixtures.registerResponse(verificationRequired = false))
        val verified = env.legacyApi.verifyEmail(VerifyEmailRequest("ivan@example.com", "123456")).toDomain()
        assertEquals("/auth/verify-email", seen.last().url.encodedPath)
        assertEquals("""{"email":"ivan@example.com","code":"123456"}""", seen.last().body?.utf8())
        assertFalse(verified.verificationRequired)
        next = jsonResponse(200, Fixtures.registerResponse())
        env.legacyApi.resendCode(ResendCodeRequest("ivan@example.com", "long-password-1"))
        assertEquals("/auth/resend-email-code", seen.last().url.encodedPath)
    }

    @Test fun `ошибки приходят как AppError с correlation id`() = runBlocking {
        next = jsonResponse(409, Fixtures.apiError(409, "CONFLICT", "User already exists"), "X-Correlation-ID" to "c-77")
        val error = apiCall { env.legacyApi.register(RegisterRequest("a", "b", "c@d.ef", "pw")) }
            .exceptionOrNull()!!.asAppError()
        assertTrue(error is AppError.Conflict)
        assertEquals("User already exists", error.message)
        assertEquals("corr-1", error.correlationId)
    }

    @Test fun `429 при входе несёт Retry-After`() = runBlocking {
        next = jsonResponse(429, Fixtures.apiError(429, "TOO_MANY_ATTEMPTS", "Слишком много попыток"), "Retry-After" to "900")
        val error = apiCall { env.authApi.login(LoginRequest("ivan", "x")) }.exceptionOrNull()!!.asAppError()
        assertEquals(900, (error as AppError.RateLimited).retryAfterSeconds)
    }
}
