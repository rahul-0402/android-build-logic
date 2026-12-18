// A stand-alone project that uses the *published* convention plugins and catalog, exactly the way
// another repository would. CI publishes build-logic to Maven Local, then builds this.
pluginManagement {
    val conventionPlugins = providers.gradleProperty("buildLogic.plugins")
        .getOrElse("dev.rahulghag.buildlogic:convention:1.0.0-SNAPSHOT")
    repositories {
        mavenLocal()
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id.startsWith("convention.")) useModule(conventionPlugins)
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(
                providers.gradleProperty(
                    "buildLogic.catalog",
                ).getOrElse("dev.rahulghag.buildlogic:catalog:1.0.0-SNAPSHOT"),
            )
        }
    }
}

rootProject.name = "consumer"
include(":core", ":ui")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
