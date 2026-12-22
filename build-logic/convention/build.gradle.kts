plugins {
    `kotlin-dsl`
    `maven-publish`
}

// group and version come from build-logic/gradle.properties (JitPack overrides them on release builds).

// The Android, Kotlin and tooling plugins stay compileOnly: a consuming project picks their versions
// (declared `apply false` in its root build), so these conventions never force an AGP upgrade on anyone.
dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
    compileOnly(libs.dependencyAnalysis.gradlePlugin)
    compileOnly(libs.kover.gradlePlugin)
    compileOnly(libs.mavenPublish.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
    // Only the ABI workers touch these; at runtime they come from each project's own isolated classpath.
    compileOnly(libs.kotlinx.binaryCompatibilityValidator)
    compileOnly(libs.javaDiffUtils)
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = libs.plugins.convention.android.application.get().pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.convention.android.library.get().pluginId
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = libs.plugins.convention.android.compose.get().pluginId
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidScreenshot") {
            id = libs.plugins.convention.android.screenshot.get().pluginId
            implementationClass = "AndroidScreenshotConventionPlugin"
        }
        register("androidAbi") {
            id = libs.plugins.convention.android.abi.get().pluginId
            implementationClass = "AndroidAbiConventionPlugin"
        }
        register("spotless") {
            id = libs.plugins.convention.spotless.get().pluginId
            implementationClass = "SpotlessConventionPlugin"
        }
        register("dependencyAnalysis") {
            id = libs.plugins.convention.dependency.analysis.get().pluginId
            implementationClass = "DependencyAnalysisConventionPlugin"
        }
        register("coverage") {
            id = libs.plugins.convention.coverage.get().pluginId
            implementationClass = "CoverageConventionPlugin"
        }
        register("publishing") {
            id = libs.plugins.convention.publishing.get().pluginId
            implementationClass = "PublishingConventionPlugin"
        }
        register("jvmLibrary") {
            id = libs.plugins.convention.jvm.library.get().pluginId
            implementationClass = "JvmLibraryConventionPlugin"
        }
    }
}
