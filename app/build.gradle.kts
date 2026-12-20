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
        versionName = "1.0.0-dev"
    }

    buildFeatures {
        buildConfig = true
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
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.navigation)
    implementation(projects.feature.auth)
    implementation(projects.feature.camera)
    implementation(projects.feature.comments)
    implementation(projects.feature.creator)
    implementation(projects.feature.feed)
    implementation(projects.feature.friends)
    implementation(projects.feature.inbox)
    implementation(projects.feature.profile)
    implementation(projects.feature.settings)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.material.icons.extended)
}
