package dev.rahulghag.buildlogic

import org.gradle.api.JavaVersion

/**
 * SDK levels and JVM target shared by every module.
 * Bumping one of these is a single-line change for the whole build.
 */
object AndroidConfig {
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 2
    const val TARGET_SDK = 37
    const val MIN_SDK = 26

    val JAVA_VERSION: JavaVersion = JavaVersion.VERSION_17
}
