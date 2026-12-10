plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mc88.applock88"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mc88.applock88"
        minSdk = 26
        targetSdk = 35
        versionCode = 20000
        versionName = "2.0.0"
    }

    signingConfigs {
        create("applock") {
            storeFile = file(System.getenv("KEYSTORE_FILE") ?: "missing.p12")
            storeType = "pkcs12"
            storePassword = System.getenv("KEY_PASSWORD")?.trim()
            keyAlias = "applock88"
            keyPassword = System.getenv("KEY_PASSWORD")?.trim()
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("applock")
            isMinifyEnabled = false
        }
    }

    lint {
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
