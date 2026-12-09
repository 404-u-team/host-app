package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.main.sampleServersState
import dev.hostapp.mobile.feature.servers.ui.ServersListContent
import dev.hostapp.mobile.feature.servers.ui.ServersListMode
import dev.hostapp.mobile.feature.servers.ui.ServersListUiState
import org.junit.Test

class ServersListScreenshotTest : ScreenshotTestBase() {

    @Test fun normal() = shot("servers-list") { ServersListContent(state = sampleServersState(), onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {}) }

    @Test fun empty() = shot("servers-empty") {
        ServersListContent(state = ServersListUiState(mode = ServersListMode.EMPTY), onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {})
    }

    @Test fun loading() = shot("servers-loading") {
        ServersListContent(state = ServersListUiState(mode = ServersListMode.LOADING), onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {})
    }

    @Test fun error() = shot("servers-error") {
        ServersListContent(
            state = ServersListUiState(mode = ServersListMode.ERROR, banner = ErrorBanner(title = "Не удалось загрузить серверы", text = "Сервер вернул ошибку. Попробуйте ещё раз.", correlationId = "srv-err-1")),
            onQueryChange = {}, onRefresh = {}, onRetry = {}, onLoadMore = {},
        )
    }
}
