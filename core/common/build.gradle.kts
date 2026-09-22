plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.wetter.ski.core.common"
    compileSdk = 37
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.bundles.unit.test)
}
