plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "pe.yauyos33.tv.player"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(project(":core:data"))
    api(libs.media3.exoplayer)
    api(libs.media3.session)
    api(libs.media3.ui)
    implementation(libs.media3.exoplayer.hls)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
}
