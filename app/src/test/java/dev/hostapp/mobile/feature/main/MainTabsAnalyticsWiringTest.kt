package dev.hostapp.mobile.feature.main

import android.app.Application
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsForbiddenState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsRefreshErrorState
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsState
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.UUID

/** Связка вкладки «Аналитика» с каркасом: загрузка по открытию, 403 и snackbar обновления. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class MainTabsAnalyticsWiringTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val user = UserProfile(
        id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        name = "Иван",
        surname = "Петров",
        login = "ivan@example.com",
        roles = setOf(Role.ADMIN),
        active = true,
        mustChangePassword = false,
    )

    private fun setScreen(
        analyticsState: AnalyticsUiState = sampleAnalyticsState(),
        onAnalyticsOpened: () -> Unit = {},
        onAnalyticsRefresh: () -> Unit = {},
    ) {
        composeRule.setContent {
            PearlTheme {
                MainTabsScreen(
                    user = user,
                    onLogout = {},
                    requestsState = sampleRequestsState(user),
                    serversState = sampleServersState(),
                    analyticsState = analyticsState,
                    onAnalyticsOpened = onAnalyticsOpened,
                    onAnalyticsRefresh = onAnalyticsRefresh,
                )
            }
        }
    }

    @Test
    fun `до открытия вкладки аналитика не грузится`() {
        var opened = 0
        setScreen(onAnalyticsOpened = { opened++ })
        composeRule.waitForIdle()
        assertEquals(0, opened)
    }

    @Test
    fun `открытие вкладки запускает загрузку один раз за переход`() {
        var opened = 0
        setScreen(onAnalyticsOpened = { opened++ })
        composeRule.onNodeWithText("Аналитика").performClick()
        composeRule.waitForIdle()
        assertEquals(1, opened)
        composeRule.onNodeWithText("Заявки").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Аналитика").performClick()
        composeRule.waitForIdle()
        assertEquals(2, opened)
    }

    @Test
    fun `экран 403 ведёт обратно в заявки`() {
        var opened = 0
        setScreen(
            analyticsState = sampleAnalyticsForbiddenState(),
            onAnalyticsOpened = { opened++ },
        )
        composeRule.onNodeWithText("Аналитика").performClick()
        composeRule.onNodeWithText("Недостаточно прав").assertExists()
        composeRule.onNodeWithText("К заявкам").performClick()
        composeRule.waitForIdle()
        // Вернулись на вкладку заявок: заголовок экрана и её сегменты на месте.
        composeRule.onAllNodesWithText("Заявки").assertCountEquals(2)
        assertEquals(1, opened)
    }

    @Test
    fun `ошибка обновления показывается snackbar с повтором`() {
        var refreshCalls = 0
        var errorShown = 0
        composeRule.setContent {
            PearlTheme {
                MainTabsScreen(
                    user = user,
                    onLogout = {},
                    requestsState = sampleRequestsState(user),
                    serversState = sampleServersState(),
                    initialTab = MainTab.ANALYTICS,
                    analyticsState = sampleAnalyticsRefreshErrorState(),
                    onAnalyticsRefresh = { refreshCalls++ },
                    onAnalyticsRefreshErrorShown = { errorShown++ },
                )
            }
        }
        composeRule.onNodeWithText("Не удалось обновить · данные на 10:38").assertExists()
        composeRule.onNodeWithText("Повторить").performClick()
        assertEquals(1, refreshCalls)
        assertEquals(1, errorShown)
    }
}
