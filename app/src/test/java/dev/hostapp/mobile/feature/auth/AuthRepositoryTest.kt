package dev.hostapp.mobile.feature.auth

import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.testutil.AuthTestEnv
import dev.hostapp.mobile.testutil.Fixtures
import dev.hostapp.mobile.testutil.RotatingBackend
import dev.hostapp.mobile.testutil.jsonResponse
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Репозиторий поверх реального сетевого стека и MockWebServer. */
class AuthRepositoryTest {
    private val routes = mutableMapOf<String, (RecordedRequest) -> MockResponse>()
    private val log = java.util.Collections.synchronizedList(mutableListOf<String>())
    private var env = newEnv(null)

    private fun newEnv(refresh: String?) = AuthTestEnv(refresh).start(object : Dispatcher() {
        override fun dispatch(request: RecordedRequest): MockResponse {
            log += request.url.encodedPath
            return routes[request.url.encodedPath]?.invoke(request) ?: MockResponse.Builder().code(404).build()
        }
    })

    @After fun tearDown() = env.close()

    private val repo get() = env.repository

    @Test fun `вход сохраняет refresh, ставит access и активирует сессию`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(200, Fixtures.tokenPair("acc", "ref")) }
        routes["/api/auth/me"] = { req ->
            assertEquals("Bearer acc", req.headers["Authorization"])
            jsonResponse(200, Fixtures.userView())
        }
        val user = repo.login("ivan", "secret-password-1").getOrThrow()
        assertEquals("ivan", user.login)
        assertEquals("ref", env.store.token)
        assertEquals("acc", env.session.accessToken())
        assertEquals(SessionState.Active(user), env.session.state.value)
    }

    @Test fun `mustChangePassword из пары токенов попадает в профиль`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(200, Fixtures.tokenPair("acc", "ref", mustChange = true)) }
        routes["/api/auth/me"] = { jsonResponse(200, Fixtures.userView(mustChange = false)) }
        assertTrue(repo.login("ivan", "x").getOrThrow().mustChangePassword)
    }

    @Test fun `неверный пароль не трогает сессию`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(401, Fixtures.apiError(401, "UNAUTHORIZED", "Неверный логин или пароль")) }
        val error = (repo.login("ivan", "bad").exceptionOrNull() as AppException).error
        assertEquals("Неверный логин или пароль", error.message)
        assertNull(env.store.token)
        assertNull(env.session.accessToken())
    }

    @Test fun `429 при входе отдаётся наружу как RateLimited`() = runBlocking {
        routes["/api/auth/login"] = {
            jsonResponse(429, Fixtures.apiError(429, "TOO_MANY_ATTEMPTS", "Много попыток"), "Retry-After" to "900")
        }
        val error = (repo.login("ivan", "bad").exceptionOrNull() as AppException).error
        assertEquals(900, (error as AppError.RateLimited).retryAfterSeconds)
    }

    @Test fun `ошибка me после входа откатывает токены`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(200, Fixtures.tokenPair("acc", "ref")) }
        routes["/api/auth/me"] = { jsonResponse(500, Fixtures.apiError(500, "INTERNAL", "boom")) }
        assertTrue(repo.login("ivan", "x").isFailure)
        assertNull(env.store.token)
        assertNull(env.session.accessToken())
        assertEquals(SessionState.LoggedOut(false), env.session.state.value)
    }

    @Test fun `выход шлёт актуальный refresh на сервер и чистит всё`() = runBlocking {
        env.close()
        env = newEnv("saved-refresh")
        var body: String? = null
        routes["/api/auth/logout"] = { body = it.body?.utf8(); MockResponse.Builder().code(204).build() }
        env.session.beginSession("acc")
        repo.logout()
        assertEquals("""{"refreshToken":"saved-refresh"}""", body)
        assertNull(env.store.token)
        assertNull(env.session.accessToken())
        assertEquals(SessionState.LoggedOut(false), env.session.state.value)
    }

    @Test fun `выход без сети всё равно завершает сессию`() = runBlocking {
        env.close()
        env = newEnv("saved-refresh")
        routes["/api/auth/logout"] = { jsonResponse(500, "{}") }
        repo.logout()
        assertNull(env.store.token)
        assertEquals(SessionState.LoggedOut(false), env.session.state.value)
    }

    @Test fun `смена пароля сохраняет новую пару и снимает флаг`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(200, Fixtures.tokenPair("acc", "ref", mustChange = true)) }
        routes["/api/auth/me"] = { jsonResponse(200, Fixtures.userView(mustChange = true)) }
        routes["/api/auth/change-password"] = { jsonResponse(200, Fixtures.tokenPair("acc2", "ref2", mustChange = false)) }
        repo.login("ivan", "temp-password-1")
        val updated = repo.changePassword("temp-password-1", "brand-new-password-1").getOrThrow()
        assertEquals(false, updated.mustChangePassword)
        assertEquals("ref2", env.store.token)
        assertEquals("acc2", env.session.accessToken())
        assertEquals(SessionState.Active(updated), env.session.state.value)
    }

    @Test fun `ошибка смены пароля отдаёт поля`() = runBlocking {
        routes["/api/auth/login"] = { jsonResponse(200, Fixtures.tokenPair("acc", "ref")) }
        routes["/api/auth/me"] = { jsonResponse(200, Fixtures.userView()) }
        routes["/api/auth/change-password"] = {
            jsonResponse(400, Fixtures.apiError(400, "VALIDATION_ERROR", "Ошибка", """{"currentPassword":"Неверный пароль"}"""))
        }
        repo.login("ivan", "x")
        val error = (repo.changePassword("bad", "brand-new-password-1").exceptionOrNull() as AppException).error
        assertEquals("Неверный пароль", (error as AppError.Validation).fields["currentPassword"])
        assertEquals("ref", env.store.token)
    }

    @Test fun `восстановление без токена ведёт на вход`() = runBlocking {
        repo.restoreSession()
        assertEquals(SessionState.LoggedOut(false), env.session.state.value)
        assertTrue(log.isEmpty())
    }

    @Test fun `восстановление обновляет токены и грузит профиль`() = runBlocking {
        env.close()
        val backend = RotatingBackend(validAccess = "access-2", validRefresh = "r1", refreshDelayMs = 0)
        env = AuthTestEnv("r1").start(backend)
        repo.restoreSession()
        val state = env.session.state.value as SessionState.Active
        assertEquals("ivan", state.user.login)
        assertEquals("r2", env.store.token)
    }

    @Test fun `восстановление с отклонённым refresh показывает истёкшую сессию`() = runBlocking {
        env.close()
        env = AuthTestEnv("dead").start(RotatingBackend(refreshDelayMs = 0))
        repo.restoreSession()
        assertEquals(SessionState.LoggedOut(expired = true), env.session.state.value)
        assertNull(env.store.token)
    }

    @Test fun `восстановление без сети сохраняет токен и предлагает повтор`() = runBlocking {
        env.close()
        val backend = RotatingBackend(refreshDelayMs = 0).apply { refreshOverride = jsonResponse(503, "{}") }
        env = AuthTestEnv("r1").start(backend)
        repo.restoreSession()
        assertTrue(env.session.state.value is SessionState.RestoreFailed)
        assertEquals("r1", env.store.token)
    }

    @Test fun `register verify resend ходят в legacy-эндпоинты`() = runBlocking {
        routes["/auth/register"] = { jsonResponse(201, Fixtures.registerResponse()) }
        routes["/auth/verify-email"] = { jsonResponse(200, Fixtures.registerResponse(verificationRequired = false)) }
        routes["/auth/resend-email-code"] = { jsonResponse(200, Fixtures.registerResponse()) }
        assertTrue(repo.register("Иван", "Петров", "ivan@example.com", "long-password-1").getOrThrow().verificationRequired)
        assertEquals(false, repo.verifyEmail("ivan@example.com", "123456").getOrThrow().verificationRequired)
        assertTrue(repo.resendCode("ivan@example.com", "long-password-1").isSuccess)
        assertEquals(listOf("/auth/register", "/auth/verify-email", "/auth/resend-email-code"), log)
    }
}
