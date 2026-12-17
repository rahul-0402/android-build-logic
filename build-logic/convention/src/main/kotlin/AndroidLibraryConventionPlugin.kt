import com.android.build.api.dsl.LibraryExtension
import dev.rahulghag.buildlogic.configureAndroidLint
import dev.rahulghag.buildlogic.configureKotlinAndroid
import dev.rahulghag.buildlogic.configureSpotless
import dev.rahulghag.buildlogic.library
import dev.rahulghag.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        configureSpotless()
        // Root plugin aggregates; each module has to opt in to be analysed.
        pluginManager.apply("com.autonomousapps.dependency-analysis")

        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            configureAndroidLint(lint)
            testOptions.animationsDisabled = true
            // ":feature-greeting" -> "feature_greeting_" so resources can't collide across modules.
            resourcePrefix = path.split(":").drop(1).joinToString("_").replace('-', '_').lowercase() + "_"
        }

        dependencies {
            add("testImplementation", libs.library("junit4"))
        }
    }
}
