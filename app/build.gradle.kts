plugins {
    alias(libs.plugins.composemediafeed.android.application)
    alias(libs.plugins.composemediafeed.android.compose)
    alias(libs.plugins.composemediafeed.hilt)
}

android {
    namespace = "com.composemediafeed"

    defaultConfig {
        applicationId = "com.composemediafeed"
        versionCode = 1
        versionName = "0.1.0-dev"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.core.designsystem)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
}
