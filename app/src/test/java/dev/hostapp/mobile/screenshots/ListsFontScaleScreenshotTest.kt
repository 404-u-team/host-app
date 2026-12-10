package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.feature.main.MainTab
import dev.hostapp.mobile.feature.main.MainTabsScreen
import dev.hostapp.mobile.feature.main.sampleRequestsState
import dev.hostapp.mobile.feature.main.sampleServersState
import org.junit.Test
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp-xxhdpi", fontScale = 1.5f)
class ListsFontScaleScreenshotTest : ScreenshotTestBase() {
    private val user = UserProfile(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"), "Иван", "Петров", "ivan@example.com", setOf(Role.EDITOR), active = true, mustChangePassword = false)

    @Test
    fun requests() = shot("requests-list-fontscale") {
        MainTabsScreen(user = user, onLogout = {}, initialTab = MainTab.REQUESTS, requestsState = sampleRequestsState(user), serversState = sampleServersState())
    }

    @Test
    fun servers() = shot("servers-list-fontscale") {
        MainTabsScreen(user = user, onLogout = {}, initialTab = MainTab.SERVERS, requestsState = sampleRequestsState(user), serversState = sampleServersState())
    }
}
