package dev.hostapp.mobile.screenshots

import androidx.compose.runtime.Composable
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.register.RegisterContent
import dev.hostapp.mobile.feature.auth.ui.register.RegisterUiState
import org.junit.Test

class RegisterScreenshotTest : ScreenshotTestBase() {

    @Composable
    private fun Render(state: RegisterUiState) {
        RegisterContent(
            state = state,
            onNameChange = {}, onSurnameChange = {}, onEmailChange = {}, onPasswordChange = {}, onRepeatChange = {},
            onSubmit = {}, onOpenLogin = {},
        )
    }

    private val filled = RegisterUiState(
        name = "Иван", surname = "Петров", email = "ivan@example.com",
        password = "long-password-1", repeat = "long-password-1",
    )

    @Test fun default() = shot("register-default") { Render(RegisterUiState()) }

    @Test fun fieldError() = shot("register-field-error") {
        Render(
            filled.copy(
                email = "ivan@host", password = "short", repeat = "other",
                emailError = "Неверный email", passwordError = "Минимум 12 символов", repeatError = "Пароли не совпадают",
            ),
        )
    }

    @Test fun emailTaken() = shot("register-email-taken") {
        Render(filled.copy(emailError = "Пользователь с таким email уже зарегистрирован"))
    }

    @Test fun loading() = shot("register-loading") { Render(filled.copy(loading = true)) }

    @Test fun serverError() = shot("register-server-error") {
        Render(filled.copy(banner = ErrorBanner(title = "Что-то пошло не так", text = "Мы уже знаем об ошибке.", correlationId = "7f3a9c2e")))
    }
}
