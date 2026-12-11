package dev.hostapp.mobile.feature.analytics.data

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsBucket
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Контракт клиента `/api/analytics/summary`: путь, маппинг полей и ошибки. */
class AnalyticsRepositoryTest {
    private val server = MockWebServer()
    private var next: MockResponse = jsonResponse(200, "{}")
    private val seen = mutableListOf<RecordedRequest>()

    init {
        server.dispatcher = object : mockwebserver3.Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                seen += request
                return next
            }
        }
        server.start()
    }

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val api: AnalyticsApi = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(AnalyticsApi::class.java)

    private val repo = AnalyticsRepositoryImpl(api)

    @After fun tearDown() = server.close()

    @Test fun `summary делает GET и маппит все поля`() = runBlocking {
        next = jsonResponse(200, SUMMARY)

        val summary = repo.summary().getOrThrow()

        val request = seen.single()
        assertEquals("GET", request.method)
        assertEquals("/api/analytics/summary", request.url.encodedPath)
        assertEquals(68L, summary.total)
        assertEquals(14L, summary.active)
        assertEquals(54L, summary.archived)
        assertEquals(7L, summary.urgent)
        assertEquals(6.4, summary.averageCpu!!, 0.0001)
        assertEquals(
            listOf(AnalyticsBucket("DEBIAN12", 18), AnalyticsBucket(null, 6)),
            summary.byReference,
        )
        assertEquals(listOf(AnalyticsBucket("CREATED", 5)), summary.byStatus)
        assertEquals(listOf(AnalyticsBucket("STANDARD", 59)), summary.byPriority)
    }

    @Test fun `averageCpu null сохраняется`() = runBlocking {
        next = jsonResponse(200, SUMMARY.replace("\"averageCpu\": 6.4", "\"averageCpu\": null"))

        val summary = repo.summary().getOrThrow()

        assertNull(summary.averageCpu)
    }

    @Test fun `неизвестные поля ответа игнорируются`() = runBlocking {
        next = jsonResponse(200, SUMMARY.replace("\"total\": 68", "\"total\": 68, \"extra\": \"x\""))

        assertEquals(68L, repo.summary().getOrThrow().total)
    }

    @Test fun `403 отдаётся как Forbidden`() = runBlocking {
        next = jsonResponse(403, """{"status":403,"code":"ACCESS_DENIED","message":"Только администратор"}""")

        val error = (repo.summary().exceptionOrNull() as AppException).error

        assertTrue(error is AppError.Forbidden)
        assertEquals("Только администратор", error.message)
    }

    @Test fun `500 отдаётся как Server`() = runBlocking {
        next = jsonResponse(500, """{"status":500,"message":"boom"}""")

        val error = (repo.summary().exceptionOrNull() as AppException).error as AppError.Server

        assertEquals(500, error.status)
        assertEquals("boom", error.message)
    }

    @Test fun `невалидный JSON отдаётся как Unknown`() = runBlocking {
        next = jsonResponse(200, "not-a-json")

        val error = (repo.summary().exceptionOrNull() as AppException).error

        assertTrue(error is AppError.Unknown)
        assertEquals("Неожиданный ответ сервера", error.message)
    }

    private companion object {
        val SUMMARY = """
            {
              "total": 68,
              "active": 14,
              "archived": 54,
              "urgent": 7,
              "averageCpu": 6.4,
              "byReference": [
                {"key": "DEBIAN12", "count": 18},
                {"key": null, "count": 6}
              ],
              "byStatus": [{"key": "CREATED", "count": 5}],
              "byPriority": [{"key": "STANDARD", "count": 59}]
            }
        """.trimIndent()
    }
}

private fun jsonResponse(code: Int, body: String): MockResponse =
    MockResponse.Builder()
        .code(code)
        .addHeader("Content-Type", "application/json")
        .body(body)
        .build()
