import com.autonomousapps.DependencyAnalysisExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Applied on the root project. Adds `./gradlew buildHealth`, which reports dependencies that are
 * unused, declared with the wrong configuration (implementation vs api), or used without being declared.
 */
class DependencyAnalysisConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        check(this == rootProject) { "convention.dependency.analysis is meant for the root project only" }
        pluginManager.apply("com.autonomousapps.dependency-analysis")

        extensions.configure<DependencyAnalysisExtension> {
            // Libraries that ship as one family. Declaring material3 is enough to get compose ui/foundation/runtime;
            // without bundles the plugin would ask every module to list each artifact separately.
            structure {
                bundle("compose") { include("^androidx\\.compose\\..*") }
                bundle("activity") { includeGroup("androidx.activity") }
            }
            issues {
                all {
                    onAny { severity("fail") }
                    // Compose tooling is needed for @Preview in the IDE even though no code references it at compile time.
                    onUnusedDependencies {
                        exclude("androidx.compose.ui:ui-tooling", "androidx.compose.ui:ui-tooling-preview")
                    }
                }
            }
        }
    }
}
