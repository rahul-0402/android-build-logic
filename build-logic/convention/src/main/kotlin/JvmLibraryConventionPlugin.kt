import dev.rahulghag.buildlogic.configureKotlinJvm
import dev.rahulghag.buildlogic.configureSpotless
import dev.rahulghag.buildlogic.library
import dev.rahulghag.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Pure Kotlin module with no Android dependency — models, domain logic, utilities. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        configureSpotless()
        // Root plugin aggregates; each module has to opt in to be analysed.
        pluginManager.apply("com.autonomousapps.dependency-analysis")
        configureKotlinJvm()

        dependencies {
            add("testImplementation", libs.library("junit4"))
        }
    }
}
