import com.android.build.api.artifact.ScopedArtifact
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.android.build.api.variant.ScopedArtifacts
import dev.rahulghag.buildlogic.abi.AbiCheckTask
import dev.rahulghag.buildlogic.abi.AbiDumpTask
import dev.rahulghag.buildlogic.library
import dev.rahulghag.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.register

/**
 * Binary compatibility check for an Android library's public API, in the `.api` dump format of the Kotlin
 * binary-compatibility-validator. Apply it alongside `convention.android.library`.
 *
 * The reference dump is `api/<module>.api`, committed and reviewed with the code. `apiCheck` (part of `check`)
 * fails when the compiled release classes no longer match it, additions included; `apiDump` rewrites it.
 *
 * Exists because neither the Kotlin Gradle plugin's `abiValidation` nor the standalone validator plugin sees
 * the classes of a module that uses AGP's built-in Kotlin: both read the Kotlin compilation's outputs, which
 * AGP doesn't populate. This reads the release variant's classes from the AGP artifacts API instead.
 */
class AndroidAbiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.withPlugin("com.android.library") {
            val tools = configurations.create("abiTools") {
                isCanBeConsumed = false
                isCanBeResolved = true
                description = "Runtime classpath of the ABI dump and check workers."
            }
            dependencies {
                add(tools.name, libs.library("kotlinx-binaryCompatibilityValidator"))
                add(tools.name, libs.library("kotlin-metadata-jvm"))
                add(tools.name, libs.library("asm-tree"))
            }

            // Named after the module, like the validator plugin's dumps; captured here because `name` inside a
            // task's configuration block is the task's name.
            val dumpFileName = "${project.name}.api"
            val referenceDump = layout.projectDirectory.file("api/$dumpFileName")

            val dump = tasks.register<AbiDumpTask>("apiBuild") {
                description = "Writes the public ABI of the release classes to build/abi."
                toolClasspath.from(tools)
                dumpFile.set(layout.buildDirectory.file("abi/$dumpFileName"))
            }

            extensions.configure<LibraryAndroidComponentsExtension> {
                onVariants(selector().withBuildType("release")) { variant ->
                    variant.artifacts
                        .forScope(ScopedArtifacts.Scope.PROJECT)
                        .use(dump)
                        .toGet(ScopedArtifact.CLASSES, AbiDumpTask::classJars, AbiDumpTask::classDirs)
                }
            }

            val projectPath = path
            val check = tasks.register<AbiCheckTask>("apiCheck") {
                group = "verification"
                description = "Fails if the public ABI differs from api/$dumpFileName. Run apiDump to accept a change."
                toolClasspath.from(tools)
                reference.set(referenceDump)
                actual.set(dump.flatMap { it.dumpFile })
                dumpTaskPath.set("$projectPath:apiDump")
            }

            tasks.register<Copy>("apiDump") {
                group = "verification"
                description = "Writes the current public ABI to api/$dumpFileName."
                from(dump.flatMap { it.dumpFile })
                into(referenceDump.asFile.parentFile)
            }

            tasks.named("check") { dependsOn(check) }
        }
    }
}
