plugins {
    alias(libs.plugins.composemediafeed.android.library)
    alias(libs.plugins.composemediafeed.hilt)
    alias(libs.plugins.room3)
}

android {
    namespace = "com.composemediafeed.core.database"
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.bundled)
    ksp(libs.androidx.room3.compiler)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
