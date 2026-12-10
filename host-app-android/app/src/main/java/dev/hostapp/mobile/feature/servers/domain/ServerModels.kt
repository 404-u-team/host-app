package dev.hostapp.mobile.feature.servers.domain

/**
 * Доменные модели серверов, выровненные по legacy `LegacyServerView`.
 * Snake_case DTO (`ipv4_addresses`, `cpu_cores`, ...) появятся в слое data.
 */
data class Server(
    val id: String,
    val hostname: String,
    val os: String?,
    val ipv4Addresses: List<String>,
    val ipv6Addresses: List<String>,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
    val createdAt: String,
    val updatedAt: String,
)

/** Полезная нагрузка редактирования сервера (`LegacyUpdateServerInput`). */
data class ServerDraft(
    val hostname: String,
    val ipv4Addresses: List<String>,
    val ipv6Addresses: List<String>,
    val cpuCores: Int,
    val ramGb: Int,
    val diskGb: Int,
)
