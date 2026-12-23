plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.convention.android.compose)
    alias(libs.plugins.convention.android.screenshot)
    alias(libs.plugins.convention.publishing)
}

android {
    namespace = "dev.rahulghag.sample.greeting"
}

dependencies {
    // GreetingViewModel (a ViewModel exposing StateFlow) is part of this module's public API.
    api(libs.androidx.lifecycle.viewmodel)
    api(libs.kotlinx.coroutines.core)
    // Modifier is in the public composables' signatures. Versioned by the Compose BOM, so it also checks
    // that BOM-managed api dependencies get published with a version.
    api(libs.androidx.compose.ui)
    implementation(projects.sample.coreModel)
    implementation(libs.androidx.compose.material3)
}
