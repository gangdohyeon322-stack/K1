plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.nvidiamobilechat"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.nvidiamobilechat"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
