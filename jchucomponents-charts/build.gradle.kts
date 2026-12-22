plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform statistical charts (Apple-style bar chart, line and area chart, donut chart) with animated drawing, selection and a shared scale, for Android, iOS and JVM desktop."

kotlin {
    android {
        namespace = "com.jeluchu.jchucomponents.charts"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
        withSourcesJar(publish = true)
        withHostTest {}
    }

    iosArm64()
    iosSimulatorArm64()
    jvm()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        commonMain.dependencies {
            api(compose.runtime)
            api(compose.ui)
            implementation(compose.foundation)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }
    }
}

mavenPublishing {
    pom {
        name.set("JchuComponents Charts")
        description.set(project.description)
    }
}
