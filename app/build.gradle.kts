plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "com.smokertimer.app"; compileSdk = 35
 defaultConfig { applicationId = "com.smokertimer.dashboard.v2"; minSdk = 26; targetSdk = 35; versionCode = 200; versionName = "2.0.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
