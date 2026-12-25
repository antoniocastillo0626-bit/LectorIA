plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.lectoria.app"
    compileSdk = 36
    defaultConfig { applicationId = "com.lectoria.gemma"; minSdk = 31; targetSdk = 35; versionCode = 1; versionName = "1.0"
        ndk { abiFilters += "arm64-v8a" } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies { implementation("com.google.ai.edge.litertlm:litertlm-android:latest.release") }
