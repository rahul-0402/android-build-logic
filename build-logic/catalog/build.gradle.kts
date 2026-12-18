// Publishes gradle/libs.versions.toml as a Gradle version catalog, so a consuming project can import the
// exact versions the convention plugins were built and tested against.
plugins {
    `version-catalog`
    `maven-publish`
}

catalog {
    versionCatalog {
        from(files("../../gradle/libs.versions.toml"))
    }
}

publishing {
    publications {
        create<MavenPublication>("catalog") {
            from(components["versionCatalog"])
        }
    }
}
