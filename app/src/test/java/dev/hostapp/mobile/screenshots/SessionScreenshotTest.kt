package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.main.MainPlaceholderContent
import dev.hostapp.mobile.feature.session.SplashContent
import dev.hostapp.mobile.testutil.testUser
import org.junit.Test

class SessionScreenshotTest : ScreenshotTestBase() {

    @Test fun splashLoading() = shot("splash-loading") {
        SplashContent(error = null, onRetry = {}, onLogout = {})
    }

    @Test fun splashError() = shot("splash-error") {
        SplashContent(
            error = ErrorBanner(
                title = "Нет связи с сервером",
                text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
            ),
            onRetry = {}, onLogout = {},
        )
    }

    @Test fun main() = shot("main-placeholder") {
        MainPlaceholderContent(user = testUser(roles = setOf(Role.EDITOR, Role.VIEWER)), onLogout = {})
    }

    @Test fun logoutDialog() = shot("logout-dialog", window = true) {
        MainPlaceholderContent(user = testUser(), onLogout = {}, initialDialogVisible = true, dialogAsOverlay = true)
    }
}
