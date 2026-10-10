import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// The ski app's own consent, billing and legal settings from local.properties or CI environment variables
// (never committed; see local.properties.example). Empty until Snowthority is registered.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun setting(propertyKey: String, envKey: String): String =
    localProperties.getProperty(propertyKey)?.takeIf { it.isNotBlank() } ?: System.getenv(envKey).orEmpty()

android {
    namespace = "com.wetter.ski.demo"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.wetter.ski.demo"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        fun field(name: String, key: String) =
            buildConfigField("String", name, "\"${setting("snowthority.$key", "SNOWTHORITY_" + name)}\"")
        field("UC_SETTINGS_ID", "usercentrics.settingsId")
        field("UC_SETTINGS_ID_NON_DE", "usercentrics.settingsIdNonGermany")
        field("UC_SETTINGS_ID_PREMIUM", "usercentrics.settingsIdPremium")
        // comma-separated Usercentrics template IDs per purpose; empty = match the services by name
        field("UC_MAP_SERVICES", "usercentrics.templateIds.mapServices")
        field("UC_ANALYTICS", "usercentrics.templateIds.analytics")
        // template IDs that do not count for pay or okay (wetter.com: Remote Config pur.services_ignore_list)
        field("UC_PUR_IGNORE", "usercentrics.purIgnoreTemplateIds")
        // ask everyone again who decided before this moment, e.g. "2026-12-01 10:00 +01:00" (wetter.com:
        // cmpResurfaceDate)
        field("CONSENT_RESURFACE_DATE", "consent.resurfaceDate")
        field("BILLING_PREMIUM_PRODUCT_ID", "billing.premiumProductId")
        field("PRIVACY_POLICY_URL", "legal.privacyPolicyUrl")
        field("IMPRINT_URL", "legal.imprintUrl")
    }

    flavorDimensions += "api"
    productFlavors {
        create("live") { dimension = "api" }
        create("mock") {
            dimension = "api"
            applicationIdSuffix = ".mock"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Android lint as in the wetter.com app (app.gradle.kts), without a baseline: any warning fails the build
    lint {
        checkDependencies = true
        lintConfig = file("$rootDir/lint.xml")
        warningsAsErrors = true
        abortOnError = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(projects.feature.ski)
    implementation(projects.core.host)
    implementation(projects.core.consent)
    implementation(projects.core.network)
    implementation(projects.core.ui)

    implementation(libs.bundles.coil)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.bundles.unit.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
