plugins {
    alias(libs.plugins.jetbrains.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    android {
        namespace = "com.jeluchu.jchucomponents.smoke"
        compileSdk {
            version =
                release(libs.versions.android.compile.sdk.get().toInt()) {
                    minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
                }
        }
        minSdk = libs.versions.android.min.sdk.get().toInt()
    }

    iosArm64()
    iosSimulatorArm64()
    macosArm64()

    sourceSets {
        val jchuComponentsVersion = libs.versions.jchucomponents.get()

        commonMain.dependencies {
            implementation(
                "io.github.jeluchu:jchucomponents-foundation:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-network:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-prefs:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-supabase:$jchuComponentsVersion"
            )
        }

        androidMain.dependencies {
            implementation(
                "io.github.jeluchu:jchucomponents-room:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-pay:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-qr:$jchuComponentsVersion"
            )
        }

        iosSimulatorArm64Main.dependencies {
            implementation(
                "io.github.jeluchu:jchucomponents-room:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-pay:$jchuComponentsVersion"
            )
            implementation(
                "io.github.jeluchu:jchucomponents-qr:$jchuComponentsVersion"
            )
        }
    }
}
