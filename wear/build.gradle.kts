plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.aitechupdate.wear"
    compileSdk = 37
    compileSdkMinor = 1

    val ciBuildNumber = System.getenv("PROJECT_BUILD_NUMBER")?.toIntOrNull()
        ?: System.getenv("BUILD_NUMBER")?.toIntOrNull()
        ?: 0

    defaultConfig {
        // Same applicationId as the phone app so Wear OS distributes under the
        // same Google Play listing, with a distinct versionCode range.
        // Auto-increments on every Codemagic build via PROJECT_BUILD_NUMBER.
        applicationId = "com.aitechupdate.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1_000_009 + ciBuildNumber
        versionName = "3.4"
    }

    val releaseKeystorePath = System.getenv("AITECH_KEYSTORE")
        ?: System.getenv("CM_KEYSTORE_PATH")
    val releaseKeystorePassword = System.getenv("AITECH_KEYSTORE_PASSWORD")
        ?: System.getenv("CM_KEYSTORE_PASSWORD")
    val releaseKeyAlias = System.getenv("AITECH_KEY_ALIAS")
        ?: System.getenv("CM_KEY_ALIAS")
    val releaseKeyPassword = System.getenv("AITECH_KEY_PASSWORD")
        ?: System.getenv("CM_KEY_PASSWORD")

    signingConfigs {
        create("release") {
            if (!releaseKeystorePath.isNullOrBlank()) {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (!releaseKeystorePath.isNullOrBlank()) {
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
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Wear Compose Material 3 replaces mobile Material libraries — do not mix.
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.compose.material3)
    implementation(libs.androidx.wear.compose.navigation)
}
