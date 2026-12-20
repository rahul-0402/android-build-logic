package dev.rahulghag.sample.greeting

import androidx.compose.material3.MaterialTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziComposeOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.fontScale
import com.github.takahirom.roborazzi.size
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
class GreetingScreenScreenshotTest {
    @Test
    fun greeting() = capture("greeting", GreetingUiState(name = "Rahul", message = "Good morning, Rahul"))

    @Test
    fun error() = capture("greeting_error", GreetingUiState(name = "", error = "Enter a name"))

    @Test
    fun largeFont() = capture(
        "greeting_font_1.5",
        GreetingUiState(name = "Rahul", message = "Good morning, Rahul"),
        fontScale = 1.5f,
    )

    private fun capture(name: String, state: GreetingUiState, fontScale: Float = 1f) {
        captureRoboImage(
            filePath = "$name.png",
            roborazziComposeOptions = RoborazziComposeOptions {
                size(widthDp = 360, heightDp = 640)
                fontScale(fontScale)
            },
        ) {
            MaterialTheme { GreetingScreen(state = state, onIntent = {}) }
        }
    }
}
