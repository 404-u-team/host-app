package dev.hostapp.mobile.core.network

import javax.inject.Qualifier

/** OkHttp/Retrofit без авторизации: login, refresh, logout и legacy `/auth/...`. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PlainClient

/** OkHttp/Retrofit с Bearer и авто-refresh при 401. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthedClient
