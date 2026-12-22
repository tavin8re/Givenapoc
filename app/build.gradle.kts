plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.givenapoc.ljsjgs"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.givenapoc.ljsjgs"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
}
