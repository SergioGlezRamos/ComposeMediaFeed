plugins {
    alias(libs.plugins.composemediafeed.android.feature)
}

android {
    namespace = "com.composemediafeed.feature.feed"
}

dependencies {
    implementation(projects.core.player)
}
