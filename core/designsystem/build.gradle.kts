plugins {
    alias(libs.plugins.composemediafeed.android.library)
    alias(libs.plugins.composemediafeed.android.compose)
}

android {
    namespace = "com.composemediafeed.core.designsystem"
}

dependencies {
    implementation(libs.androidx.compose.material.icons.extended)
}
