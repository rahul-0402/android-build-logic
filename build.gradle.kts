// Plugins are declared once here so every module shares the same classloader.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.spotless) apply false
    alias(libs.plugins.dependency.analysis) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.convention.spotless)
    alias(libs.plugins.convention.dependency.analysis)
    alias(libs.plugins.convention.coverage)
}

// Modules whose unit-test coverage goes into the merged report.
dependencies {
    kover(projects.sample.app)
    kover(projects.sample.featureGreeting)
    kover(projects.sample.coreModel)
}
