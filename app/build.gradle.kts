import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("androidx.navigation.safeargs.kotlin") version "2.7.7"
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
    id("org.sonarqube") version "6.0.1.5171"
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")

}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(FileInputStream(localPropertiesFile))
    }
}

android {
    ndkVersion =  "26.1.10909125"
    namespace = "com.vitalflow.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vitalflow.app"
        minSdk = 31
        targetSdk = 35
        versionCode = 15
        versionName = "1.1.10"
        multiDexEnabled= true

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }


    signingConfigs {
        create("release") {
            // Signing configuration for release builds
            // These should be provided via environment variables or local.properties in a real project
            storeFile = file("release-key.jks")
            storePassword = System.getenv("SIGNING_STORE_PASSWORD") ?: ""
            keyAlias = System.getenv("SIGNING_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD") ?: ""
        }
    }

    // --- Build Types ---
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs += "-opt-in=kotlin.RequiresOptIn"
    }


    // --- Product Flavors for Environments ---
    flavorDimensions += "environment"

    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            versionName = "1.1.10"
            buildConfigField("String", "LOG_LEVEL", "\"BODY\"")
            val devKey = localProperties.getProperty("API_KEY_DEV") ?: ""
            buildConfigField("String", "API_KEY", "\"$devKey\"")
        }

        create("qa") {
            dimension = "environment"
            applicationIdSuffix = ".qa"
            versionNameSuffix = "-qa"
            versionName = "1.1.10"
            buildConfigField("String", "LOG_LEVEL", "\"BODY\"")
            val prodKey = localProperties.getProperty("API_KEY_PROD") ?: ""
            buildConfigField("String", "API_KEY", "\"$prodKey\"")
        }

        create("prod") {
            dimension = "environment"
            versionName = "1.1.10"
            buildConfigField("String", "LOG_LEVEL", "\"HEADERS\"")
            val prodKey = localProperties.getProperty("API_KEY_PROD") ?: ""
            buildConfigField("String", "API_KEY", "\"$prodKey\"")
            // HEADERS
        }
    }

} // End of android block

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.animation)
    implementation(libs.androidx.media3.common.ktx)
    implementation(libs.androidx.material3.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.lifecycle.livedata.ktx)
    implementation(libs.androidx.fragment.ktx)

    // Retrofit for network calls
    implementation (libs.retrofit)
    implementation (libs.squareup.converter.gson)
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")


    implementation(libs.dagger.hilt.android) // ADD THIS (Uses version from TOML)
    kapt(libs.dagger.hilt.compiler)
    kapt("androidx.hilt:hilt-compiler:1.2.0") // Check compatibility
    implementation("androidx.hilt:hilt-navigation-fragment:1.2.0") // Check compatibility


    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    implementation("com.github.bumptech.glide:okhttp3-integration:4.15.1") {
        exclude(group = "glide-parent")
    }
    // DataStore
    implementation (libs.androidx.datastore.preferences)

    // ExoPlayer / Media3 (You have both, prefer Media3 if possible)

    implementation ("androidx.media3:media3-exoplayer:1.1.0")
    implementation ("androidx.media3:media3-exoplayer-dash:1.1.0")
    implementation ("androidx.media3:media3-ui:1.1.0")

    // Kotlin Coroutines
    implementation (libs.kotlinx.coroutines.android)
    implementation ("androidx.viewpager2:viewpager2:1.0.0")

    // MediaPipe
    implementation("com.google.mediapipe:tasks-vision:0.10.29")


    // CameraX
    implementation ("androidx.camera:camera-camera2:1.5.2") //  latest stable
    implementation ("androidx.camera:camera-lifecycle:1.5.2")
    implementation ("androidx.camera:camera-video:1.5.2")
    implementation ("androidx.camera:camera-view:1.5.2")

    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:33.13.0"))
    // Firebase Analytics
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")



    implementation ("com.github.PhilJay:MPAndroidChart:v3.1.0")


    implementation ("androidx.room:room-runtime:2.7.0")
    kapt ("androidx.room:room-compiler:2.7.0") // For Kotlin
    implementation ("androidx.room:room-ktx:2.7.0") // For Coroutines

    implementation("com.google.zxing:core:3.5.3") // qr code

    implementation("com.google.android.flexbox:flexbox:3.0.0")


    // Unit tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.mockk:mockk:1.13.5")

// Android instrumentation tests
    androidTestImplementation("androidx.test:core:1.5.0")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-idling-resource:3.5.1")
    androidTestImplementation("androidx.fragment:fragment-testing:1.7.0")

// Hilt testing
    androidTestImplementation("com.google.dagger:hilt-android-testing:2.50")
    kaptAndroidTest("com.google.dagger:hilt-android-compiler:2.50")

// Mock server & network
    testImplementation("com.squareup.okhttp3:mockwebserver:4.11.0")
    androidTestImplementation("com.squareup.okhttp3:mockwebserver:4.11.0")

// Room testing
    testImplementation("androidx.room:room-testing:2.7.0")

// UI Automator
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.2.0")

// Optional: Robolectric
    testImplementation("org.robolectric:robolectric:4.11.1")


}


kapt {
    correctErrorTypes = true
}

sonarqube {
    properties {
        property("sonar.projectKey", "VitalFlow-Android")
        property("sonar.projectName", "VitalFlow-Android")
    }
}

