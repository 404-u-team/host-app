package dev.hostapp.mobile.screenshots

import androidx.compose.runtime.Composable
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordContent
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordUiState
import org.junit.Test

class PasswordScreenshotTest : ScreenshotTestBase() {

    @Composable
    private fun Render(state: ChangePasswordUiState) {
        ChangePasswordContent(
            state = state,
            onCurrentChange = {}, onNewChange = {}, onRepeatChange = {}, onSubmit = {}, onLogout = {},
        )
    }

    private val filled = ChangePasswordUiState(
        current = "temp-password-1", new = "brand-new-password-1", repeat = "brand-new-password-1",
    )

    @Test fun default() = shot("change-password-default") { Render(ChangePasswordUiState()) }

    @Test fun fieldError() = shot("change-password-error") {
        Render(
            filled.copy(
                new = "short", repeat = "other",
                currentError = "Неверный текущий пароль", newError = "Минимум 12 символов", repeatError = "Пароли не совпадают",
            ),
        )
    }

    @Test fun loading() = shot("change-password-loading") { Render(filled.copy(loading = true)) }

    @Test fun noNetwork() = shot("change-password-no-network") {
        Render(
            filled.copy(
                banner = ErrorBanner(
                    title = "Нет связи с сервером",
                    text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
                ),
            ),
        )
    }
}
