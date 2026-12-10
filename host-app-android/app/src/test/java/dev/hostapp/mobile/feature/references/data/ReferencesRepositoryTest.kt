package dev.hostapp.mobile.feature.references.data

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Контракт клиента `/api/references`: путь, параметр includeDisabled, маппинг и ошибки. */
class ReferencesRepositoryTest {
    private val server = MockWebServer()
    private var next: MockResponse = jsonResponse(200, "[]")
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
    private val api: ReferencesApi = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ReferencesApi::class.java)

    private val repo = ReferencesRepositoryImpl(api)

    @After fun tearDown() = server.close()

    @Test fun `list маппит ответ и по умолчанию не просит отключённые`() = runBlocking {
        next = jsonResponse(200, "[$REFERENCE]")

        val references = repo.list().getOrThrow()

        val request = seen.single()
        assertEquals("GET", request.method)
        assertEquals("/api/references", request.url.encodedPath)
        assertEquals("false", request.url.queryParameter("includeDisabled"))
        assertEquals(1, references.size)
        assertEquals(ID, references.single().id)
        assertEquals("DEBIAN", references.single().code)
        assertEquals("Debian", references.single().name)
        assertEquals(true, references.single().enabled)
    }

    @Test fun `includeDisabled true уходит в query`() = runBlocking {
        next = jsonResponse(200, "[]")

        repo.list(includeDisabled = true).getOrThrow()

        assertEquals("true", seen.single().url.queryParameter("includeDisabled"))
    }

    @Test fun `неизвестные поля ответа игнорируются`() = runBlocking {
        next = jsonResponse(200, """[{"id":"$ID","code":"DEBIAN","name":"Debian","enabled":true,"extra":"x"}]""")

        assertEquals("Debian", repo.list().getOrThrow().single().name)
    }

    @Test fun `403 отдаётся как Forbidden`() = runBlocking {
        next = jsonResponse(403, """{"status":403,"code":"ACCESS_DENIED","message":"Только администратор"}""")

        val error = (repo.list(includeDisabled = true).exceptionOrNull() as AppException).error

        assertTrue(error is AppError.Forbidden)
        assertEquals("Только администратор", error.message)
    }

    @Test fun `500 отдаётся как Server`() = runBlocking {
        next = jsonResponse(500, """{"status":500,"message":"boom"}""")

        val error = (repo.list().exceptionOrNull() as AppException).error as AppError.Server

        assertEquals(500, error.status)
        assertEquals("boom", error.message)
    }

    @Test fun `невалидный JSON отдаётся как Unknown`() = runBlocking {
        next = jsonResponse(200, "not-a-json")

        val error = (repo.list().exceptionOrNull() as AppException).error

        assertTrue(error is AppError.Unknown)
        assertEquals("Неожиданный ответ сервера", error.message)
    }

    private companion object {
        const val ID = "11111111-1111-1111-1111-111111111111"

        val REFERENCE = """
            {
              "id": "$ID",
              "code": "DEBIAN",
              "name": "Debian",
              "enabled": true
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
