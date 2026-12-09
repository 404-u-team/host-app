package dev.hostapp.mobile.feature.requests.domain

enum class RequestStatus { CREATED, APPROVED, REJECTED, COMPLETED, CANCELLED }

data class RequestItem(
    val id: String,
    val title: String,
    val serverName: String?,
    val status: RequestStatus,
    val author: String,
    val createdAt: String,
)
