plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.apollo)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    id("com.google.gms.google-services") // Modul 7
}

android {
    namespace = "com.kharismastudio.campusconnect"
    compileSdk = 35 // Disesuaikan dengan Modul 1-9

    defaultConfig {
        applicationId = "com.kharismastudio.campusconnect"
        minSdk = 29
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

        isCoreLibraryDesugaringEnabled = true //Modul 10
    }
    kotlinOptions {
        jvmTarget = "11" // Disamakan dengan compileOptions
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Modul 1 & 2: Core, Compose & Shared KMP
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Modul 4: Hilt Dependency Injection
    implementation(libs.hilt.android)
    //implementation(libs.core.ktx)
    ksp(libs.hilt.compiler)
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Modul 5: REST API (Retrofit & OkHttp) & GraphQL (Apollo)
    implementation(libs.apollo.runtime)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Modul 6: Room Local Database (Offline-First)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Modul 7: Firebase & Image Loading (Coil)
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // MODUL 9
        // CameraX
        implementation("androidx.camera:camera-core:1.4.0")
        implementation("androidx.camera:camera-camera2:1.4.0")
        implementation("androidx.camera:camera-lifecycle:1.4.0")
        implementation("androidx.camera:camera-view:1.4.0")
        implementation("com.google.guava:guava:33.3.1-android")

        // ML Kit Barcode Scanning
        implementation("com.google.mlkit:barcode-scanning:17.3.0")
        // Google Play Services Location
        implementation("com.google.android.gms:play-services-location:21.3.0")
        // Biometric
        implementation("androidx.biometric:biometric:1.2.0-alpha05")
        // FragmentActivity untuk integrasi BiometricPrompt
        implementation("androidx.fragment:fragment-ktx:1.8.5")
        implementation( "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0" )

    //Modul 10
        coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.3")
        // Wearable Data Layer (ponsel ke jam tangan)
        implementation("com.google.android.gms:play-services-wearable:19.0.0")
        // Task.await() untuk Google Play Services
        // (sudah ditambahkan pada Pertemuan 9; jangan diduplikasi)
        implementation( "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0" )
        // Klien MQTT (Eclipse Paho)
        implementation( "org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5" )
}

apollo {
    service("service") {
        packageName.set("com.kharismastudio.campusconnect.graphql")
    }
}
