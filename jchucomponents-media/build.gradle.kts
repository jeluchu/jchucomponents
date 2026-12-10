plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform video and audio player for Android (Media3) and iOS (AVPlayer)."

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.jeluchu.jchucomponents.media"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
        withSourcesJar(publish = true)
        withHostTest {}
        // Without it the Compose resources (the player icons) are left out of the AAR and the player crashes.
        androidResources.enable = true
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            // JchuFeatureState is part of the public API.
            api(project(":jchucomponents-ui"))
            implementation(compose.ui)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(libs.compose.material3.expressive)
            implementation(compose.materialIconsExtended)
            implementation(compose.components.resources)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.core.ktx)
            implementation(libs.androidx.activity.activity.compose)
            // HLS, DASH and Smooth Streaming: without these modules Media3 only plays plain files.
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.exoplayer.hls)
            implementation(libs.androidx.media3.exoplayer.dash)
            implementation(libs.androidx.media3.exoplayer.smoothstreaming)
            implementation(libs.androidx.media3.ui)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        all {
            if (name.startsWith("ios")) {
                languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.jeluchu.jchucomponents.media.resources"
}

mavenPublishing {
    pom {
        name.set("JchuComponents Media")
        description.set(project.description)
    }
}
