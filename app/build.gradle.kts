plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt)
    kotlin("kapt")
}

android {
    namespace = "com.cycleway.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.cycleway.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.4" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared"))

    // Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)

    // Maps
    implementation(libs.osmdroid.android)

    // Location
    implementation(libs.play.services.location)

    // Wearable
    implementation(libs.play.services.wearable)
    implementation(libs.horologist.datalayer)

    // DataStore
    implementation(libs.datastore.preferences)

    // HTTP (weather)
    implementation(libs.okhttp)

    // Hilt DI
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // JSON
    implementation(libs.kotlinx.serialization.json)

    // Test
    testImplementation(libs.junit)
}
