package dev.hostapp.mobile.testutil

import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.RecordedRequest
import java.util.concurrent.atomic.AtomicInteger

/**
 * Имитация бэкенда: access живёт до ротации, refresh одноразовый (старый сразу умирает).
 * `/api/auth/me` отвечает 200 только на актуальный access.
 */
class RotatingBackend(
    @Volatile var validAccess: String = "access-2",
    @Volatile var validRefresh: String = "r1",
    private val nextAccess: String = "access-2",
    private val nextRefresh: String = "r2",
    private val refreshDelayMs: Long = 200,
) : Dispatcher() {
    val refreshCalls = AtomicInteger(0)
    val meCalls = AtomicInteger(0)

    /** Подмена ответа refresh (отказ, 500 и т.п.); `null` = обычная ротация. */
    @Volatile var refreshOverride: MockResponse? = null
    @Volatile var meAlwaysUnauthorized = false
    val refreshBodies = java.util.Collections.synchronizedList(mutableListOf<String>())

    override fun dispatch(request: RecordedRequest): MockResponse = when (request.url.encodedPath) {
        "/api/auth/refresh" -> refresh(request)
        "/api/auth/me" -> me(request)
        "/api/auth/logout" -> MockResponse.Builder().code(204).build()
        else -> MockResponse.Builder().code(404).build()
    }

    private fun refresh(request: RecordedRequest): MockResponse {
        refreshCalls.incrementAndGet()
        val body = request.body?.utf8().orEmpty()
        refreshBodies += body
        refreshOverride?.let { return it }
        Thread.sleep(refreshDelayMs)
        if (!body.contains("\"$validRefresh\"")) {
            return jsonResponse(401, Fixtures.apiError(401, "UNAUTHORIZED", "Refresh token недействителен"))
        }
        validRefresh = nextRefresh
        validAccess = nextAccess
        return jsonResponse(200, Fixtures.tokenPair(nextAccess, nextRefresh))
    }

    private fun me(request: RecordedRequest): MockResponse {
        meCalls.incrementAndGet()
        val ok = !meAlwaysUnauthorized && request.headers["Authorization"] == "Bearer $validAccess"
        return if (ok) jsonResponse(200, Fixtures.userView())
        else jsonResponse(401, Fixtures.apiError(401, "UNAUTHORIZED", "Требуется вход"))
    }
}
