plugins {
    id("bedrock.android.library")
    id("bedrock.android.compose")
    id("bedrock.android.hilt")
}

android {
    namespace = "com.govi.androidbedrock.core.sdui"
}

dependencies {
    implementation(project(":core:base"))
    implementation(project(":core:ui"))
    implementation(project(":core:navigation"))
    implementation(project(":core:firebase"))
}
