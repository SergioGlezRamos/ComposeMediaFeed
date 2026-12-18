plugins {
    alias(libs.plugins.composemediafeed.android.feature)
}

android {
    namespace = "com.composemediafeed.feature.camera"
}

dependencies {
    implementation(projects.core.player)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.compose)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.video)
}
