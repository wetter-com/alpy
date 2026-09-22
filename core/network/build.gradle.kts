import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

// API credentials come from local.properties (developer machine) or environment variables (CI).
// They are never committed. See README.md.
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
            "\"${secret("matlocq.baseUrl", "MATLOCQ_BASE_URL", "https://qa.api.wttr.io/web-app/v2/")}\"",
        )
        buildConfigField("String", "MATLOCQ_TOKEN", "\"${secret("matlocq.token", "MATLOCQ_TOKEN")}\"")
        buildConfigField("String", "MATLOCQ_APP_ID", "\"${secret("matlocq.appId", "MATLOCQ_APP_ID")}\"")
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
