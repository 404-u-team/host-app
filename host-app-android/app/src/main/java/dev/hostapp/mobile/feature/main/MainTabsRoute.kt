package dev.hostapp.mobile.feature.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsViewModel
import dev.hostapp.mobile.feature.requests.ui.list.RequestsListViewModel
import dev.hostapp.mobile.feature.servers.ui.list.ServersListViewModel

/**
 * Hilt-обёртка главного каркаса: подключает реальные [RequestsListViewModel] и
 * [ServersListViewModel] к [MainTabsScreen] вместо демо-данных.
 *
 * [requestsRefreshKey] и [serversRefreshKey] — «счётчики изменений» из навигатора:
 * когда пользователь возвращается после создания/удаления, ключ увеличивается,
 * и список перезагружается один раз (обработанные значения запоминаются в saveable-состоянии).
 * [notice] — одноразовое сообщение, которое каркас показывает в своём Snackbar.
 */
@Composable
fun MainTabsRoute(
    user: UserProfile,
    onLogout: () -> Unit,
    onOpenRequest: (String) -> Unit,
    onCreateRequest: () -> Unit,
    onOpenServer: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: MainTab = MainTab.REQUESTS,
    requestsRefreshKey: Long = 0L,
    serversRefreshKey: Long = 0L,
    notice: String? = null,
    onNoticeShown: () -> Unit = {},
    requestsViewModel: RequestsListViewModel = hiltViewModel(),
    serversViewModel: ServersListViewModel = hiltViewModel(),
    analyticsViewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val requestsState by requestsViewModel.state.collectAsStateWithLifecycle()
    val serversState by serversViewModel.state.collectAsStateWithLifecycle()
    val analyticsState by analyticsViewModel.state.collectAsStateWithLifecycle()

    var handledRequestsRefresh by rememberSaveable { mutableStateOf(0L) }
    var handledServersRefresh by rememberSaveable { mutableStateOf(0L) }

    LaunchedEffect(requestsRefreshKey) {
        if (requestsRefreshKey > handledRequestsRefresh) {
            handledRequestsRefresh = requestsRefreshKey
            requestsViewModel.onRefresh()
        }
    }
    LaunchedEffect(serversRefreshKey) {
        if (serversRefreshKey > handledServersRefresh) {
            handledServersRefresh = serversRefreshKey
            serversViewModel.refresh()
        }
    }

    MainTabsScreen(
        user = user,
        onLogout = onLogout,
        requestsState = requestsState,
        serversState = serversState,
        modifier = modifier,
        initialTab = initialTab,
        onOpenRequest = onOpenRequest,
        onCreateRequest = onCreateRequest,
        onOpenServer = onOpenServer,
        onRequestsQueryChange = requestsViewModel::onQueryChange,
        onRequestsRefresh = requestsViewModel::onRefresh,
        onRequestsRetry = requestsViewModel::onRetry,
        onRequestsLoadMore = requestsViewModel::onLoadMore,
        onRequestsSegmentChange = requestsViewModel::onSegmentChange,
        onRequestsFilterEvent = requestsViewModel::onFilterEvent,
        onServersQueryChange = serversViewModel::onQueryChange,
        onServersRefresh = serversViewModel::refresh,
        onServersRetry = serversViewModel::retry,
        onServersLoadMore = {},
        analyticsState = analyticsState,
        onAnalyticsOpened = analyticsViewModel::ensureLoaded,
        onAnalyticsRefresh = analyticsViewModel::refresh,
        onAnalyticsRetry = analyticsViewModel::retry,
        onAnalyticsRefreshErrorShown = analyticsViewModel::onRefreshErrorShown,
        onAnalyticsRefreshSuccessShown = analyticsViewModel::onRefreshSuccessShown,
        notice = notice,
        onNoticeShown = onNoticeShown,
    )
}
