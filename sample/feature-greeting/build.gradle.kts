plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.compose)
}

android {
    namespace = "dev.rahulghag.sample.greeting"
}

dependencies {
    implementation(projects.sample.coreModel)
    implementation(libs.androidx.compose.material3)
}
