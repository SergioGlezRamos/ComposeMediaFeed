plugins {
    alias(libs.plugins.composemediafeed.android.library)
}

android {
    namespace = "com.composemediafeed.core.testing"
}

dependencies {
    api(projects.core.data)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
