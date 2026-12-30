plugins { id("com.android.application") }
android {
    namespace = "com.zeestudios.studio"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.zeestudios.studio"
        minSdk = 35
        targetSdk = 36
        versionCode = 4
        versionName = "0.9-auto-test"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("main") {
        assets.srcDir("../../shared")
        res.srcDir("../arcade/src/main/res")
    }
}
