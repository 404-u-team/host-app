package dev.hostapp.mobile.screenshots

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.feature.auth.ui.register.RegisterContent
import dev.hostapp.mobile.feature.auth.ui.register.RegisterUiState
import dev.hostapp.mobile.feature.main.MainPlaceholderContent
import dev.hostapp.mobile.feature.session.SplashContent
import dev.hostapp.mobile.testutil.testUser
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Стресс по высоте при крупном шрифте: низкий экран 640 dp.
 * Для каждого состояния два кадра: как есть и после свайпа вверх (проверка, что содержимое прокручивается, а не обрезается).
 */
@Config(fontScale = 1.5f, qualifiers = "w411dp-h640dp-xxhdpi")
class FontScaleStressScreenshotTest : ScreenshotTestBase() {

    private fun scrollDown() {
        composeRule.onRoot().performTouchInput {
            swipeUp(startY = bottom * 0.85f, endY = top + 20f, durationMillis = 600)
        }
        composeRule.waitForIdle()
    }

    @Test fun registerFieldError() = shot("fs15-h640-register-field-error", afterLight = ::scrollDown, afterDark = ::scrollDown) {
        RegisterContent(
            state = RegisterUiState(
                name = "Иван", surname = "Петров", email = "ivan@host", password = "short", repeat = "other",
                emailError = "Неверный email", passwordError = "Минимум 12 символов", repeatError = "Пароли не совпадают",
                banner = ErrorBanner(title = "Что-то пошло не так", text = "Мы уже знаем об ошибке.", correlationId = "7f3a9c2e"),
            ),
            onNameChange = {}, onSurnameChange = {}, onEmailChange = {}, onPasswordChange = {}, onRepeatChange = {},
            onSubmit = {}, onOpenLogin = {},
        )
    }

    @Test fun splashError() = shot("fs15-h640-splash-error", afterLight = ::scrollDown, afterDark = ::scrollDown) {
        SplashContent(
            error = ErrorBanner(
                title = "Нет связи с сервером",
                text = "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.",
            ),
            onRetry = {}, onLogout = {},
        )
    }

    @Test fun main() = shot("fs15-h640-main-placeholder", afterLight = ::scrollDown, afterDark = ::scrollDown) {
        MainPlaceholderContent(user = testUser(roles = setOf(Role.EDITOR, Role.VIEWER)), onLogout = {})
    }
}
