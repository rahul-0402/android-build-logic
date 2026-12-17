import com.android.build.api.dsl.CommonExtension
import dev.rahulghag.buildlogic.library
import dev.rahulghag.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

/**
 * Turns on Compose for an Android application or library module.
 * Apply it alongside `convention.android.application` or `convention.android.library`.
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
            pluginManager.withPlugin(androidPlugin) {
                extensions.configure<CommonExtension>("android") {
                    buildFeatures.compose = true
                }
            }
        }

        dependencies {
            val bom = platform(libs.library("androidx-compose-bom"))
            add("implementation", bom)
            add("androidTestImplementation", bom)
            add("implementation", libs.library("androidx-compose-ui-tooling-preview"))
            add("debugImplementation", libs.library("androidx-compose-ui-tooling"))
        }

        extensions.configure<ComposeCompilerGradlePluginExtension> {
            // ./gradlew assembleRelease -PcomposeReports=true writes stability reports to build/compose
            val reportsEnabled = providers.gradleProperty("composeReports").map(String::toBoolean).orElse(false)
            reportsDestination.set(
                reportsEnabled.flatMap { enabled ->
                    if (enabled) layout.buildDirectory.dir("compose/reports") else providers.provider { null }
                },
            )
            metricsDestination.set(
                reportsEnabled.flatMap { enabled ->
                    if (enabled) layout.buildDirectory.dir("compose/metrics") else providers.provider { null }
                },
            )
        }
    }
}
