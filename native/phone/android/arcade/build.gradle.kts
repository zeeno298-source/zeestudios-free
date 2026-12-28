plugins { id("com.android.application") }
android {
 namespace = "com.zeestudios.arcade"
 compileSdk = 36
 defaultConfig { applicationId = "com.zeestudios.arcade"; minSdk = 26; targetSdk = 36; versionCode = 2; versionName = "0.7" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 sourceSets.getByName("main").assets.srcDir("../../shared")
}
