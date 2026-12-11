package dev.hostapp.mobile.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsEmptyState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsErrorState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsForbiddenState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsLoadingState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsLongOsState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsRefreshErrorState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsState
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsUiState
import dev.hostapp.mobile.feature.main.MainTab
import dev.hostapp.mobile.feature.main.MainTabsScreen
import dev.hostapp.mobile.feature.main.sampleRequestsState
import dev.hostapp.mobile.feature.main.sampleServersState
import org.junit.Test
import org.robolectric.annotation.Config
import java.util.UUID

/**
 * Полноэкранные кадры вкладки «Аналитика»: шапка с кнопкой обновления, контент,
 * пусто/ошибка/403/обновление и 200 %. Светлая и тёмная темы — через [shot].
 */
class AnalyticsScreenScreenshotTest : ScreenshotTestBase() {

    private fun user(role: Role) = UserProfile(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Иван",
        surname = "Петров",
        login = "ivan@example.com",
        roles = setOf(role),
        active = true,
        mustChangePassword = false,
    )

    @Composable
    private fun screen(state: AnalyticsUiState, role: Role = Role.ADMIN) {
        val profile = user(role)
        MainTabsScreen(
            user = profile,
            onLogout = {},
            requestsState = sampleRequestsState(profile),
            serversState = sampleServersState(),
            initialTab = MainTab.ANALYTICS,
            analyticsState = state,
        )
    }

    @Test
    fun content() = shot("analytics-screen") { screen(sampleAnalyticsState()) }

    @Test
    fun loading() = shot(
        "analytics-screen-loading",
        beforeLight = { composeRule.mainClock.advanceTimeBy(400) },
    ) { screen(sampleAnalyticsLoadingState()) }

    @Test
    fun empty() = shot("analytics-screen-empty") { screen(sampleAnalyticsEmptyState()) }

    @Test
    fun error() = shot("analytics-screen-error") { screen(sampleAnalyticsErrorState()) }

    @Test
    fun forbidden() = shot("analytics-screen-forbidden") {
        screen(sampleAnalyticsForbiddenState(), role = Role.EDITOR)
    }

    @Test
    fun refreshError() = shot("analytics-screen-refresh-error") {
        screen(sampleAnalyticsRefreshErrorState())
    }

    @Test
    fun longOsName() = shot(
        "analytics-screen-long-os",
        afterLight = ::scrollDown,
        afterDark = ::scrollDown,
    ) { screen(sampleAnalyticsLongOsState()) }

    @Test
    @Config(fontScale = 2f)
    fun fontScale200() = shot("analytics-screen-fontscale-200") { screen(sampleAnalyticsState()) }

    private fun scrollDown() {
        composeRule.onRoot().performTouchInput {
            swipeUp(startY = bottom * 0.85f, endY = top + 20f, durationMillis = 600)
        }
        composeRule.waitForIdle()
    }
}
