plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.wetter.ski.core.consent"
    compileSdk = 37
    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }
    testOptions { unitTests.isReturnDefaultValues = true } // android.util.Log in unit tests
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    api(projects.core.host)

    implementation(libs.usercentrics.ui)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.core)

    testImplementation(libs.bundles.unit.test)
}
