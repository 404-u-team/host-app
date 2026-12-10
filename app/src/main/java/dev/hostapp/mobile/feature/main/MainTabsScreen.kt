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
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.ui.RequestsListContent
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import dev.hostapp.mobile.feature.servers.domain.Server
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
            it.externalId.contains(q, ignoreCase = true) ||
                it.title.contains(q, ignoreCase = true) ||
                it.os.contains(q, ignoreCase = true)
        }
    }
    val filteredServers = remember(baseServers.items, serversQuery) {
        val q = serversQuery.trim()
        if (q.isEmpty()) baseServers.items else baseServers.items.filter {
            it.hostname.contains(q, ignoreCase = true) ||
                (it.os?.contains(q, ignoreCase = true) == true) ||
                it.ipv4Addresses.any { ip -> ip.contains(q, ignoreCase = true) }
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

fun sampleRequests(user: UserProfile): List<Request> {
    val owner = user.id.toString()
    fun request(
        id: String,
        externalId: String,
        title: String,
        os: String,
        status: RequestStatus,
        type: RequestType,
        createdAt: String,
        updatedAt: String = createdAt,
        urgent: Boolean = false,
        archived: Boolean = false,
        tags: List<String> = emptyList(),
    ) = Request(
        id = id,
        externalId = externalId,
        title = title,
        description = title,
        ownerId = owner,
        referenceId = null,
        referenceCode = null,
        os = os,
        serverId = null,
        cpuCores = 4,
        ramGb = 8,
        diskGb = 100,
        status = status,
        type = type,
        urgent = urgent,
        priority = if (urgent) Priority.HIGH else Priority.STANDARD,
        archived = archived,
        tags = tags,
        createdAt = createdAt,
        updatedAt = updatedAt,
        version = 1,
    )
    return listOf(
        request(
            id = "00000000-0000-4000-8000-000000000042",
            externalId = "REQ-1042",
            title = "Доступ к базе analytics",
            os = "Ubuntu 24.04",
            status = RequestStatus.CREATED,
            type = RequestType.CREATE,
            createdAt = "2026-12-08T09:15:00Z",
            urgent = true,
            tags = listOf("analytics"),
        ),
        request(
            id = "00000000-0000-4000-8000-000000000041",
            externalId = "REQ-1041",
            title = "Обновление Nginx",
            os = "Debian 12",
            status = RequestStatus.APPROVED,
            type = RequestType.CHANGE,
            createdAt = "2026-12-07T14:40:00Z",
            updatedAt = "2026-12-08T08:05:00Z",
            tags = listOf("edge"),
        ),
        request(
            id = "00000000-0000-4000-8000-000000000039",
            externalId = "REQ-1039",
            title = "Перезапуск worker",
            os = "Ubuntu 22.04",
            status = RequestStatus.COMPLETED,
            type = RequestType.CHANGE,
            createdAt = "2026-12-05T11:20:00Z",
            archived = true,
        ),
        request(
            id = "00000000-0000-4000-8000-000000000035",
            externalId = "REQ-1035",
            title = "Открыть порт 5432",
            os = "Ubuntu 24.04",
            status = RequestStatus.REJECTED,
            type = RequestType.CREATE,
            createdAt = "2026-12-02T16:10:00Z",
            archived = true,
        ),
        request(
            id = "00000000-0000-4000-8000-000000000030",
            externalId = "REQ-1030",
            title = "Расширить диск",
            os = "Debian 12",
            status = RequestStatus.CANCELLED,
            type = RequestType.CANCEL,
            createdAt = "2026-11-28T10:00:00Z",
            archived = true,
        ),
    )
}

fun sampleRequestsState(user: UserProfile): RequestsListUiState =
    RequestsListUiState(mode = RequestsListMode.NORMAL, items = sampleRequests(user))

fun sampleServers(): List<Server> = listOf(
    Server(
        id = "00000000-0000-4000-8000-000000000101",
        hostname = "srv-analytics-01",
        os = "Ubuntu 24.04",
        ipv4Addresses = listOf("10.0.12.14"),
        ipv6Addresses = emptyList(),
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        createdAt = "2026-01-12T08:00:00Z",
        updatedAt = "2026-12-08T09:15:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000102",
        hostname = "srv-edge-02",
        os = "Debian 12",
        ipv4Addresses = listOf("10.0.12.22", "10.0.12.23"),
        ipv6Addresses = emptyList(),
        cpuCores = 4,
        ramGb = 8,
        diskGb = 80,
        createdAt = "2026-02-03T10:30:00Z",
        updatedAt = "2026-12-07T14:40:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000103",
        hostname = "srv-app-03",
        os = "Ubuntu 22.04",
        ipv4Addresses = listOf("10.0.12.31"),
        ipv6Addresses = emptyList(),
        cpuCores = 4,
        ramGb = 16,
        diskGb = 200,
        createdAt = "2026-03-21T12:00:00Z",
        updatedAt = "2026-12-05T11:20:00Z",
    ),
    Server(
        id = "00000000-0000-4000-8000-000000000104",
        hostname = "srv-db-01",
        os = "Ubuntu 24.04",
        ipv4Addresses = listOf("10.0.12.40"),
        ipv6Addresses = emptyList(),
        cpuCores = 16,
        ramGb = 64,
        diskGb = 2000,
        createdAt = "2026-01-05T09:00:00Z",
        updatedAt = "2026-12-02T16:10:00Z",
    ),
)

fun sampleServersState(): ServersListUiState = ServersListUiState(mode = ServersListMode.NORMAL, items = sampleServers())
