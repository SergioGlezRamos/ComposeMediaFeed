plugins {
    alias(libs.plugins.composemediafeed.android.feature)
}

android {
    namespace = "com.composemediafeed.feature.creator"
}

dependencies {
    implementation(projects.core.player)
}
