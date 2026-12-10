package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.main.MainTab
import dev.hostapp.mobile.feature.main.MainTabsScreen
import dev.hostapp.mobile.feature.main.sampleRequestsState
import dev.hostapp.mobile.feature.main.sampleServersState
import dev.hostapp.mobile.feature.requests.ui.RequestsListContent
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsListUiState
import org.junit.Test

class RequestsListScreenshotTest : ScreenshotTestBase() {
    private val user = UserProfile(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"), "Иван", "Петров", "ivan@example.com", setOf(Role.EDITOR), active = true, mustChangePassword = false)

    @Test fun normal() = shot("requests-list") { MainTabsScreen(user = user, onLogout = {}, initialTab = MainTab.REQUESTS, requestsState = sampleRequestsState(user), serversState = sampleServersState()) }

    @Test fun empty() = shot("requests-empty") {
        RequestsListContent(state = RequestsListUiState(mode = RequestsListMode.EMPTY), onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {})
    }

    @Test fun loading() = shot("requests-loading") {
        RequestsListContent(state = RequestsListUiState(mode = RequestsListMode.LOADING), onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {})
    }

    @Test fun error() = shot("requests-error") {
        RequestsListContent(
            state = RequestsListUiState(mode = RequestsListMode.ERROR, banner = ErrorBanner(title = "Нет связи с сервером", text = "Проверьте подключение и попробуйте снова.", correlationId = "req-err-1")),
            onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {},
        )
    }
}
