package dev.hostapp.mobile.core.navigation

import java.net.URLEncoder

/**
 * Маршруты приложения в том же стиле, что и граф входа: строковые константы
 * для Navigation Compose. Шаблоны с `{arg}` используются как `route` экрана,
 * функции-построители — для `navigate(...)` с подставленным идентификатором.
 *
 * Интеграция в `HostAppNavHost`/`MainTabsScreen` будет позже: здесь только контракт.
 */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val VERIFY_EMAIL = "verify-email"

    const val ARG_REQUEST_ID = "requestId"
    const val ARG_SERVER_ID = "serverId"

    const val REQUESTS = "requests"
    const val REQUEST_CREATE = "requests/create"
    const val REQUEST_DETAIL = "requests/{requestId}"
    const val REQUEST_EDIT = "requests/{requestId}/edit"

    const val SERVERS = "servers"
    const val SERVER_DETAIL = "servers/{serverId}"
    const val SERVER_EDIT = "servers/{serverId}/edit"

    fun requestDetail(requestId: String): String = "requests/${encode(requestId)}"

    fun requestEdit(requestId: String): String = "requests/${encode(requestId)}/edit"

    fun serverDetail(serverId: String): String = "servers/${encode(serverId)}"

    fun serverEdit(serverId: String): String = "servers/${encode(serverId)}/edit"

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")
}
