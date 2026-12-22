import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.jetbrains.dokka)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("jchucomponents.publish")
}

version = libs.versions.jchucomponents.get()
description = "Compose Multiplatform statistical charts (Apple-style bar chart, line and area chart, rounded donut and pie charts, activity rings) with animated drawing, selection and a shared scale, for Android, iOS, JVM desktop and the web (Wasm)."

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

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            // Compose's skiko binary does not load under Node and browser tests need Chrome. The maths the tests
            // cover is common code that the JVM and iOS tests already run.
            testTask { enabled = false }
        }
    }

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

// charts is a library and has no Compose UI tests for Wasm, so it declares no executable binary; skip the check that asks for one.
tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach { enabled = false }
