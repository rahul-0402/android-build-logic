plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.compose)
    alias(libs.plugins.convention.android.abi)
}

android {
    namespace = "consumer.ui"
}

dependencies {
    api(projects.core)
    implementation(libs.androidx.compose.material3)
}
