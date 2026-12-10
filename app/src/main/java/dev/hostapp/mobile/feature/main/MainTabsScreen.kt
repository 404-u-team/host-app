package dev.hostapp.mobile.feature.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.components.PearlBottomNav
import dev.hostapp.mobile.core.ui.components.PearlHaloBackground
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlNavItem
import dev.hostapp.mobile.core.ui.components.PearlRootTopBar
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.components.initialsOf
import dev.hostapp.mobile.core.ui.components.list.PearlEmptyState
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
import kotlinx.coroutines.launch

enum class MainTab(val label: String, val icon: ImageVector) {
    REQUESTS("Заявки", PearlIcons.FileText),
    SERVERS("Серверы", PearlIcons.Server),
    ANALYTICS("Аналитика", PearlIcons.BarChart),
    PROFILE("Профиль", PearlIcons.User),
}

/**
 * Каркас главного раздела: верхний ряд с жемчужиной, заголовок экрана, плавающая
 * навигация с FAB. VIEWER не видит FAB и доступных на запись действий.
 */
@Composable
fun MainTabsScreen(
    user: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: MainTab = MainTab.REQUESTS,
    requestsState: RequestsListUiState? = null,
    serversState: ServersListUiState? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onCreateRequest: (() -> Unit)? = null,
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

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val canWrite = user.primaryRole != Role.VIEWER
    val newRequests = baseRequests.items.count { it.status == RequestStatus.CREATED }

    val topTitle = when (tab) {
        MainTab.REQUESTS -> "Заявки"
        MainTab.SERVERS -> "Серверы"
        MainTab.ANALYTICS -> "Аналитика"
        MainTab.PROFILE -> "Профиль"
    }
    val topSubtitle = when (tab) {
        MainTab.REQUESTS -> waitingLabel(newRequests)
        MainTab.SERVERS -> serverCountLabel(baseServers.items.size)
        MainTab.ANALYTICS -> "Сводка по заявкам и серверам"
        MainTab.PROFILE -> "Аккаунт и доступ"
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { PearlSnackbarHost(snackbarHostState) },
        bottomBar = {
            PearlBottomNav(
                items = MainTab.entries.map { PearlNavItem(it.label, it.icon) },
                selectedIndex = tab.ordinal,
                onSelect = { tab = MainTab.entries[it] },
                showFab = canWrite,
                onFabClick = {
                    if (onCreateRequest != null) {
                        onCreateRequest()
                    } else {
                        scope.launch { snackbarHostState.showSnackbar("Создание заявки появится на следующем этапе") }
                    }
                },
            )
        },
    ) { padding ->
        PearlHaloBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding(),
            ) {
                PearlRootTopBar(
                    title = topTitle,
                    subtitle = topSubtitle,
                    initials = initialsOf(user.name, user.surname),
                    modifier = Modifier.padding(horizontal = PearlTheme.spacing.screenHorizontal),
                    onNotificationsClick = {
                        if (onOpenNotifications != null) {
                            onOpenNotifications()
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Уведомлений пока нет") }
                        }
                    },
                    onAvatarClick = { tab = MainTab.PROFILE },
                )
                when (tab) {
                    MainTab.REQUESTS -> RequestsListContent(
                        state = baseRequests.copy(
                            query = requestsQuery,
                            items = filteredRequests,
                            mode = if (baseRequests.mode == RequestsListMode.NORMAL && filteredRequests.isEmpty()) {
                                RequestsListMode.EMPTY
                            } else {
                                baseRequests.mode
                            },
                        ),
                        onQueryChange = { requestsQuery = it },
                        onRefresh = {}, onRetry = {}, onLoadMore = {},
                        modifier = Modifier.weight(1f),
                        showHeader = false,
                        onCreateRequest = if (canWrite) {
                            { onCreateRequest?.invoke() ?: scope.launch { snackbarHostState.showSnackbar("Создание заявки появится на следующем этапе") } }
                        } else {
                            null
                        },
                        onFiltersClick = {
                            scope.launch { snackbarHostState.showSnackbar("Фильтры появятся на следующем этапе") }
                        },
                    )
                    MainTab.SERVERS -> ServersListContent(
                        state = baseServers.copy(
                            query = serversQuery,
                            items = filteredServers,
                            mode = if (baseServers.mode == ServersListMode.NORMAL && filteredServers.isEmpty()) {
                                ServersListMode.EMPTY
                            } else {
                                baseServers.mode
                            },
                        ),
                        onQueryChange = { serversQuery = it },
                        onRefresh = {}, onRetry = {}, onLoadMore = {},
                        modifier = Modifier.weight(1f),
                        showHeader = false,
                    )
                    MainTab.ANALYTICS -> AnalyticsContent(modifier = Modifier.weight(1f))
                    MainTab.PROFILE -> MainPlaceholderContent(
                        user = user,
                        onLogout = onLogout,
                        modifier = Modifier.weight(1f),
                        showHeader = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        PearlEmptyState(
            title = "Аналитика скоро появится",
            text = "Здесь будут графики по заявкам и серверам за выбранный период.",
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

private fun waitingLabel(count: Int): String = when {
    count == 0 -> "Активных заявок пока нет"
    count % 10 == 1 && count % 100 != 11 -> "$count новая ждёт решения"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count новые ждут решения"
    else -> "$count новых ждут решения"
}

private fun serverCountLabel(count: Int): String = when {
    count == 0 -> "Серверов пока нет"
    count % 10 == 1 && count % 100 != 11 -> "$count сервер в реестре"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count сервера в реестре"
    else -> "$count серверов в реестре"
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
