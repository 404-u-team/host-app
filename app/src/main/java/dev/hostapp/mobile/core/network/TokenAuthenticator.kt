package dev.hostapp.mobile.core.network

import dev.hostapp.mobile.core.auth.TokenRefresher
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/** При 401 запрашивает новый access через [TokenRefresher] и повторяет запрос один раз. */
class TokenAuthenticator(private val refresher: TokenRefresher) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val failed = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        if (response.retryCount() >= 1) return null
        val fresh = runBlocking { refresher.refreshAfterUnauthorized(failed) } ?: return null
        return response.request.newBuilder().header("Authorization", "Bearer $fresh").build()
    }

    private fun Response.retryCount(): Int {
        var count = 0
        var prior = priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
