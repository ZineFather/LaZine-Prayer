plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.zine.prayer"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.zine.prayer"
        minSdk = 24
        targetSdk = 35
        versionCode = 46
        versionName = "5.2.5"
    }
    signingConfigs {
        create("lazineStable") {
            storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("lazineStable")
        }
    }
    flavorDimensions += "androidSupport"
    productFlavors {
        create("legacy") {
            dimension = "androidSupport"
            applicationIdSuffix = ".legacy"
            minSdk = 24
            manifestPlaceholders["appLabel"] = "LaZine Prayer • Android 7 Legacy"
        }
        create("modern") {
            dimension = "androidSupport"
            minSdk = 26
            manifestPlaceholders["appLabel"] = "LaZine Prayer"
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.work:work-runtime-ktx:2.10.5")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    testImplementation("junit:junit:4.13.2")
}