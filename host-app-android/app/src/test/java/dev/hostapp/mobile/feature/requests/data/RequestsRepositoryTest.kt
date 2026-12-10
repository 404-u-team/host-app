package dev.hostapp.mobile.feature.requests.data

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestsQuery
import dev.hostapp.mobile.feature.requests.domain.SortDirection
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

/** Контракт клиента `/api/requests`: пути, query-параметры, тела запросов, разбор ответов и ошибок. */
class RequestsRepositoryTest {
    private val server = MockWebServer()
    private var next: MockResponse = jsonResponse(200, REQUEST_VIEW)
    private val queued = ArrayDeque<MockResponse>()
    private val seen = mutableListOf<RecordedRequest>()

    init {
        server.dispatcher = object : mockwebserver3.Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                seen += request
                return if (queued.isNotEmpty()) queued.removeFirst() else next
            }
        }
        server.start()
    }

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val api: RequestsApi = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(OkHttpClient.Builder().readTimeout(5, TimeUnit.SECONDS).build())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RequestsApi::class.java)

    private val repo = RequestsRepositoryImpl(api)

    @After fun tearDown() = server.close()

    @Test fun `list маппит query в wire-параметры и разбирает Spring Page`() = runBlocking {
        next = jsonResponse(200, PAGE)
        val page = repo.list(
            RequestsQuery(
                q = "debian",
                referenceId = REF,
                status = RequestStatus.APPROVED,
                urgent = true,
                priority = Priority.HIGH,
                tag = "coursework",
                archive = ArchiveFilter.ALL,
                cpu = 8,
                cpuOp = CpuOp.GTE,
                sort = RequestSort.EXTERNAL_ID,
                direction = SortDirection.ASC,
                page = 2,
                size = 10,
            ),
        ).getOrThrow()

        val request = seen.single()
        assertEquals("GET", request.method)
        assertEquals("/api/requests", request.url.encodedPath)
        val query = request.url
        assertEquals("debian", query.queryParameter("q"))
        assertEquals(REF, query.queryParameter("referenceId"))
        assertEquals("APPROVED", query.queryParameter("status"))
        assertEquals("true", query.queryParameter("urgent"))
        assertEquals("HIGH", query.queryParameter("priority"))
        assertEquals("coursework", query.queryParameter("tag"))
        assertEquals("ALL", query.queryParameter("archive"))
        assertEquals("8", query.queryParameter("cpu"))
        assertEquals("GTE", query.queryParameter("cpuOp"))
        assertEquals("externalId", query.queryParameter("sort"))
        assertEquals("asc", query.queryParameter("direction"))
        assertEquals("2", query.queryParameter("page"))
        assertEquals("10", query.queryParameter("size"))

        assertEquals(1, page.totalElements)
        assertEquals(1, page.totalPages)
        assertEquals(0, page.page)
        assertEquals(20, page.size)
        assertTrue(page.last)
        val item = page.items.single()
        assertEquals(ID, item.id)
        assertEquals("HOST-101", item.externalId)
        assertEquals("DEBIAN", item.referenceCode)
        assertEquals(RequestStatus.CREATED, item.status)
        assertEquals(Priority.STANDARD, item.priority)
        assertEquals(listOf("coursework"), item.tags)
        assertEquals(3L, item.version)
    }

    @Test fun `list опускает null-фильтры и шлёт дефолты archive sort direction`() = runBlocking {
        next = jsonResponse(200, PAGE)
        repo.list(RequestsQuery()).getOrThrow()
        val url = seen.single().url
        assertNull(url.queryParameter("q"))
        assertNull(url.queryParameter("status"))
        assertNull(url.queryParameter("urgent"))
        assertNull(url.queryParameter("cpu"))
        assertNull(url.queryParameter("cpuOp"))
        assertEquals("ACTIVE", url.queryParameter("archive"))
        assertEquals("createdAt", url.queryParameter("sort"))
        assertEquals("desc", url.queryParameter("direction"))
        assertEquals("0", url.queryParameter("page"))
        assertEquals("20", url.queryParameter("size"))
    }

    @Test fun `create шлёт RequestData без externalId когда он не задан`() = runBlocking {
        next = jsonResponse(201, REQUEST_VIEW)
        val created = repo.create(draft(externalId = null)).getOrThrow()
        val request = seen.single()
        assertEquals("POST", request.method)
        assertEquals("/api/requests", request.url.encodedPath)
        assertEquals(
            """{"title":"Новая ВМ","description":"нужен сервер","referenceId":"$REF","cpuCores":4,"ramGb":8,"diskGb":40,"urgent":false,"tags":["coursework"]}""",
            request.body?.utf8(),
        )
        assertEquals(ID, created.id)
    }

    @Test fun `create отправляет externalId когда он задан`() = runBlocking {
        next = jsonResponse(201, REQUEST_VIEW)
        repo.create(draft(externalId = "HOST-101")).getOrThrow()
        assertTrue(seen.single().body!!.utf8().contains("\"externalId\":\"HOST-101\""))
    }

    @Test fun `update шлёт data и version`() = runBlocking {
        next = jsonResponse(200, REQUEST_VIEW)
        repo.update(ID, draft(externalId = "HOST-101"), version = 3).getOrThrow()
        val request = seen.single()
        assertEquals("PUT", request.method)
        assertEquals("/api/requests/$ID", request.url.encodedPath)
        val body = request.body!!.utf8()
        assertTrue(body.contains("\"version\":3"))
        assertTrue(body.contains("\"data\":{"))
    }

    @Test fun `archive это DELETE с version в query`() = runBlocking {
        next = jsonResponse(200, REQUEST_VIEW)
        repo.archive(ID, version = 7).getOrThrow()
        val request = seen.single()
        assertEquals("DELETE", request.method)
        assertEquals("/api/requests/$ID", request.url.encodedPath)
        assertEquals("7", request.url.queryParameter("version"))
    }

    @Test fun `restore шлёт version в теле`() = runBlocking {
        next = jsonResponse(200, REQUEST_VIEW)
        repo.restore(ID, version = 7).getOrThrow()
        val request = seen.single()
        assertEquals("POST", request.method)
        assertEquals("/api/requests/$ID/restore", request.url.encodedPath)
        assertEquals("""{"version":7}""", request.body?.utf8())
    }

    @Test fun `setStatus шлёт bulk SET_STATUS и перечитывает заявку`() = runBlocking {
        queued += jsonResponse(200, """{"succeeded":["$ID"],"errors":[]}""")
        queued += jsonResponse(200, REQUEST_VIEW.replace("\"CREATED\"", "\"APPROVED\""))
        val updated = repo.setStatus(ID, RequestStatus.APPROVED).getOrThrow()

        assertEquals(2, seen.size)
        val bulk = seen[0]
        assertEquals("POST", bulk.method)
        assertEquals("/api/requests/bulk", bulk.url.encodedPath)
        assertEquals(
            """{"ids":["$ID"],"action":"SET_STATUS","status":"APPROVED"}""",
            bulk.body?.utf8(),
        )
        val reload = seen[1]
        assertEquals("GET", reload.method)
        assertEquals("/api/requests/$ID", reload.url.encodedPath)
        assertEquals(RequestStatus.APPROVED, updated.status)
    }

    @Test fun `setStatus возвращает ошибку из bulk по заявке, не перечитывая карточку`() = runBlocking {
        next = jsonResponse(
            200,
            """{"succeeded":[],"errors":[{"id":"$ID","message":"Заявка в архиве"}]}""",
        )
        val error = (repo.setStatus(ID, RequestStatus.COMPLETED).exceptionOrNull() as AppException).error
        assertTrue(error is AppError.Conflict)
        assertEquals("Заявка в архиве", error.message)
        assertEquals(1, seen.size)
    }

    @Test fun `setStatus без id в succeeded считается ошибкой`() = runBlocking {
        next = jsonResponse(
            200,
            """{"succeeded":["44444444-4444-4444-4444-444444444444"],"errors":[]}""",
        )
        val error = (repo.setStatus(ID, RequestStatus.REJECTED).exceptionOrNull() as AppException).error
        assertTrue(error is AppError.Conflict)
        assertEquals("Не удалось изменить статус заявки", error.message)
        assertEquals(1, seen.size)
    }

    @Test fun `403 на bulk отдаётся как Forbidden`() = runBlocking {
        next = jsonResponse(403, """{"status":403,"code":"FORBIDDEN","message":"Только администратор"}""")
        val error = (repo.setStatus(ID, RequestStatus.APPROVED).exceptionOrNull() as AppException).error
        assertTrue(error is AppError.Forbidden)
        assertEquals("Только администратор", error.message)
    }

    @Test fun `deletePermanently принимает 204 без тела`() = runBlocking {
        next = MockResponse.Builder().code(204).build()
        repo.deletePermanently(ID).getOrThrow()
        val request = seen.single()
        assertEquals("DELETE", request.method)
        assertEquals("/api/requests/$ID/permanent", request.url.encodedPath)
    }

    @Test fun `409 VERSION_CONFLICT отдаётся как Conflict с флагом versionConflict`() = runBlocking {
        next = jsonResponse(
            409,
            """{"timestamp":"2026-01-01T00:00:00Z","status":409,"code":"VERSION_CONFLICT","message":"Заявка уже изменена"}""",
        )
        val error = (repo.update(ID, draft(), version = 1).exceptionOrNull() as AppException).error
        assertTrue(error is AppError.Conflict)
        assertTrue((error as AppError.Conflict).versionConflict)
        assertEquals("Заявка уже изменена", error.message)
    }

    @Test fun `404 отдаётся как NotFound`() = runBlocking {
        next = jsonResponse(404, """{"status":404,"code":"NOT_FOUND","message":"Заявка не найдена"}""")
        val error = (repo.get(ID).exceptionOrNull() as AppException).error
        assertTrue(error is AppError.NotFound)
    }

    @Test fun `неизвестный enum не роняет маппинг`() {
        val dto = json.decodeFromString<dev.hostapp.mobile.feature.requests.data.dto.RequestViewDto>(
            REQUEST_VIEW.replace("CREATED", "ON_HOLD"),
        )
        assertEquals(RequestStatus.CREATED, dto.toDomain().status)
    }

    private fun draft(externalId: String? = "HOST-101") = RequestDraft(
        externalId = externalId,
        title = "Новая ВМ",
        description = "нужен сервер",
        referenceId = REF,
        cpuCores = 4,
        ramGb = 8,
        diskGb = 40,
        urgent = false,
        tags = listOf("coursework"),
    )

    private companion object {
        const val ID = "11111111-1111-1111-1111-111111111111"
        const val REF = "22222222-2222-2222-2222-222222222222"

        val REQUEST_VIEW = """
            {
              "id": "$ID",
              "externalId": "HOST-101",
              "title": "Новая ВМ",
              "description": "нужен сервер",
              "ownerId": "33333333-3333-3333-3333-333333333333",
              "referenceId": "$REF",
              "referenceCode": "DEBIAN",
              "os": "Debian",
              "serverId": null,
              "cpuCores": 4,
              "ramGb": 8,
              "diskGb": 40,
              "status": "CREATED",
              "type": "CREATE",
              "urgent": false,
              "priority": "STANDARD",
              "archived": false,
              "tags": ["coursework"],
              "createdAt": "2026-01-01T10:00:00Z",
              "updatedAt": "2026-01-01T10:00:00Z",
              "version": 3
            }
        """.trimIndent()

        val PAGE = """
            {
              "content": [$REQUEST_VIEW],
              "totalElements": 1,
              "totalPages": 1,
              "size": 20,
              "number": 0,
              "numberOfElements": 1,
              "first": true,
              "last": true,
              "empty": false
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
