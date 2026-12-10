plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform QR code and QR screen for Android and iOS."

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.jeluchu.jchucomponents.qrui"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
        // Packs the FileProvider paths (res/xml) and the Compose resources (assets) into the AAR.
        androidResources.enable = true
        withSourcesJar(publish = true)
        withHostTest {}
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            api(compose.ui)
            implementation(project(":jchucomponents-qr"))
            implementation(project(":jchucomponents-ui"))
            implementation(compose.foundation)
            implementation(compose.components.resources)
            implementation(libs.compose.material3.expressive)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.core.ktx)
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
    packageOfResClass = "com.jeluchu.jchucomponents.qrui.resources"
}

mavenPublishing {
    pom {
        name.set("JchuComponents QR UI")
        description.set(project.description)
    }
}
