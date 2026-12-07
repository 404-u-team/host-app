package dev.hostapp.mobile.core.network

import okhttp3.Interceptor
import okhttp3.Response

/** Добавляет `Authorization: Bearer <access>` и `Accept: application/json`, если токен есть. */
class AuthHeaderInterceptor(private val accessToken: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder().header("Accept", "application/json")
        val token = accessToken()
        if (token != null && chain.request().header("Authorization") == null) {
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}
