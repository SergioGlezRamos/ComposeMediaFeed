plugins {
    alias(libs.plugins.composemediafeed.android.feature)
}

android {
    namespace = "com.composemediafeed.feature.profile"
}

dependencies {
    implementation(projects.core.player)
}
