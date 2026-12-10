package dev.hostapp.mobile.core.auth

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.testutil.FakeTokenStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenRefresherTest {
    private val session = SessionManager().also { it.beginSession("old-access") }
    private val store = FakeTokenStore("r1")
    private var calls = 0
    private var behaviour: suspend (String) -> Result<TokenPair> = { Result.success(pair("new-access", "r2")) }
    private val gateway = object : RefreshGateway {
        override suspend fun refresh(refreshToken: String): Result<TokenPair> {
            calls++
            return behaviour(refreshToken)
        }
    }
    private val refresher = TokenRefresher(session, store, gateway)

    private fun pair(a: String, r: String) = TokenPair(a, r, 900, false)
    private fun failure(e: AppError) = Result.failure<TokenPair>(AppException(e))

    @Test fun `успех сохраняет новый refresh и обновляет access`() = runTest {
        val outcome = refresher.restore()
        assertTrue(outcome is RefreshOutcome.Success)
        assertEquals("new-access", session.accessToken())
        assertEquals("r2", store.token)
    }

    @Test fun `в gateway уходит сохранённый refresh`() = runTest {
        var sent: String? = null
        behaviour = { sent = it; Result.success(pair("a", "r2")) }
        refresher.restore()
        assertEquals("r1", sent)
    }

    @Test fun `нет токена в хранилище`() = runTest {
        store.token = null
        assertEquals(RefreshOutcome.NoToken, refresher.restore())
        assertEquals(0, calls)
    }

    @Test fun `401 от refresh завершает сессию и чистит хранилище`() = runTest {
        behaviour = { failure(AppError.Unauthorized("x")) }
        assertEquals(RefreshOutcome.Rejected, refresher.restore())
        assertNull(store.token)
        assertEquals(SessionState.LoggedOut(expired = true), session.state.value)
        assertNull(session.accessToken())
    }

    @Test fun `400 от refresh тоже считается отказом`() = runTest {
        behaviour = { failure(AppError.Validation("x")) }
        assertEquals(RefreshOutcome.Rejected, refresher.restore())
    }

    @Test fun `сеть и 5xx и 429 не разлогинивают`() = runTest {
        for (error in listOf(AppError.Network(), AppError.Timeout(), AppError.Server(503, "x"), AppError.RateLimited("x", 10))) {
            behaviour = { failure(error) }
            val outcome = refresher.restore()
            assertEquals(RefreshOutcome.Unavailable(error), outcome)
            assertEquals("r1", store.token)
            assertEquals("old-access", session.accessToken())
        }
    }

    @Test fun `выход во время refresh отбрасывает результат`() = runTest {
        behaviour = {
            session.endSession(expired = false)
            Result.success(pair("late-access", "r-late"))
        }
        assertEquals(RefreshOutcome.Stale, refresher.restore())
        assertNull(session.accessToken())
        assertEquals("r1", store.token)
    }

    @Test fun `отказ после выхода не пишет expired`() = runTest {
        behaviour = {
            session.endSession(expired = false)
            failure(AppError.Unauthorized("x"))
        }
        assertEquals(RefreshOutcome.Stale, refresher.restore())
        assertEquals(SessionState.LoggedOut(expired = false), session.state.value)
    }

    @Test fun `если access уже обновлён другим запросом, refresh не вызывается`() = runTest {
        session.updateAccessToken("fresh")
        val token = refresher.refreshAfterUnauthorized("old-access")
        assertEquals("fresh", token)
        assertEquals(0, calls)
    }

    @Test fun `refreshAfterUnauthorized возвращает новый access`() = runTest {
        assertEquals("new-access", refresher.refreshAfterUnauthorized("old-access"))
        assertEquals(1, calls)
    }

    @Test fun `refreshAfterUnauthorized без успеха возвращает null`() = runTest {
        behaviour = { failure(AppError.Network()) }
        assertNull(refresher.refreshAfterUnauthorized("old-access"))
    }

    @Test fun `refresh сохраняется до обновления access`() = runTest {
        val order = mutableListOf<String>()
        val recording = object : dev.hostapp.mobile.core.auth.TokenStore {
            override suspend fun readRefreshToken() = "r1"
            override suspend fun saveRefreshToken(token: String) { order += "store:${session.accessToken()}" }
            override suspend fun clear() = Unit
        }
        TokenRefresher(session, recording, gateway).restore()
        assertEquals(listOf("store:old-access"), order)
        assertEquals("new-access", session.accessToken())
    }
}
