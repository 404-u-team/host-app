package dev.hostapp.mobile.feature.placeholder

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xxhdpi")
class PlaceholderScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun placeholderLight() {
        composeRule.setContent {
            PearlTheme(darkTheme = false) {
                PlaceholderScreen()
            }
        }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/placeholder-light.png")
    }

    @Test
    fun placeholderDark() {
        composeRule.setContent {
            PearlTheme(darkTheme = true) {
                PlaceholderScreen()
            }
        }
        composeRule.onRoot().captureRoboImage("src/test/screenshots/placeholder-dark.png")
    }
}
