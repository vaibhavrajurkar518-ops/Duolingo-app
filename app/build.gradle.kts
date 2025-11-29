// This is the build.gradle.kts file for the application module.
// It applies plugins and defines all the project dependencies.

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
    alias(libs.plugins.google.gms.google.services)
}

// Android configuration block
android {
    namespace = "com.cscorner.duolingo2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cscorner.duolingo2"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
}

// Dependencies for the project.
dependencies {
    // AndroidX libraries
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // ZXing for QR scanning (Updated version)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Material Design Components (You had a correct one already)
    implementation("com.google.android.material:material:1.12.0")

    // RecyclerView (You had a correct one already)
    implementation("androidx.recyclerview:recyclerview:1.3.1")

    // Google Maps & Location services
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth:22.3.1")

    // Google Sign-In (Correct and updated version)
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // Firebase Cloud Messaging
    implementation(libs.firebase.messaging)

    // Preference API
    implementation(libs.preference)

    implementation ("com.google.mlkit:text-recognition:16.0.0")
    // Image Slider
    implementation("com.github.denzcoskun:Imageslideshow:0.1.2")

    // Glide (for loading images like Google profile photo - updated)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
