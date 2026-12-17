plugins {
    `kotlin-dsl`
}

group = "dev.rahulghag.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)
    compileOnly(libs.dependencyAnalysis.gradlePlugin)
    compileOnly(libs.kover.gradlePlugin)
    compileOnly(libs.mavenPublish.gradlePlugin)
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
