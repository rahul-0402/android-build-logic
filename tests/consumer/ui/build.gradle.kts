plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.compose)
}

android {
    namespace = "consumer.ui"
}

dependencies {
    api(projects.core)
    implementation(libs.androidx.compose.material3)
}
