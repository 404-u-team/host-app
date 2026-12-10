package dev.hostapp.mobile.feature.main

import android.R as AndroidR
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.RequestItem
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.ui.RequestsListContent
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import dev.hostapp.mobile.feature.servers.domain.ServerItem
import dev.hostapp.mobile.feature.servers.ui.ServersListContent
import dev.hostapp.mobile.feature.servers.ui.ServersListMode
import dev.hostapp.mobile.feature.servers.ui.ServersListUiState

enum class MainTab(val label: String) { REQUESTS("Заявки"), SERVERS("Серверы"), PROFILE("Профиль") }

/**
 * Каркас главного раздела (этап 2, списки). Данные пока заглушечные — до подключения API.
 * VIEWER видит только свои заявки/серверы и профиль (только чтение).
 */
@Composable
fun MainTabsScreen(
    user: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: MainTab = MainTab.REQUESTS,
    requestsState: RequestsListUiState? = null,
    serversState: ServersListUiState? = null,
) {
    val baseRequests = remember(user.id, user.name, user.surname) { requestsState ?: sampleRequestsState(user) }
    val baseServers = remember { serversState ?: sampleServersState() }
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var requestsQuery by rememberSaveable { mutableStateOf("") }
    var serversQuery by rememberSaveable { mutableStateOf("") }

    val filteredRequests = remember(baseRequests.items, requestsQuery) {
        val q = requestsQuery.trim()
        if (q.isEmpty()) baseRequests.items else baseRequests.items.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.id.contains(q, ignoreCase = true) ||
                (it.serverName?.contains(q, ignoreCase = true) == true) ||
                it.author.contains(q, ignoreCase = true)
        }
    }
    val filteredServers = remember(baseServers.items, serversQuery) {
        val q = serversQuery.trim()
        if (q.isEmpty()) baseServers.items else baseServers.items.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.address.contains(q, ignoreCase = true) ||
                it.os.contains(q, ignoreCase = true) ||
                it.tags.any { tag -> tag.contains(q, ignoreCase = true) }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = PearlTheme.colors.card,
        bottomBar = {
            NavigationBar(containerColor = PearlTheme.colors.navBar) {
                MainTab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(painterResource(AndroidR.drawable.ic_menu_agenda), contentDescription = null) },
                        label = { Text(t.label) },
                    )
                }
            }
        },
    ) { padding ->
        val inner = Modifier.padding(padding)
        when (tab) {
            MainTab.REQUESTS -> RequestsListContent(
                state = baseRequests.copy(
                    query = requestsQuery,
                    items = filteredRequests,
                    mode = if (baseRequests.mode == RequestsListMode.NORMAL && filteredRequests.isEmpty()) RequestsListMode.EMPTY else baseRequests.mode,
                ),
                onQueryChange = { requestsQuery = it },
                onRefresh = {}, onRetry = {}, onLoadMore = {},
                modifier = inner,
            )
            MainTab.SERVERS -> ServersListContent(
                state = baseServers.copy(
                    query = serversQuery,
                    items = filteredServers,
                    mode = if (baseServers.mode == ServersListMode.NORMAL && filteredServers.isEmpty()) ServersListMode.EMPTY else baseServers.mode,
                ),
                onQueryChange = { serversQuery = it },
                onRefresh = {}, onRetry = {}, onLoadMore = {},
                modifier = inner,
            )
            MainTab.PROFILE -> MainPlaceholderContent(user = user, onLogout = onLogout, modifier = inner)
        }
    }
}

fun sampleRequests(user: UserProfile): List<RequestItem> {
    val own = "${user.surname} ${user.name}".trim()
    return listOf(
        RequestItem("REQ-1042", "Доступ к базе analytics", "srv-analytics-01", RequestStatus.CREATED, own, "08.12.2026"),
        RequestItem("REQ-1041", "Обновление Nginx", "srv-edge-02", RequestStatus.APPROVED, own, "07.12.2026"),
        RequestItem("REQ-1039", "Перезапуск worker", "srv-app-03", RequestStatus.COMPLETED, own, "05.12.2026"),
        RequestItem("REQ-1035", "Открыть порт 5432", "srv-db-01", RequestStatus.REJECTED, own, "02.12.2026"),
        RequestItem("REQ-1030", "Расширить диск", "srv-db-01", RequestStatus.CANCELLED, own, "28.11.2026"),
    )
}

fun sampleRequestsState(user: UserProfile): RequestsListUiState =
    RequestsListUiState(mode = RequestsListMode.NORMAL, items = sampleRequests(user))

fun sampleServers(): List<ServerItem> = listOf(
    ServerItem("s1", "srv-analytics-01", "10.0.12.14", "Ubuntu 24.04", listOf("prod", "analytics")),
    ServerItem("s2", "srv-edge-02", "10.0.12.22", "Debian 12", listOf("prod", "edge")),
    ServerItem("s3", "srv-app-03", "10.0.12.31", "Ubuntu 22.04", listOf("stage")),
    ServerItem("s4", "srv-db-01", "10.0.12.40", "PostgreSQL host / Ubuntu 24.04", listOf("prod", "db")),
)

fun sampleServersState(): ServersListUiState = ServersListUiState(mode = ServersListMode.NORMAL, items = sampleServers())
