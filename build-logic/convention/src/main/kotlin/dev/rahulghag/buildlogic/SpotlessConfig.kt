package dev.rahulghag.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * ktlint for Kotlin sources and build scripts, basic hygiene for XML.
 * Rules come from the root .editorconfig, so the IDE and the build agree on formatting.
 */
internal fun Project.configureSpotless() {
    pluginManager.apply("com.diffplug.spotless")
    val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion

    extensions.configure<SpotlessExtension> {
        // -Pspotless.ratchetFrom=origin/main only checks files changed since that ref, so a large
        // existing codebase can adopt formatting without one giant reformat commit.
        providers.gradleProperty("spotless.ratchetFrom").orNull?.let { ratchetFrom(it) }
        kotlin {
            target("src/**/*.kt")
            targetExclude("**/build/**")
            ktlint(ktlintVersion)
            trimTrailingWhitespace()
            endWithNewline()
        }
        kotlinGradle {
            target("*.gradle.kts")
            ktlint(ktlintVersion)
        }
        format("xml") {
            target("src/**/*.xml")
            targetExclude("**/build/**")
            trimTrailingWhitespace()
            endWithNewline()
        }
    }
}
