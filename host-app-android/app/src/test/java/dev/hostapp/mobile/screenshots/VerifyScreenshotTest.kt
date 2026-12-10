package dev.hostapp.mobile.screenshots

import androidx.compose.runtime.Composable
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailContent
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailUiState
import org.junit.Test

class VerifyScreenshotTest : ScreenshotTestBase() {

    @Composable
    private fun Render(state: VerifyEmailUiState) {
        VerifyEmailContent(state = state, onCodeChange = {}, onSubmit = {}, onResend = {}, onBack = {})
    }

    private val base = VerifyEmailUiState(email = "ivan@example.com")

    @Test fun default() = shot("verify-default") { Render(base) }

    @Test fun filled() = shot("verify-filled") { Render(base.copy(code = "123456")) }

    @Test fun fieldError() = shot("verify-field-error") { Render(base.copy(code = "123", codeError = "Введите 6 цифр")) }

    @Test fun wrongCode() = shot("verify-error") {
        Render(base.copy(code = "123456", banner = ErrorBanner("Неверный код подтверждения")))
    }

    @Test fun loading() = shot("verify-loading") { Render(base.copy(code = "123456", loading = true)) }

    @Test fun resendCooldown() = shot("verify-resend-cooldown") { Render(base.copy(resendCooldown = 42)) }
}
