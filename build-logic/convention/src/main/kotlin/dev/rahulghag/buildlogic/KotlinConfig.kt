package dev.rahulghag.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal fun Project.configureKotlinAndroid(android: CommonExtension) {
    android.apply {
        compileSdk = AndroidConfig.COMPILE_SDK
        compileSdkMinor = AndroidConfig.COMPILE_SDK_MINOR
        defaultConfig.minSdk = AndroidConfig.MIN_SDK
        compileOptions.sourceCompatibility = AndroidConfig.JAVA_VERSION
        compileOptions.targetCompatibility = AndroidConfig.JAVA_VERSION
    }
    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions.applySharedOptions(this@configureKotlinAndroid)
    }
}

internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = AndroidConfig.JAVA_VERSION
        targetCompatibility = AndroidConfig.JAVA_VERSION
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions.applySharedOptions(this@configureKotlinJvm)
    }
}

private fun KotlinJvmCompilerOptions.applySharedOptions(project: Project) {
    jvmTarget.set(JvmTarget.fromTarget(AndroidConfig.JAVA_VERSION.toString()))
    // Opt-in with -PwarningsAsErrors=true so local builds stay fast to iterate on, CI stays strict.
    allWarningsAsErrors.set(
        project.providers.gradleProperty("warningsAsErrors").map(String::toBoolean).orElse(false),
    )
}
