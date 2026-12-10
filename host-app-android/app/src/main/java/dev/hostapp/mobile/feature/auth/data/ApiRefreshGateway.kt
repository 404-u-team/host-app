package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.core.auth.RefreshGateway
import dev.hostapp.mobile.core.auth.TokenPair
import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.feature.auth.data.dto.RefreshRequest

class ApiRefreshGateway(private val api: AuthApi) : RefreshGateway {
    override suspend fun refresh(refreshToken: String): Result<TokenPair> =
        apiCall { api.refresh(RefreshRequest(refreshToken)).toDomain() }
}
