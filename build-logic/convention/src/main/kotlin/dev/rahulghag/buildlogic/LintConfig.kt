package dev.rahulghag.buildlogic

import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Same lint rules for every Android module, read from config/lint/lint.xml when the project has one.
 *
 * Modules with a lint-baseline.xml record existing issues there; new issues fail the build.
 * Create or refresh one with ./gradlew :module:updateLintBaseline.
 * Both files are optional so a project adopting these conventions builds before it has either.
 */
internal fun Project.configureAndroidLint(lint: Lint) {
    lint.apply {
        rootProject.file("config/lint/lint.xml").takeIf { it.exists() }?.let { lintConfig = it }
        file("lint-baseline.xml").takeIf { it.exists() }?.let { baseline = it }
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
