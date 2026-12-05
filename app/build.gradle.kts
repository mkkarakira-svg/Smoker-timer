plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "com.smokertimer.app"; compileSdk = 35
 defaultConfig { applicationId = "com.smokertimer.mypace.v130"; minSdk = 26; targetSdk = 35; versionCode = 121; versionName = "1.3.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
