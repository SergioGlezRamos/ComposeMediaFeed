plugins {
    alias(libs.plugins.composemediafeed.android.library)
    alias(libs.plugins.composemediafeed.android.compose)
}

android {
    namespace = "com.composemediafeed.core.player"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.designsystem)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.coil.compose)
}
