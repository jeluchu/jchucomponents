plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.jeluchu.catalog.android"
    compileSdk {
        version =
            release(libs.versions.android.compile.sdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compile.minor.api.get().toInt()
            }
    }
    defaultConfig {
        applicationId = "com.jeluchu.jchucomponents.composecatalog"
        minSdk = libs.versions.sample.min.sdk.get().toInt()
        targetSdk = libs.versions.android.target.sdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":samples:compose"))
    implementation(libs.androidx.activity.activity.compose)
}
