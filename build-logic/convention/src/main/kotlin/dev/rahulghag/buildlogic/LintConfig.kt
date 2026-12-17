package dev.rahulghag.buildlogic

import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Same lint rules for every Android module, read from config/lint/lint.xml.
 *
 * Each module keeps its own lint-baseline.xml: existing issues are recorded once,
 * new issues fail the build. Regenerate with ./gradlew :module:updateLintBaseline.
 */
internal fun Project.configureAndroidLint(lint: Lint) {
    lint.apply {
        lintConfig = rootProject.file("config/lint/lint.xml")
        baseline = file("lint-baseline.xml")
        abortOnError = true
        warningsAsErrors = false
        checkReleaseBuilds = true
        checkDependencies = false
        // SARIF is what GitHub code scanning reads, so findings show up inline on PRs.
        sarifReport = true
        htmlReport = true
        xmlReport = false
    }
}
