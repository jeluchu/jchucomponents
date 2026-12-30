plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform web view and web screen for Android (WebView) and iOS (WKWebView)."

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.jeluchu.jchucomponents.web"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
        // Packs the Compose resources (assets) into the AAR.
        androidResources.enable = true
        withSourcesJar(publish = true)
        withHostTest {}
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            // JchuFeatureState is part of the public API.
            api(project(":jchucomponents-ui"))
            // The destination of JchuWebRoute.
            api(project(":jchucomponents-navigation3"))
            api(compose.ui)
            implementation(compose.foundation)
            implementation(compose.components.resources)
            implementation(libs.compose.material3.expressive)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.core.ktx)
            implementation(libs.androidx.activity.activity.compose)
        }

        iosMain.dependencies {
            implementation(libs.jetbrains.navigationevent.compose)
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
    packageOfResClass = "com.jeluchu.jchucomponents.web.resources"
}

mavenPublishing {
    pom {
        name.set("JchuComponents Web")
        description.set(project.description)
    }
}
