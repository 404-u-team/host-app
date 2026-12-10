package dev.hostapp.mobile.screenshots

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.login.LoginContent
import dev.hostapp.mobile.feature.auth.ui.login.LoginUiState
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordContent
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordUiState
import dev.hostapp.mobile.feature.auth.ui.register.RegisterContent
import dev.hostapp.mobile.feature.auth.ui.register.RegisterUiState
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailContent
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailUiState
import dev.hostapp.mobile.feature.main.MainPlaceholderContent
import dev.hostapp.mobile.feature.session.SplashContent
import dev.hostapp.mobile.testutil.testUser
import org.junit.Test
import org.robolectric.annotation.Config

/** Крупный шрифт 1.5: обычное состояние и ошибка поля каждого экрана, плюс 429 для входа. */
@Config(fontScale = 1.5f)
class FontScaleScreenshotTest : ScreenshotTestBase() {

    // Заставка
    @Test fun splashLoading() = shot("fs15-splash-loading") {
        SplashContent(error = null, onRetry = {}, onLogout = {})
    }

    @Test fun splashError() = shot("fs15-splash-error") {
        SplashContent(error = NO_NETWORK, onRetry = {}, onLogout = {})
    }

    // Вход
    @Test fun loginDefault() = shot("fs15-login-default") { Login() }

    @Test fun loginFieldError() = shot("fs15-login-field-error") {
        Login(LoginUiState(loginError = "Введите логин", passwordError = "Введите пароль"))
    }

    @Test fun login429() = shot("fs15-login-429") {
        Login(
            LoginUiState(
                login = "ivan", password = "secret-password-1", lockSecondsLeft = 899,
                banner = ErrorBanner("Слишком много попыток входа. Подождите, пока закончится таймер."),
            ),
        )
    }

    @Test fun loginLongPassword() = shot("fs15-login-long-password") {
        Login(LoginUiState(login = "ivan", password = "very-long-secret-password-0123456789-abcdefghijklmnop"))
    }

    // Регистрация
    private val registerFilled = RegisterUiState(
        name = "Иван", surname = "Петров", email = "ivan@example.com",
        password = "long-password-1", repeat = "long-password-1",
    )

    @Test fun registerDefault() = shot("fs15-register-default") { Register() }

    @Test fun registerFieldError() = shot("fs15-register-field-error") {
        Register(
            registerFilled.copy(
                email = "ivan@host", password = "short", repeat = "other",
                emailError = "Неверный email", passwordError = "Минимум 12 символов", repeatError = "Пароли не совпадают",
            ),
        )
    }

    // Подтверждение email
    private val verifyBase = VerifyEmailUiState(email = "ivan@example.com")

    @Test fun verifyDefault() = shot("fs15-verify-default") { Verify() }

    @Test fun verifyFieldError() = shot("fs15-verify-field-error") {
        Verify(verifyBase.copy(code = "123", codeError = "Введите 6 цифр"))
    }

    // Смена пароля
    private val passwordFilled = ChangePasswordUiState(
        current = "temp-password-1", new = "brand-new-password-1", repeat = "brand-new-password-1",
    )

    @Test fun passwordDefault() = shot("fs15-change-password-default") { Password() }

    @Test fun passwordFieldError() = shot("fs15-change-password-error") {
        Password(
            passwordFilled.copy(
                new = "short", repeat = "other",
                currentError = "Неверный текущий пароль", newError = "Минимум 12 символов", repeatError = "Пароли не совпадают",
            ),
        )
    }

    // Главный экран
    @Test fun main() = shot("fs15-main-placeholder") {
        MainPlaceholderContent(user = testUser(roles = setOf(Role.EDITOR, Role.VIEWER)), onLogout = {})
    }

    @Test fun logoutDialog() = shot("fs15-logout-dialog", window = true) {
        MainPlaceholderContent(user = testUser(), onLogout = {}, initialDialogVisible = true, dialogAsOverlay = true)
    }

    @androidx.compose.runtime.Composable
    private fun Login(state: LoginUiState = LoginUiState()) {
        LoginContent(
            state = state,
            onLoginChange = {}, onPasswordChange = {}, onSubmit = {}, onOpenRegister = {}, onVerifyEmail = {},
        )
    }

    @androidx.compose.runtime.Composable
    private fun Register(state: RegisterUiState = RegisterUiState()) {
        RegisterContent(
            state = state,
            onNameChange = {}, onSurnameChange = {}, onEmailChange = {}, onPasswordChange = {}, onRepeatChange = {},
            onSubmit = {}, onOpenLogin = {},
        )
    }

    @androidx.compose.runtime.Composable
    private fun Verify(state: VerifyEmailUiState = verifyBase) {
        VerifyEmailContent(state = state, onCodeChange = {}, onSubmit = {}, onResend = {}, onBack = {})
    }

    @androidx.compose.runtime.Composable
    private fun Password(state: ChangePasswordUiState = ChangePasswordUiState()) {
        ChangePasswordContent(
            state = state,
            onCurrentChange = {}, onNewChange = {}, onRepeatChange = {}, onSubmit = {}, onLogout = {},
        )
    }

    private companion object {
        val NO_NETWORK = ErrorBanner(
            title = "Нет связи с сервером",
            text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
        )
    }
}
