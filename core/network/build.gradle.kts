import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

// API credentials of the ski app (Snowthority) from local.properties or CI environment variables; never committed.
// These are the ski app's own credentials: the wetter.com apps' keys (matlocq.*) are deliberately not read.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun secret(propertyKey: String, envKey: String, default: String = ""): String =
    localProperties.getProperty(propertyKey)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envKey)?.takeIf { it.isNotBlank() }
        ?: default

android {
    namespace = "com.wetter.ski.core.network"
    compileSdk = 37
    defaultConfig {
        minSdk = 26
        buildConfigField(
            "String",
            "MATLOCQ_BASE_URL",
            "\"${secret(
                "snowthority.matlocq.baseUrl",
                "SNOWTHORITY_MATLOCQ_BASE_URL",
                "https://qa.api.wttr.io/web-app/v2/"
            )}\"",
        )
        buildConfigField(
            "String",
            "MATLOCQ_TOKEN",
            "\"${secret("snowthority.matlocq.token", "SNOWTHORITY_MATLOCQ_TOKEN")}\""
        )
        buildConfigField(
            "String",
            "MATLOCQ_APP_ID",
            "\"${secret("snowthority.matlocq.appId", "SNOWTHORITY_MATLOCQ_APP_ID")}\""
        )
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.host)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.koin.core)
    api(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    api(libs.okhttp)
    implementation(libs.okhttp.logging)

    testImplementation(libs.bundles.unit.test)
    testImplementation(libs.okhttp.mockwebserver)
}
