plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.aitechupdate.app"
    // compileSdk 37.1 (Dec 6, 2026): okhttp-android 5.5.1 needs
    // API 37+, and androidx.compose.animation 1.13.0 needs 37.1.
    // targetSdk stays 36.
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        applicationId = "com.aitechupdate.app"
        minSdk = 26
        targetSdk = 36
        // Version parity with the Apple apps (Andrew's rule: same version on every platform).
        versionCode = 7
        versionName = "3.3.1"
    }

    // Play upload signing (Dec 6, 2026): credentials come from the
    // environment (AITECH_KEYSTORE, AITECH_KEYSTORE_PASSWORD,
    // AITECH_KEY_ALIAS, AITECH_KEY_PASSWORD) so no secret ever lives
    // in the repo. When they are absent, release builds stay unsigned.
    signingConfigs {
        create("release") {
            val ks = System.getenv("AITECH_KEYSTORE")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("AITECH_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("AITECH_KEY_ALIAS")
                keyPassword = System.getenv("AITECH_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (System.getenv("AITECH_KEYSTORE") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            ndk {
                debugSymbolLevel = "FULL"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.okhttp)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
}
