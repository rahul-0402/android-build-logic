package dev.rahulghag.buildlogic

import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Name of the Kover variant every module contributes to; the root merges them into one report. */
internal const val COVERAGE_VARIANT = "coverage"

/**
 * Unit-test coverage with Kover. Android modules contribute their debug variant, JVM modules their
 * only variant, so `./gradlew koverHtmlReportCoverage` on the root covers the whole project.
 */
internal fun Project.configureCoverage(sourceVariant: String) {
    pluginManager.apply("org.jetbrains.kotlinx.kover")
    extensions.configure<KoverProjectExtension> {
        currentProject {
            createVariant(COVERAGE_VARIANT) {
                add(sourceVariant)
            }
        }
    }
}
