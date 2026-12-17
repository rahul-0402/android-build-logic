import com.diffplug.gradle.spotless.SpotlessExtension
import dev.rahulghag.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Applied once, on the root project. Formats the files that don't belong to any module:
 * root build scripts and the build-logic sources themselves.
 * Modules get formatting from their own convention plugins.
 */
class SpotlessConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        check(this == rootProject) { "convention.spotless is meant for the root project only" }
        pluginManager.apply("com.diffplug.spotless")
        val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion

        extensions.configure<SpotlessExtension> {
            kotlin {
                target("build-logic/**/src/**/*.kt")
                targetExclude("**/build/**")
                ktlint(ktlintVersion)
                trimTrailingWhitespace()
                endWithNewline()
            }
            kotlinGradle {
                target("*.gradle.kts", "build-logic/**/*.gradle.kts")
                targetExclude("**/build/**")
                ktlint(ktlintVersion)
            }
        }
    }
}
