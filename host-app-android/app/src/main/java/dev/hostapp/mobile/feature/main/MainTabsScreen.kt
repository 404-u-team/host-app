package dev.hostapp.mobile.feature.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.components.PearlBottomNav
import dev.hostapp.mobile.core.ui.components.PearlHaloBackground
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlNavItem
import dev.hostapp.mobile.core.ui.components.PearlRootTopBar
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.components.initialsOf
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsContent
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsMode
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsUiState
import dev.hostapp.mobile.feature.analytics.ui.components.AnalyticsRefreshButton
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterEvent
import dev.hostapp.mobile.feature.requests.ui.RequestsListContent
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import dev.hostapp.mobile.feature.requests.ui.RequestsSegment
import dev.hostapp.mobile.feature.servers.ui.ServersListContent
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
 *
 * Экран не знает о Hilt и навигации: списки приходят готовым состоянием из
 * [MainTabsRoute], а клики уходят колбэками (создание, открытие карточки).
 * Поиск и сегменты выполняет ViewModel списка, поэтому здесь нет локальной фильтрации.
 */
@Composable
fun MainTabsScreen(
    user: UserProfile,
    onLogout: () -> Unit,
    requestsState: RequestsListUiState,
    serversState: ServersListUiState,
    modifier: Modifier = Modifier,
    initialTab: MainTab = MainTab.REQUESTS,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenRequest: (String) -> Unit = {},
    onCreateRequest: (() -> Unit)? = null,
    onOpenServer: (String) -> Unit = {},
    onRequestsQueryChange: (String) -> Unit = {},
    onRequestsRefresh: () -> Unit = {},
    onRequestsRetry: () -> Unit = {},
    onRequestsLoadMore: () -> Unit = {},
    onRequestsSegmentChange: (RequestsSegment) -> Unit = {},
    onRequestsFilterEvent: (RequestsFilterEvent) -> Unit = {},
    onServersQueryChange: (String) -> Unit = {},
    onServersRefresh: () -> Unit = {},
    onServersRetry: () -> Unit = {},
    onServersLoadMore: () -> Unit = {},
    analyticsState: AnalyticsUiState = AnalyticsUiState(),
    onAnalyticsOpened: () -> Unit = {},
    onAnalyticsRefresh: () -> Unit = {},
    onAnalyticsRetry: () -> Unit = {},
    onAnalyticsRefreshErrorShown: () -> Unit = {},
    onAnalyticsRefreshSuccessShown: () -> Unit = {},
    notice: String? = null,
    onNoticeShown: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val canWrite = user.primaryRole != Role.VIEWER
    val newRequests = requestsState.items.count { it.status == RequestStatus.CREATED }

    // Одноразовое сообщение из навигатора (например, «Заявка удалена навсегда»):
    // показываем его в списке и сразу сбрасываем, чтобы оно не повторилось.
    LaunchedEffect(notice) {
        if (notice != null) {
            onNoticeShown()
            scope.launch { snackbarHostState.showSnackbar(notice) }
        }
    }

    // Аналитика грузится при первом открытии вкладки, а не при старте приложения:
    // до этого запроса к /api/analytics/summary нет.
    LaunchedEffect(tab) {
        if (tab == MainTab.ANALYTICS) onAnalyticsOpened()
    }

    // Ошибка обновления не стирает старые цифры: показываем её поверх данных.
    val analyticsRefreshError = analyticsState.refreshError
    LaunchedEffect(analyticsRefreshError) {
        if (analyticsRefreshError != null) {
            onAnalyticsRefreshErrorShown()
            scope.launch {
                val dataLabel = analyticsState.updatedAtLabel
                val message = if (dataLabel != null) {
                    "Не удалось обновить · данные на $dataLabel"
                } else {
                    "Не удалось обновить"
                }
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Повторить",
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed) onAnalyticsRefresh()
            }
        }
    }
    LaunchedEffect(analyticsState.refreshSucceeded) {
        if (analyticsState.refreshSucceeded) {
            onAnalyticsRefreshSuccessShown()
            scope.launch { snackbarHostState.showSnackbar("Сводка обновлена") }
        }
    }

    val topTitle = when (tab) {
        MainTab.REQUESTS -> "Заявки"
        MainTab.SERVERS -> "Серверы"
        MainTab.ANALYTICS -> "Аналитика"
        MainTab.PROFILE -> "Профиль"
    }
    val topSubtitle = when (tab) {
        MainTab.REQUESTS -> waitingLabel(newRequests)
        MainTab.SERVERS -> serverCountLabel(serversState.items.size)
        MainTab.ANALYTICS -> if (user.primaryRole == Role.ADMIN) {
            "Все заявки за всё время"
        } else {
            "Ваши заявки за всё время"
        }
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
                    titleAction = if (
                        tab == MainTab.ANALYTICS &&
                        analyticsState.mode != AnalyticsMode.FORBIDDEN &&
                        analyticsState.mode != AnalyticsMode.ERROR
                    ) {
                        {
                            AnalyticsRefreshButton(
                                loading = analyticsState.refreshing ||
                                    analyticsState.mode == AnalyticsMode.LOADING,
                                onClick = onAnalyticsRefresh,
                            )
                        }
                    } else {
                        null
                    },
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
                        state = requestsState,
                        onQueryChange = onRequestsQueryChange,
                        onRefresh = onRequestsRefresh,
                        onRetry = onRequestsRetry,
                        onLoadMore = onRequestsLoadMore,
                        modifier = Modifier.weight(1f),
                        onItemClick = { request -> onOpenRequest(request.id) },
                        showHeader = false,
                        onCreateRequest = if (canWrite) {
                            {
                                val create = onCreateRequest
                                if (create != null) {
                                    create()
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Создание заявки появится на следующем этапе")
                                    }
                                }
                            }
                        } else {
                            null
                        },
                        onFilterEvent = onRequestsFilterEvent,
                        onSegmentChange = onRequestsSegmentChange,
                    )
                    MainTab.SERVERS -> ServersListContent(
                        state = serversState,
                        onQueryChange = onServersQueryChange,
                        onRefresh = onServersRefresh,
                        onRetry = onServersRetry,
                        onLoadMore = onServersLoadMore,
                        modifier = Modifier.weight(1f),
                        onItemClick = { server -> onOpenServer(server.id) },
                        showHeader = false,
                    )
                    MainTab.ANALYTICS -> AnalyticsContent(
                        state = analyticsState,
                        onRefresh = onAnalyticsRefresh,
                        onRetry = onAnalyticsRetry,
                        onOpenRequests = { tab = MainTab.REQUESTS },
                        modifier = Modifier.weight(1f),
                    )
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
