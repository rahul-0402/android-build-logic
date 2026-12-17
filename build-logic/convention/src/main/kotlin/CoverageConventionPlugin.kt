import dev.rahulghag.buildlogic.COVERAGE_VARIANT
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Applied on the root project. Merges every module's coverage into one report and enforces a minimum.
 * Modules are added with `kover(projects.xyz)` in the root build file.
 *
 * Composables and previews are excluded: they're verified by screenshot/UI tests, not unit tests,
 * and counting them would push teams to write meaningless tests just to move the number.
 */
class CoverageConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        check(this == rootProject) { "convention.coverage is meant for the root project only" }
        pluginManager.apply("org.jetbrains.kotlinx.kover")

        extensions.configure<KoverProjectExtension> {
            currentProject {
                createVariant(COVERAGE_VARIANT) {}
            }
            reports {
                filters {
                    excludes {
                        annotatedBy(
                            "androidx.compose.runtime.Composable",
                            "androidx.compose.ui.tooling.preview.Preview",
                        )
                        classes(
                            "*ComposableSingletons*",
                            "*.BuildConfig",
                            "*Activity",
                            "*Activity\$*",
                        )
                    }
                }
                variant(COVERAGE_VARIANT) {
                    verify {
                        rule("Minimum line coverage") {
                            minBound(providers.gradleProperty("coverage.minLines").map(String::toInt).orElse(80))
                        }
                    }
                }
            }
        }
    }
}
