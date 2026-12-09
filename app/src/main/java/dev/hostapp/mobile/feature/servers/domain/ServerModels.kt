package dev.hostapp.mobile.feature.servers.domain

data class ServerItem(
    val id: String,
    val name: String,
    val address: String,
    val os: String,
    val tags: List<String> = emptyList(),
)
