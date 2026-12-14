plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Kotlin Multiplatform QR encoding and decoding, plus a Compose QR code and QR screen, for Android, iOS, macOS and JVM desktop, and a QR and barcode camera scanner for Android and iOS."

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.jeluchu.jchucomponents.qr"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
        withSourcesJar(publish = true)
        withHostTest {}
        // Packs the FileProvider paths (res/xml) and the Compose resources (assets) into the AAR.
        androidResources.enable = true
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
            implementation(project(":jchucomponents-ui"))
            // The destination of JchuScanRoute.
            api(project(":jchucomponents-navigation3"))
            implementation(compose.foundation)
            implementation(compose.components.resources)
            implementation(libs.compose.material3.expressive)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.core.ktx)
            implementation(libs.androidx.activity.activity.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
            implementation(libs.androidx.camera.mlkit.vision)
            implementation(libs.com.google.mlkit.barcode.scanning)
        }

        all {
            if (name.startsWith("ios")) {
                languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.jeluchu.jchucomponents.qr.resources"
}

mavenPublishing {
    pom {
        name.set("JchuComponents QR")
        description.set(project.description)
    }
}
