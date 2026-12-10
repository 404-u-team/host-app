package dev.hostapp.mobile.core.network

import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.testutil.AuthTestEnv
import dev.hostapp.mobile.testutil.RotatingBackend
import dev.hostapp.mobile.testutil.jsonResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

class TokenAuthenticatorTest {
    private val backend = RotatingBackend()
    private val env = AuthTestEnv(refreshToken = "r1").start(backend).also {
        it.session.beginSession("access-1")
    }

    @After fun tearDown() = env.close()

    @Test fun `один 401 запускает один refresh и повторяет запрос с новым токеном`() = runBlocking {
        val user = env.accountApi.me()
        assertEquals("ivan", user.login)
        assertEquals(1, backend.refreshCalls.get())
        assertEquals(2, backend.meCalls.get())
        assertEquals("access-2", env.session.accessToken())
        assertEquals("r2", env.store.token)
    }

    @Test fun `восемь параллельных 401 дают ровно один refresh`() = runBlocking {
        val results = (1..8).map { async(Dispatchers.IO) { env.accountApi.me().login } }.awaitAll()
        assertEquals(List(8) { "ivan" }, results)
        assertEquals(1, backend.refreshCalls.get())
        assertEquals("r2", env.store.token)
        // каждый запрос ушёл максимум дважды: один раз со старым токеном и один раз с новым
        assertTrue(backend.meCalls.get() <= 16)
    }

    @Test fun `ротация сохраняется в хранилище до повторного запроса`() = runBlocking {
        env.accountApi.me()
        assertEquals(listOf("save:r2"), env.store.events)
    }

    @Test fun `refresh отклонён - сессия закрыта, хранилище очищено, запрос падает с 401`() = runBlocking {
        backend.validRefresh = "other"
        val error = runCatching { env.accountApi.me() }.exceptionOrNull()
        assertEquals(401, (error as HttpException).code())
        assertNull(env.store.token)
        assertEquals(SessionState.LoggedOut(expired = true), env.session.state.value)
        assertNull(env.session.accessToken())
    }

    @Test fun `сетевая ошибка refresh не разлогинивает`() = runBlocking {
        backend.refreshOverride = jsonResponse(503, Fixtures503)
        val error = runCatching { env.accountApi.me() }.exceptionOrNull()
        assertEquals(401, (error as HttpException).code())
        assertEquals("r1", env.store.token)
        assertEquals("access-1", env.session.accessToken())
        assertTrue(env.session.state.value !is SessionState.LoggedOut)
    }

    @Test fun `после успешного refresh повторный 401 не зацикливается`() = runBlocking {
        backend.meAlwaysUnauthorized = true
        val error = runCatching { env.accountApi.me() }.exceptionOrNull()
        assertEquals(401, (error as HttpException).code())
        assertEquals(1, backend.refreshCalls.get())
        assertEquals(2, backend.meCalls.get())
    }

    @Test fun `в refresh уходит сохранённый токен`() = runBlocking {
        env.accountApi.me()
        assertTrue(backend.refreshBodies.single().contains("\"r1\""))
    }

    @Test fun `выход во время refresh не воскрешает сессию`() = runBlocking {
        val pending = async(Dispatchers.IO) { runCatching { env.accountApi.me() } }
        while (backend.refreshCalls.get() == 0) Thread.sleep(10)
        env.session.endSession(expired = false)
        pending.await()
        assertNull(env.session.accessToken())
        assertEquals(SessionState.LoggedOut(expired = false), env.session.state.value)
        assertEquals("r1", env.store.token)
    }

    private companion object {
        const val Fixtures503 = """{"status":503,"code":"SERVICE_UNAVAILABLE","message":"down"}"""
    }
}
