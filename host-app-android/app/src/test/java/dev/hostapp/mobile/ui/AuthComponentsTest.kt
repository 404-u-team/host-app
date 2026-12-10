package dev.hostapp.mobile.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.hostapp.mobile.core.ui.components.PearlPromptLink
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.auth.ui.login.RATE_LIMIT_ANNOUNCEMENT_TAG
import dev.hostapp.mobile.feature.auth.ui.login.RATE_LIMIT_VISIBLE_TAG
import dev.hostapp.mobile.feature.auth.ui.login.RateLimitBanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class AuthComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `IME Done в поле пароля запускает вход`() {
        var submitted = 0
        composeRule.setContent {
            PearlTheme {
                PearlTextField(value = "secret", onValueChange = {}, label = "Пароль", isPassword = true, onImeAction = { submitted++ })
            }
        }
        composeRule.onNodeWithText("Пароль").performImeAction()
        assertEquals(1, submitted)
    }

    @Test
    fun `ссылка нажимается, а текст-подсказка рядом нет`() {
        var clicks = 0
        composeRule.setContent {
            PearlTheme {
                PearlPromptLink(prompt = "Нет аккаунта?", link = "Зарегистрироваться", onClick = { clicks++ })
            }
        }
        composeRule.onNodeWithText("Нет аккаунта?").performClick()
        assertEquals(0, clicks)
        composeRule.onNodeWithText("Зарегистрироваться").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun `ссылка и подсказка выровнены по левому краю`() {
        composeRule.setContent {
            PearlTheme {
                PearlPromptLink(prompt = "Нет аккаунта?", link = "Зарегистрироваться", onClick = {})
            }
        }
        val prompt = composeRule.onNodeWithText("Нет аккаунта?").fetchSemanticsNode().boundsInRoot
        assertEquals(0f, prompt.left, 1f)
    }

    @Test
    fun `Показать меняет текст и описание на Скрыть`() {
        composeRule.setContent {
            PearlTheme { PearlTextField(value = "secret", onValueChange = {}, label = "Пароль", isPassword = true) }
        }
        composeRule.onNodeWithText("Показать").performClick()
        composeRule.onNodeWithText("Скрыть").assertExists()
        val node = composeRule.onNodeWithText("Скрыть").fetchSemanticsNode()
        val descriptions = node.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }
        assertTrue(descriptions.contains("Скрыть пароль"))
    }

    @Test
    fun `плашка 429 показывает таймер, видимый текст без liveRegion, объявление polite с минутами`() {
        var seconds by mutableStateOf(899)
        composeRule.setContent {
            PearlTheme { RateLimitBanner(banner = ErrorBanner(""), secondsLeft = seconds) }
        }
        val visible = composeRule.onNodeWithTag(RATE_LIMIT_VISIBLE_TAG).fetchSemanticsNode()
        assertFalse(visible.config.contains(SemanticsProperties.LiveRegion))
        val announcement = composeRule.onNodeWithTag(RATE_LIMIT_ANNOUNCEMENT_TAG).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, announcement.config[SemanticsProperties.LiveRegion])
        assertEquals(listOf("Слишком много попыток. Повторить можно через 15 минут"), announcement.config[SemanticsProperties.ContentDescription])
        seconds = 850
        composeRule.waitForIdle()
        val later = composeRule.onNodeWithTag(RATE_LIMIT_ANNOUNCEMENT_TAG).fetchSemanticsNode()
        assertEquals(listOf("Слишком много попыток. Повторить можно через 15 минут"), later.config[SemanticsProperties.ContentDescription])
        seconds = 840
        composeRule.waitForIdle()
        val next = composeRule.onNodeWithTag(RATE_LIMIT_ANNOUNCEMENT_TAG).fetchSemanticsNode()
        assertEquals(listOf("Слишком много попыток. Повторить можно через 14 минут"), next.config[SemanticsProperties.ContentDescription])
    }
}
