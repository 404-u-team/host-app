package dev.hostapp.mobile.feature.servers.data

import dev.hostapp.mobile.feature.servers.data.dto.LegacyServerViewDto
import dev.hostapp.mobile.feature.servers.data.dto.LegacyUpdateServerInputDto
import dev.hostapp.mobile.feature.servers.domain.ServerDraft
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Маппинги legacy `/servers`: snake_case DTO <-> домен, отсутствующие списки адресов, тело update. */
class ServerMappersTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @Test fun `LegacyServerView маппится в домен без потери полей`() {
        val server = view().toDomain()

        assertEquals(ID, server.id)
        assertEquals("web-01", server.hostname)
        assertEquals("Ubuntu 22.04", server.os)
        assertEquals(listOf("10.0.0.1", "10.0.0.2"), server.ipv4Addresses)
        assertEquals(listOf("2001:db8::1"), server.ipv6Addresses)
        assertEquals(8, server.cpuCores)
        assertEquals(16, server.ramGb)
        assertEquals(200, server.diskGb)
        assertEquals("2026-01-01T00:00:00Z", server.createdAt)
        assertEquals("2026-01-02T00:00:00Z", server.updatedAt)
    }

    @Test fun `JSON без адресов и ОС даёт пустые списки и null os`() {
        val server = json.decodeFromString<LegacyServerViewDto>(MINIMAL_VIEW).toDomain()

        assertNull(server.os)
        assertEquals(emptyList<String>(), server.ipv4Addresses)
        assertEquals(emptyList<String>(), server.ipv6Addresses)
    }

    @Test fun `snake_case поля ответа разбираются`() {
        val dto = json.decodeFromString<LegacyServerViewDto>(FULL_VIEW)

        assertEquals(listOf("10.0.0.1"), dto.ipv4Addresses)
        assertEquals(listOf("2001:db8::1"), dto.ipv6Addresses)
        assertEquals(8, dto.cpuCores)
        assertEquals(16, dto.ramGb)
        assertEquals(200, dto.diskGb)
        assertEquals("2026-01-01T00:00:00Z", dto.createdAt)
        assertEquals("2026-01-02T00:00:00Z", dto.updatedAt)
    }

    @Test fun `ServerDraft маппится в LegacyUpdateServerInput`() {
        val dto = draft().toDto()

        assertEquals(
            LegacyUpdateServerInputDto(
                hostname = "web-01",
                ipv4Addresses = listOf("10.0.0.1"),
                ipv6Addresses = listOf("2001:db8::1"),
                cpuCores = 8,
                ramGb = 16,
                diskGb = 200,
            ),
            dto,
        )
    }

    @Test fun `пустые списки адресов отправляются как массивы, а не теряются`() {
        val encoded = json.encodeToString(draft(ipv4 = emptyList(), ipv6 = emptyList()).toDto())

        assertEquals(
            """{"hostname":"web-01","ipv4_addresses":[],"ipv6_addresses":[],"cpu_cores":8,"ram_gb":16,"disk_gb":200}""",
            encoded,
        )
    }

    private fun view() = LegacyServerViewDto(
        id = ID,
        hostname = "web-01",
        os = "Ubuntu 22.04",
        ipv4Addresses = listOf("10.0.0.1", "10.0.0.2"),
        ipv6Addresses = listOf("2001:db8::1"),
        cpuCores = 8,
        ramGb = 16,
        diskGb = 200,
        createdAt = "2026-01-01T00:00:00Z",
        updatedAt = "2026-01-02T00:00:00Z",
    )

    private fun draft(
        ipv4: List<String> = listOf("10.0.0.1"),
        ipv6: List<String> = listOf("2001:db8::1"),
    ) = ServerDraft(
        hostname = "web-01",
        ipv4Addresses = ipv4,
        ipv6Addresses = ipv6,
        cpuCores = 8,
        ramGb = 16,
        diskGb = 200,
    )

    private companion object {
        const val ID = "11111111-1111-1111-1111-111111111111"

        val MINIMAL_VIEW = """
            {
              "id": "$ID",
              "hostname": "web-01",
              "cpu_cores": 8,
              "ram_gb": 16,
              "disk_gb": 200,
              "created_at": "2026-01-01T00:00:00Z",
              "updated_at": "2026-01-02T00:00:00Z"
            }
        """.trimIndent()

        val FULL_VIEW = """
            {
              "id": "$ID",
              "hostname": "web-01",
              "os": "Ubuntu 22.04",
              "ipv4_addresses": ["10.0.0.1"],
              "ipv6_addresses": ["2001:db8::1"],
              "cpu_cores": 8,
              "ram_gb": 16,
              "disk_gb": 200,
              "created_at": "2026-01-01T00:00:00Z",
              "updated_at": "2026-01-02T00:00:00Z"
            }
        """.trimIndent()
    }
}
