package dev.hostapp.mobile.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * База скриншот-тестов: Robolectric NATIVE, экран 411x891 dp, createComposeRule v2.
 * [shot] снимает один и тот же экран в светлой и тёмной теме: `<name>-light.png` и `<name>-dark.png`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
abstract class ScreenshotTestBase {

    @get:Rule
    val composeRule = createComposeRule()

    /** [window] = true для диалогов: они живут в отдельном окне, поэтому снимаем весь экран. */
    /**
     * [afterLight] и [afterDark] вызываются после снимка соответствующей темы: можно прокрутить экран
     * и снять второй кадр `<name>-scrolled-<theme>.png`.
     */
    protected fun shot(
        name: String,
        window: Boolean = false,
        beforeLight: (() -> Unit)? = null,
        afterLight: (() -> Unit)? = null,
        afterDark: (() -> Unit)? = null,
        content: @Composable () -> Unit,
    ) {
        var dark by mutableStateOf(false)
        composeRule.setContent { PearlTheme(darkTheme = dark) { content() } }
        if (beforeLight != null) {
            beforeLight()
        }
        composeRule.waitForIdle()
        capture("$name-light", window)
        if (afterLight != null) {
            afterLight()
            capture("$name-scrolled-light", window)
        }
        dark = true
        composeRule.waitForIdle()
        capture("$name-dark", window)
        if (afterDark != null) {
            afterDark()
            capture("$name-scrolled-dark", window)
        }
    }

    private fun capture(name: String, window: Boolean) {
        val path = "src/test/screenshots/$name.png"
        if (window) captureScreenRoboImage(path) else composeRule.onRoot().captureRoboImage(path)
    }
}
