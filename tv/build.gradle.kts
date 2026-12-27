plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.aitechupdate.tv"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        // Same applicationId as phone and Wear OS so all form factors share
        // one Google Play listing, with a distinct versionCode range.
        applicationId = "com.aitechupdate.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 2_000_008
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
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.tv.material)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
