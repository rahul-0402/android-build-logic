import com.vanniktech.maven.publish.MavenPublishBaseExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.attributes.Usage
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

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

        publishResolvedVersions()
    }
}

/**
 * Dependencies versioned by a BOM (Compose, OkHttp) are declared without a version, so by default they're
 * published without one too. The convention adds the Compose BOM as `implementation`, which puts it only in the
 * runtime variant: an `api` dependency on a Compose artifact then reaches consumers' compile classpath with no
 * version at all. Publishing the versions this build actually resolved fixes both the POM and Gradle metadata.
 */
private fun Project.publishResolvedVersions() {
    extensions.configure<PublishingExtension> {
        // Publications are created after evaluation, when every plugin in the module is applied.
        publications.withType<MavenPublication>().configureEach {
            val android = pluginManager.hasPlugin("com.android.library")
            val compileClasspath = if (android) "releaseCompileClasspath" else "compileClasspath"
            val runtimeClasspath = if (android) "releaseRuntimeClasspath" else "runtimeClasspath"
            versionMapping {
                usage(Usage.JAVA_API) { fromResolutionOf(compileClasspath) }
                usage(Usage.JAVA_RUNTIME) { fromResolutionOf(runtimeClasspath) }
            }
        }
    }
}
