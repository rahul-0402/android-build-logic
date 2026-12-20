import com.android.build.api.dsl.CommonExtension
import dev.rahulghag.buildlogic.library
import dev.rahulghag.buildlogic.libs
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * Roborazzi screenshot tests on Robolectric, run as plain unit tests on the JVM.
 * Apply it alongside `convention.android.compose`.
 *
 * Golden images live in `src/test/screenshots` so they're reviewed in the same diff as the code.
 * `./gradlew recordRoborazziDebug` writes them, `verifyRoborazziDebug` fails on any pixel change.
 * A plain `test` run renders every screenshot but doesn't compare, so `build` stays independent of the goldens.
 */
class AndroidScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("io.github.takahirom.roborazzi")

        listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
            pluginManager.withPlugin(androidPlugin) {
                extensions.configure<CommonExtension>("android") {
                    // Robolectric needs the merged resources (themes, strings, drawables) to inflate anything.
                    testOptions.unitTests.isIncludeAndroidResources = true
                }
            }
        }

        extensions.configure<RoborazziExtension> {
            outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
        }

        tasks.withType<Test>().configureEach {
            // NATIVE graphics draws with real Skia instead of no-op shadows, which is what makes the pixels meaningful.
            systemProperty("robolectric.graphicsMode", "NATIVE")
            // Hardware rendering draws elevation shadows; without it every card and sheet looks flat.
            systemProperty("robolectric.pixelCopyRenderMode", "hardware")
            // captureRoboImage("button.png") then lands in outputDir instead of the module root.
            systemProperty("roborazzi.record.filePathStrategy", "relativePathFromRoborazziContextOutputDirectory")
        }

        dependencies {
            add("testImplementation", libs.library("junit4"))
            add("testRuntimeOnly", libs.library("junit-vintage-engine"))
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("roborazzi"))
            add("testImplementation", libs.library("roborazzi-compose"))
            add("testImplementation", libs.library("androidx-compose-ui-test-junit4"))
            // Registers the empty ComponentActivity that compose test rules launch.
            add("debugRuntimeOnly", libs.library("androidx-compose-ui-test-manifest"))
        }
    }
}
