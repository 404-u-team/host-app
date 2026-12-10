package dev.hostapp.mobile.feature.servers.data

import dev.hostapp.mobile.feature.servers.data.dto.LegacyServerViewDto
import dev.hostapp.mobile.feature.servers.data.dto.LegacyUpdateServerInputDto
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServerDraft

/**
 * `LegacyServerView` -> [Server].
 * `id` остаётся строкой UUID, `created_at`/`updated_at` — исходные ISO-строки без переформатирования.
 * Отсутствующие в ответе списки адресов приходят из DTO как пустые.
 */
fun LegacyServerViewDto.toDomain() = Server(
    id = id,
    hostname = hostname,
    os = os,
    ipv4Addresses = ipv4Addresses,
    ipv6Addresses = ipv6Addresses,
    cpuCores = cpuCores,
    ramGb = ramGb,
    diskGb = diskGb,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

/** [ServerDraft] -> `LegacyUpdateServerInput`: редактируются hostname, адреса и ресурсы. */
fun ServerDraft.toDto() = LegacyUpdateServerInputDto(
    hostname = hostname,
    ipv4Addresses = ipv4Addresses,
    ipv6Addresses = ipv6Addresses,
    cpuCores = cpuCores,
    ramGb = ramGb,
    diskGb = diskGb,
)
