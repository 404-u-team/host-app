package dev.hostapp.mobile.feature.requests.data

import dev.hostapp.mobile.feature.requests.data.dto.BulkInputDto
import dev.hostapp.mobile.feature.requests.data.dto.PageRequestDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestDataDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestUpdateInputDto
import dev.hostapp.mobile.feature.requests.data.dto.RequestViewDto
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.SortDirection
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Чистые маппинги слоя данных заявок: поля DTO -> домен, fallback неизвестных enum'ов,
 * wire-имена query-параметров и форма тела запроса.
 */
class RequestMappersTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Test fun `RequestView маппится в домен без потери полей`() {
        val request = view().toDomain()

        assertEquals(ID, request.id)
        assertEquals("HOST-101", request.externalId)
        assertEquals("Новая ВМ", request.title)
        assertEquals("нужен сервер", request.description)
        assertEquals(OWNER, request.ownerId)
        assertEquals(REF, request.referenceId)
        assertEquals("DEBIAN", request.referenceCode)
        assertEquals("Debian 12", request.os)
        assertEquals(SERVER, request.serverId)
        assertEquals(8, request.cpuCores)
        assertEquals(16, request.ramGb)
        assertEquals(120, request.diskGb)
        assertEquals(RequestStatus.APPROVED, request.status)
        assertEquals(RequestType.CHANGE, request.type)
        assertEquals(true, request.urgent)
        assertEquals(Priority.HIGH, request.priority)
        assertEquals(true, request.archived)
        assertEquals(listOf("coursework", "urgent"), request.tags)
        assertEquals("2026-02-01T10:00:00Z", request.createdAt)
        assertEquals("2026-02-02T11:30:00Z", request.updatedAt)
        assertEquals(7L, request.version)
    }

    @Test fun `nullable referenceId referenceCode serverId сохраняются как null`() {
        val request = view(referenceId = null, referenceCode = null, serverId = null).toDomain()

        assertNull(request.referenceId)
        assertNull(request.referenceCode)
        assertNull(request.serverId)
    }

    @Test fun `значения enum разбираются без учёта регистра и с пробелами`() {
        val request = view(status = " approved ", type = "Change", priority = " high ").toDomain()

        assertEquals(RequestStatus.APPROVED, request.status)
        assertEquals(RequestType.CHANGE, request.type)
        assertEquals(Priority.HIGH, request.priority)
    }

    @Test fun `неизвестные enum не роняют страницу и дают безопасные дефолты`() {
        val request = view(status = "ON_HOLD", type = "MIGRATE", priority = "URGENT").toDomain()

        assertEquals(RequestStatus.CREATED, request.status)
        assertEquals(RequestType.CREATE, request.type)
        assertEquals(Priority.STANDARD, request.priority)
    }

    @Test fun `JSON без необязательных полей заполняет дефолты DTO`() {
        val request = json.decodeFromString<RequestViewDto>(MINIMAL_VIEW).toDomain()

        assertNull(request.referenceId)
        assertNull(request.referenceCode)
        assertNull(request.serverId)
        assertEquals(false, request.urgent)
        assertEquals(false, request.archived)
        assertEquals(Priority.STANDARD, request.priority)
        assertEquals(emptyList<String>(), request.tags)
    }

    @Test fun `PageRequest маппится в Paged и сохраняет индекс страницы`() {
        val page = PageRequestDto(
            content = listOf(view(id = ID), view(id = SECOND_ID)),
            totalElements = 42,
            totalPages = 3,
            number = 2,
            size = 20,
            last = false,
        ).toDomain()

        assertEquals(listOf(ID, SECOND_ID), page.items.map { it.id })
        assertEquals(2, page.page)
        assertEquals(20, page.size)
        assertEquals(42L, page.totalElements)
        assertEquals(3, page.totalPages)
        assertEquals(false, page.last)
    }

    @Test fun `пустая страница даёт корректные дефолты Spring Page`() {
        val page = PageRequestDto().toDomain()

        assertEquals(emptyList<Any>(), page.items)
        assertEquals(0, page.page)
        assertEquals(0, page.size)
        assertEquals(0L, page.totalElements)
        assertEquals(0, page.totalPages)
        assertEquals(true, page.last)
    }

    @Test fun `RequestDraft маппится в RequestData ровно по полям бэкенда`() {
        val dto = draft(externalId = "HOST-101").toDto()

        assertEquals(
            RequestDataDto(
                externalId = "HOST-101",
                title = "Новая ВМ",
                description = "нужен сервер",
                referenceId = REF,
                cpuCores = 4,
                ramGb = 8,
                diskGb = 40,
                urgent = true,
                tags = listOf("coursework"),
            ),
            dto,
        )
    }

    @Test fun `RequestData не содержит externalId когда он не задан`() {
        val encoded = json.encodeToString(draft(externalId = null).toDto())

        assertEquals(
            """{"title":"Новая ВМ","description":"нужен сервер","referenceId":"$REF","cpuCores":4,"ramGb":8,"diskGb":40,"urgent":true,"tags":["coursework"]}""",
            encoded,
        )
    }

    @Test fun `RequestUpdateInput кодирует data и version`() {
        val encoded = json.encodeToString(
            RequestUpdateInputDto(data = draft().toDto(), version = 5),
        )

        assertEquals(
            """{"data":{"externalId":"HOST-101","title":"Новая ВМ","description":"нужен сервер","referenceId":"$REF","cpuCores":4,"ramGb":8,"diskGb":40,"urgent":true,"tags":["coursework"]},"version":5}""",
            encoded,
        )
    }

    @Test fun `BulkInput для SET_STATUS кодирует ids action и status`() {
        val encoded = json.encodeToString(
            BulkInputDto(ids = listOf(ID), action = "SET_STATUS", status = "APPROVED"),
        )

        assertEquals("""{"ids":["$ID"],"action":"SET_STATUS","status":"APPROVED"}""", encoded)
    }

    @Test fun `BulkInput без дополнительных параметров не шлёт null`() {
        val encoded = json.encodeToString(BulkInputDto(ids = listOf(ID), action = "ARCHIVE"))

        assertEquals("""{"ids":["$ID"],"action":"ARCHIVE"}""", encoded)
    }

    @Test fun `RequestSort переводится в wire-имена полей`() {
        assertEquals("createdAt", RequestSort.CREATED_AT.wire())
        assertEquals("updatedAt", RequestSort.UPDATED_AT.wire())
        assertEquals("cpu", RequestSort.CPU.wire())
        assertEquals("ram", RequestSort.RAM.wire())
        assertEquals("title", RequestSort.TITLE.wire())
        assertEquals("externalId", RequestSort.EXTERNAL_ID.wire())
        assertEquals("priority", RequestSort.PRIORITY.wire())
    }

    @Test fun `направление фильтры и операторы уходят строчными или именами констант`() {
        assertEquals("asc", SortDirection.ASC.wire())
        assertEquals("desc", SortDirection.DESC.wire())
        assertEquals("ACTIVE", ArchiveFilter.ACTIVE.wire())
        assertEquals("ARCHIVED", ArchiveFilter.ARCHIVED.wire())
        assertEquals("ALL", ArchiveFilter.ALL.wire())
        assertEquals("EQ", CpuOp.EQ.wire())
        assertEquals("GT", CpuOp.GT.wire())
        assertEquals("GTE", CpuOp.GTE.wire())
        assertEquals("LT", CpuOp.LT.wire())
        assertEquals("LTE", CpuOp.LTE.wire())
        assertEquals("HIGH", Priority.HIGH.wire())
        assertEquals("APPROVED", RequestStatus.APPROVED.wire())
    }

    private fun view(
        id: String = ID,
        status: String = "APPROVED",
        type: String = "CHANGE",
        priority: String = "HIGH",
        referenceId: String? = REF,
        referenceCode: String? = "DEBIAN",
        serverId: String? = SERVER,
    ) = RequestViewDto(
        id = id,
        externalId = "HOST-101",
        title = "Новая ВМ",
        description = "нужен сервер",
        ownerId = OWNER,
        referenceId = referenceId,
        referenceCode = referenceCode,
        os = "Debian 12",
        serverId = serverId,
        cpuCores = 8,
        ramGb = 16,
        diskGb = 120,
        status = status,
        type = type,
        urgent = true,
        priority = priority,
        archived = true,
        tags = listOf("coursework", "urgent"),
        createdAt = "2026-02-01T10:00:00Z",
        updatedAt = "2026-02-02T11:30:00Z",
        version = 7,
    )

    private fun draft(externalId: String? = "HOST-101") = RequestDraft(
        externalId = externalId,
        title = "Новая ВМ",
        description = "нужен сервер",
        referenceId = REF,
        cpuCores = 4,
        ramGb = 8,
        diskGb = 40,
        urgent = true,
        tags = listOf("coursework"),
    )

    private companion object {
        const val ID = "11111111-1111-1111-1111-111111111111"
        const val SECOND_ID = "44444444-4444-4444-4444-444444444444"
        const val OWNER = "33333333-3333-3333-3333-333333333333"
        const val REF = "22222222-2222-2222-2222-222222222222"
        const val SERVER = "55555555-5555-5555-5555-555555555555"

        val MINIMAL_VIEW = """
            {
              "id": "$ID",
              "externalId": "HOST-101",
              "title": "Новая ВМ",
              "description": "нужен сервер",
              "ownerId": "$OWNER",
              "os": "Debian 12",
              "cpuCores": 8,
              "ramGb": 16,
              "diskGb": 120,
              "status": "APPROVED",
              "type": "CHANGE",
              "createdAt": "2026-02-01T10:00:00Z",
              "updatedAt": "2026-02-02T11:30:00Z",
              "version": 7
            }
        """.trimIndent()
    }
}
