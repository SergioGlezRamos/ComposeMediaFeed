plugins {
    alias(libs.plugins.composemediafeed.android.library)
    alias(libs.plugins.composemediafeed.hilt)
}

android {
    namespace = "com.composemediafeed.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.database)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
