package dev.hostapp.mobile.feature.servers.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Legacy `LegacyServerView` (`GET /servers`, `GET/PUT /servers/{uuid}`).
 * Поля snake_case, массивы адресов могут отсутствовать в ответе.
 */
@Serializable
data class LegacyServerViewDto(
    val id: String,
    val hostname: String,
    val os: String? = null,
    @SerialName("ipv4_addresses") val ipv4Addresses: List<String> = emptyList(),
    @SerialName("ipv6_addresses") val ipv6Addresses: List<String> = emptyList(),
    @SerialName("cpu_cores") val cpuCores: Int,
    @SerialName("ram_gb") val ramGb: Int,
    @SerialName("disk_gb") val diskGb: Int,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
)

/**
 * Legacy `LegacyUpdateServerInput` (`PUT /servers/{uuid}`, только ADMIN).
 * Значения по умолчанию не заданы: пустые списки адресов отправляются как `[]`, а не теряются при кодировании.
 */
@Serializable
data class LegacyUpdateServerInputDto(
    val hostname: String,
    @SerialName("ipv4_addresses") val ipv4Addresses: List<String>,
    @SerialName("ipv6_addresses") val ipv6Addresses: List<String>,
    @SerialName("cpu_cores") val cpuCores: Int,
    @SerialName("ram_gb") val ramGb: Int,
    @SerialName("disk_gb") val diskGb: Int,
)
