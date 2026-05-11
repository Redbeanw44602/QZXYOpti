plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "io.github.redbeanw44602.qzxyopti"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "io.github.redbeanw44602.qzxyopti"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    compileOnly(libs.xposed.api)
}