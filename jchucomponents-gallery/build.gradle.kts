plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinx.serialization)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform gallery and full screen image and video viewer for Android and iOS."

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "com.jeluchu.jchucomponents.gallery"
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
            api(project(":jchucomponents-navigation3"))
            api(libs.org.jetbrains.kotlinx.kotlinx.serialization.json)
            implementation(project(":jchucomponents-ui"))
            implementation(project(":jchucomponents-media"))
            implementation(project(":jchucomponents-network"))
            implementation(compose.foundation)
            implementation(compose.materialIconsExtended)
            implementation(compose.components.resources)
            implementation(libs.compose.material3.expressive)
            implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.core.ktx)
            implementation(libs.androidx.activity.activity.compose)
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
    packageOfResClass = "com.jeluchu.jchucomponents.gallery.resources"
}

mavenPublishing {
    pom {
        name.set("JchuComponents Gallery")
        description.set(project.description)
    }
}
