pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-build-logic"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":sample:app")
include(":sample:feature-greeting")
include(":sample:core-model")
