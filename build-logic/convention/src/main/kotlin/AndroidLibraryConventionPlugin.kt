import com.android.build.api.dsl.LibraryExtension
import dev.rahulghag.buildlogic.configureAndroidLint
import dev.rahulghag.buildlogic.configureCoverage
import dev.rahulghag.buildlogic.configureKotlinAndroid
import dev.rahulghag.buildlogic.configureSpotless
import dev.rahulghag.buildlogic.configureUnitTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        configureSpotless()
        configureUnitTests()
        configureCoverage(sourceVariant = "debug")
        // Root plugin aggregates; each module has to opt in to be analysed.
        pluginManager.apply("com.autonomousapps.dependency-analysis")

        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            configureAndroidLint(lint)
            testOptions.animationsDisabled = true
            // ":feature-greeting" -> "feature_greeting_" so resources can't collide across modules.
            resourcePrefix = path.split(":").drop(1).joinToString("_").replace('-', '_').lowercase() + "_"
        }
    }
}
