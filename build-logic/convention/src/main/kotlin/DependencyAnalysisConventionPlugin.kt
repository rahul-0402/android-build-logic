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

        // -PdependencyAnalysis.severity=warn (or in gradle.properties) reports issues without failing,
        // which is how an existing project adopts the check before its dependency graph is clean.
        val severity = providers.gradleProperty("dependencyAnalysis.severity").getOrElse("fail")
        require(severity in setOf("fail", "warn")) { "dependencyAnalysis.severity must be fail or warn, was $severity" }

        extensions.configure<DependencyAnalysisExtension> {
            // Libraries that ship as one family. Declaring material3 is enough to get compose ui/foundation/runtime;
            // without bundles the plugin would ask every module to list each artifact separately.
            structure {
                bundle("compose") { include("^androidx\\.compose\\..*") }
                bundle("activity") { includeGroup("androidx.activity") }
                bundle("lifecycle") { includeGroup("androidx.lifecycle") }
                bundle("junit") { include("^org\\.junit\\..*") }
                bundle("roborazzi") { includeGroup("io.github.takahirom.roborazzi") }
                bundle("robolectric") { includeGroup("org.robolectric") }
            }
            issues {
                all {
                    // Listed one by one rather than onAny: onAny also wins over a more specific handler,
                    // which would make the module-structure exception below impossible.
                    onUsedTransitiveDependencies { severity(severity) }
                    onIncorrectConfiguration { severity(severity) }
                    onCompileOnly { severity(severity) }
                    onRuntimeOnly { severity(severity) }
                    onUnusedAnnotationProcessors { severity(severity) }
                    onRedundantPlugins { severity(severity) }
                    // "This Android module could be JVM" is right for a module that's still empty, e.g. one
                    // just created with scripts/new-module. Keep it visible without blocking the build.
                    onModuleStructure { severity("warn") }
                    // Compose tooling is needed for @Preview in the IDE even though no code references it at compile time.
                    onUnusedDependencies {
                        severity(severity)
                        exclude("androidx.compose.ui:ui-tooling", "androidx.compose.ui:ui-tooling-preview")
                        // Added to every module by the test convention so they're there when a test needs them.
                        exclude(
                            "org.junit.jupiter:junit-jupiter",
                            "app.cash.turbine:turbine",
                            "org.jetbrains.kotlinx:kotlinx-coroutines-test",
                        )
                        // Added by the screenshot convention; a module uses either the rule-based or the lambda API.
                        exclude(
                            "io.github.takahirom.roborazzi:roborazzi",
                            "io.github.takahirom.roborazzi:roborazzi-compose",
                            "androidx.compose.ui:ui-test-junit4",
                            "androidx.compose.ui:ui-test-manifest",
                        )
                    }
                }
            }
        }
    }
}
