// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Top-level build file where you can add configuration options common to all sub-projects/modules.
//plugins {
//    // Plugin bawaan Modul 1 & 2 (Android, Kotlin, Compose, Multiplatform)
//    alias(libs.plugins.android.application) apply false
//    //alias(libs.plugins.android.library) apply false
//    alias(libs.plugins.kotlin.android) apply false
//    alias(libs.plugins.kotlin.multiplatform) apply false
//    alias(libs.plugins.kotlin.compose) apply false
//    alias(libs.plugins.compose.multiplatform) apply false
//
//    // Plugin Modul 4 & 5 (Hilt, KSP, Apollo GraphQL)
//    alias(libs.plugins.hilt) apply false
//    alias(libs.plugins.ksp) apply false
//    alias(libs.plugins.apollo) apply false
//
//    // Potongan murni Modul 7 (Langkah 1f)
//    id("com.google.gms.google-services") version "4.4.2" apply false
//}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.apollo) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false

    // Modul 7
    id("com.google.gms.google-services") version "4.4.2" apply false
}


