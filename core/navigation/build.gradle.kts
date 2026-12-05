plugins {
    alias(libs.plugins.composemediafeed.android.library)
    alias(libs.plugins.composemediafeed.android.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.composemediafeed.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
}
