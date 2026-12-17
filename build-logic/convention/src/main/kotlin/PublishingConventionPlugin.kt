import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Makes a library module publishable to Maven Central with sources and javadoc jars.
 *
 * Coordinates and POM details come from gradle.properties, the format the maven-publish plugin reads:
 * GROUP / VERSION_NAME / POM_URL / POM_LICENSE_* / POM_DEVELOPER_* / POM_SCM_* at the root,
 * POM_ARTIFACT_ID / POM_NAME / POM_DESCRIPTION in each module.
 *
 * Works for Android libraries (release variant) and Kotlin/JVM modules; the plugin detects which.
 */
class PublishingConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.vanniktech.maven.publish")

        extensions.configure<MavenPublishBaseExtension> {
            // Uploads land in the Central Portal as a staged deployment; releasing it is a manual click.
            publishToMavenCentral(automaticRelease = false)

            // Signing keys only exist in the release workflow's secrets. Without them,
            // publishToMavenLocal still works, so the setup can be verified on any machine and in CI.
            if (providers.gradleProperty("signingInMemoryKey").isPresent) {
                signAllPublications()
            }
        }
    }
}
