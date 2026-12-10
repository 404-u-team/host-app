package dev.hostapp.mobile.feature.servers.data

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.feature.servers.domain.ServerDraft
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

/** Контракт клиента legacy `/servers`: пути, тела, порядок списка, разбор ответов и ошибок. */
class ServersRepositoryTest {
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
    private val api: ServersApi = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ServersApi::class.java)

    private val repo = ServersRepositoryImpl(api)

    @After fun tearDown() = server.close()

    @Test fun `list читает массив и сортирует по hostname без учёта регистра`() = runBlocking {
        next = jsonResponse(200, "[${VIEW_1.replace(ID, ID_1).replace(HOST, "Web-01")},${VIEW_2},${VIEW_3}]")

        val servers = repo.list().getOrThrow()

        val request = seen.single()
        assertEquals("GET", request.method)
        assertEquals("/servers", request.url.encodedPath)
        assertNull(request.url.query)
        assertEquals(listOf("cache-01", "db-01", "Web-01"), servers.map { it.hostname })
        assertEquals(listOf(ID_3, ID_2, ID_1), servers.map { it.id })
    }

    @Test fun `list маппит snake_case поля в домен`() = runBlocking {
        next = jsonResponse(200, "[$VIEW_2]")

        val item = repo.list().getOrThrow().single()

        assertEquals(ID_2, item.id)
        assertEquals("db-01", item.hostname)
        assertEquals("Debian 12", item.os)
        assertEquals(listOf("10.0.0.2"), item.ipv4Addresses)
        assertEquals(listOf("2001:db8::2"), item.ipv6Addresses)
        assertEquals(4, item.cpuCores)
        assertEquals(8, item.ramGb)
        assertEquals(100, item.diskGb)
        assertEquals("2026-01-01T00:00:00Z", item.createdAt)
        assertEquals("2026-01-02T00:00:00Z", item.updatedAt)
    }

    @Test fun `пустой ответ даёт пустой список`() = runBlocking {
        next = jsonResponse(200, "[]")

        assertTrue(repo.list().getOrThrow().isEmpty())
    }

    @Test fun `get ходит по uuid`() = runBlocking {
        next = jsonResponse(200, VIEW_2)

        val item = repo.get(ID_2).getOrThrow()

        assertEquals("GET", seen.single().method)
        assertEquals("/servers/$ID_2", seen.single().url.encodedPath)
        assertEquals("db-01", item.hostname)
    }

    @Test fun `update шлёт LegacyUpdateServerInput в snake_case`() = runBlocking {
        next = jsonResponse(200, VIEW_1.replace(ID, ID_1).replace(HOST, "web-01"))

        val updated = repo.update(ID_1, draft()).getOrThrow()

        val request = seen.single()
        assertEquals("PUT", request.method)
        assertEquals("/servers/$ID_1", request.url.encodedPath)
        assertEquals(
            """{"hostname":"web-01","ipv4_addresses":["10.0.0.1"],"ipv6_addresses":[],"cpu_cores":8,"ram_gb":16,"disk_gb":200}""",
            request.body?.utf8(),
        )
        assertEquals("web-01", updated.hostname)
    }

    @Test fun `delete принимает 204 без тела`() = runBlocking {
        next = MockResponse.Builder().code(204).build()

        repo.delete(ID_2).getOrThrow()

        val request = seen.single()
        assertEquals("DELETE", request.method)
        assertEquals("/servers/$ID_2", request.url.encodedPath)
    }

    @Test fun `409 отдаётся как Conflict без флага versionConflict`() = runBlocking {
        next = jsonResponse(
            409,
            """{"status":409,"code":"DATA_CONFLICT","message":"Сервер уже изменён"}""",
        )

        val error = repo.update(ID_2, draft()).exceptionOrNull() as AppException
        val conflict = error.error as AppError.Conflict

        assertEquals("Сервер уже изменён", conflict.message)
        assertEquals(false, conflict.versionConflict)
    }

    @Test fun `403 отдаётся как Forbidden с кодом`() = runBlocking {
        next = jsonResponse(
            403,
            """{"status":403,"code":"ACCESS_DENIED","message":"Только администратор"}""",
        )

        val error = (repo.delete(ID_2).exceptionOrNull() as AppException).error as AppError.Forbidden

        assertEquals("Только администратор", error.message)
        assertEquals("ACCESS_DENIED", error.code)
    }

    @Test fun `404 отдаётся как NotFound`() = runBlocking {
        next = jsonResponse(404, """{"status":404,"code":"NOT_FOUND","message":"Сервер не найден"}""")

        val error = (repo.get(ID_2).exceptionOrNull() as AppException).error

        assertTrue(error is AppError.NotFound)
        assertEquals("Сервер не найден", error.message)
    }

    @Test fun `5xx отдаётся как Server с correlationId из заголовка`() = runBlocking {
        next = MockResponse.Builder()
            .code(500)
            .addHeader("Content-Type", "application/json")
            .addHeader("X-Correlation-ID", "corr-42")
            .body("""{"status":500,"message":"boom"}""")
            .build()

        val error = (repo.list().exceptionOrNull() as AppException).error as AppError.Server

        assertEquals(500, error.status)
        assertEquals("boom", error.message)
        assertEquals("corr-42", error.correlationId)
    }

    @Test fun `невалидный JSON отдаётся как Unknown`() = runBlocking {
        next = jsonResponse(200, "not-a-json")

        val error = (repo.list().exceptionOrNull() as AppException).error

        assertTrue(error is AppError.Unknown)
        assertEquals("Неожиданный ответ сервера", error.message)
    }

    private fun draft() = ServerDraft(
        hostname = "web-01",
        ipv4Addresses = listOf("10.0.0.1"),
        ipv6Addresses = emptyList(),
        cpuCores = 8,
        ramGb = 16,
        diskGb = 200,
    )

    private companion object {
        const val ID_1 = "11111111-1111-1111-1111-111111111111"
        const val ID_2 = "22222222-2222-2222-2222-222222222222"
        const val ID_3 = "33333333-3333-3333-3333-333333333333"
        const val ID = "IDPLACEHOLDER"
        const val HOST = "HOSTPLACEHOLDER"

        val VIEW_1 = """
            {
              "id": "$ID",
              "hostname": "$HOST",
              "os": "Ubuntu 22.04",
              "ipv4_addresses": ["10.0.0.1"],
              "ipv6_addresses": [],
              "cpu_cores": 8,
              "ram_gb": 16,
              "disk_gb": 200,
              "created_at": "2026-01-01T00:00:00Z",
              "updated_at": "2026-01-02T00:00:00Z"
            }
        """.trimIndent()

        val VIEW_2 = """
            {
              "id": "$ID_2",
              "hostname": "db-01",
              "os": "Debian 12",
              "ipv4_addresses": ["10.0.0.2"],
              "ipv6_addresses": ["2001:db8::2"],
              "cpu_cores": 4,
              "ram_gb": 8,
              "disk_gb": 100,
              "created_at": "2026-01-01T00:00:00Z",
              "updated_at": "2026-01-02T00:00:00Z"
            }
        """.trimIndent()

        val VIEW_3 = """
            {
              "id": "$ID_3",
              "hostname": "cache-01",
              "os": null,
              "cpu_cores": 2,
              "ram_gb": 4,
              "disk_gb": 50,
              "created_at": "2026-01-01T00:00:00Z",
              "updated_at": "2026-01-02T00:00:00Z"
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
