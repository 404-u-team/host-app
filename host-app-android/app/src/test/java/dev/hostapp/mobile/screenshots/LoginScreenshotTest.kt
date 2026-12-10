package dev.hostapp.mobile.screenshots

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.login.LoginContent
import dev.hostapp.mobile.feature.auth.ui.login.LoginUiState
import org.junit.Test

class LoginScreenshotTest : ScreenshotTestBase() {

    @Composable
    private fun Render(state: LoginUiState, snackbar: SnackbarHostState = SnackbarHostState()) {
        LoginContent(
            state = state,
            onLoginChange = {}, onPasswordChange = {}, onSubmit = {}, onOpenRegister = {}, onVerifyEmail = {},
            snackbarHostState = snackbar,
        )
    }

    @Test fun default() = shot("login-default") { Render(LoginUiState()) }

    @Test fun filled() = shot("login-filled") { Render(LoginUiState(login = "ivan", password = "secret-password-1")) }

    @Test fun fieldError() = shot("login-field-error") {
        Render(LoginUiState(loginError = "Введите логин", passwordError = "Введите пароль"))
    }

    @Test fun wrongPassword() = shot("login-wrong-password") {
        Render(
            LoginUiState(
                login = "ivan", password = "secret-password-1",
                banner = ErrorBanner("Неверный логин или пароль", correlationId = "7f3a9c2e"),
            ),
        )
    }

    @Test fun loading() = shot("login-loading") {
        Render(LoginUiState(login = "ivan", password = "secret-password-1", loading = true))
    }

    @Test fun noNetwork() = shot("login-no-network") {
        Render(
            LoginUiState(
                login = "ivan", password = "secret-password-1",
                banner = ErrorBanner(
                    title = "Нет связи с сервером",
                    text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
                ),
            ),
        )
    }

    @Test fun rateLimited() = shot("login-429") {
        Render(
            LoginUiState(
                login = "ivan", password = "secret-password-1", lockSecondsLeft = 899,
                banner = ErrorBanner("Слишком много попыток входа. Подождите, пока закончится таймер."),
            ),
        )
    }

    @Test fun emailNotVerified() = shot("login-email-not-verified") {
        Render(
            LoginUiState(
                login = "ivan@example.com", password = "secret-password-1", offerVerifyEmail = true,
                banner = ErrorBanner("Подтвердите email. Откройте регистрацию с теми же email и паролем для ввода или повторной отправки кода."),
            ),
        )
    }

    @Test fun longPassword() = shot("login-long-password") {
        Render(LoginUiState(login = "ivan", password = "very-long-secret-password-0123456789-abcdefghijklmnop"))
    }

    @Test fun sessionExpired() = shot("login-session-expired") {
        val snackbar = remember { SnackbarHostState() }
        LaunchedEffect(Unit) { snackbar.showSnackbar("Сессия истекла, войдите снова", duration = SnackbarDuration.Indefinite) }
        Render(LoginUiState(), snackbar)
    }
}
