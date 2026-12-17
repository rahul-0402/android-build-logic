import com.android.build.api.dsl.ApplicationExtension
import dev.rahulghag.buildlogic.AndroidConfig
import dev.rahulghag.buildlogic.configureAndroidLint
import dev.rahulghag.buildlogic.configureCoverage
import dev.rahulghag.buildlogic.configureKotlinAndroid
import dev.rahulghag.buildlogic.configureSpotless
import dev.rahulghag.buildlogic.configureUnitTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        configureSpotless()
        configureUnitTests()
        configureCoverage(sourceVariant = "debug")
        // Root plugin aggregates; each module has to opt in to be analysed.
        pluginManager.apply("com.autonomousapps.dependency-analysis")

        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            configureAndroidLint(lint)
            defaultConfig.targetSdk = AndroidConfig.TARGET_SDK
            testOptions.animationsDisabled = true
        }
    }
}
