import com.google.firebase.appdistribution.gradle.firebaseAppDistribution
import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import com.google.gms.googleservices.GoogleServicesPlugin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.appdistribution)
}

// The ski app's own settings from local.properties or CI environment variables (never committed; see
// local.properties.example): key `snowthority.<key>` or environment variable `SNOWTHORITY_<NAME>`.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun setting(propertyKey: String, envKey: String, default: String = ""): String =
    localProperties.getProperty(propertyKey)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envKey)?.takeIf { it.isNotBlank() }
        ?: default

fun quoted(value: String) = "\"$value\""

/** Firebase is configured once the google-services.json files of the ski app's Firebase project are added. */
val hasFirebaseConfig = fileTree("src") { include("**/google-services.json") }.files.isNotEmpty() ||
    file("google-services.json").exists()

android {
    namespace = "com.wetter.ski.demo"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.wetter.snowthority"
        minSdk = 26
        targetSdk = 37
        // CI sets both for store builds; every upload to the Play Store needs a higher versionCode
        versionCode = setting("snowthority.versionCode", "SNOWTHORITY_VERSION_CODE", "1").toInt()
        versionName = setting("snowthority.versionName", "SNOWTHORITY_VERSION_NAME", "1.0.0")

        fun field(name: String, key: String, default: String = "") = buildConfigField(
            "String",
            name,
            quoted(setting("snowthority.$key", "SNOWTHORITY_$name", default))
        )
        field("MATLOCQ_TOKEN", "matlocq.token")
        field("MATLOCQ_APP_ID", "matlocq.appId")
        // the ski app's own Usercentrics configuration (public in the app anyway);
        // local.properties or CI can override it
        field("UC_SETTINGS_ID", "usercentrics.settingsId", default = "tuNuGD2jOoF23j")
        field("UC_SETTINGS_ID_NON_DE", "usercentrics.settingsIdNonGermany")
        field("UC_SETTINGS_ID_PREMIUM", "usercentrics.settingsIdPremium")
        // comma-separated Usercentrics template IDs per purpose; empty = match the services by name
        field("UC_MAP_SERVICES", "usercentrics.templateIds.mapServices")
        field("UC_ANALYTICS", "usercentrics.templateIds.analytics")
        field("UC_CRASH_REPORTS", "usercentrics.templateIds.crashReports")
        field("UC_GAME_LEADERBOARD", "usercentrics.templateIds.gameLeaderboard")
        field("UC_MESSAGING", "usercentrics.templateIds.messaging")
        // Braze (push and in-app messages): SDK endpoint of the ski app's Braze workspace, e.g.
        // "sdk.fra-02.braze.eu"; the API key is per environment (below). Empty = Braze stays off
        field("BRAZE_ENDPOINT", "braze.endpoint")
        // template IDs that do not count for pay or okay (wetter.com: Remote Config pur.services_ignore_list)
        field("UC_PUR_IGNORE", "usercentrics.purIgnoreTemplateIds")
        // Snow Rush online leaderboard: Supabase project URL and its publishable key (never the secret key);
        // empty = the game stays offline. Used only with the user's consent (GAME_LEADERBOARD)
        field("SNOWRUSH_SUPABASE_URL", "snowrush.supabaseUrl")
        field("SNOWRUSH_SUPABASE_KEY", "snowrush.supabaseKey")
        // ask everyone again who decided before this moment, e.g. "2026-12-01 10:00 +01:00"
        // (wetter.com: cmpResurfaceDate)
        field("CONSENT_RESURFACE_DATE", "consent.resurfaceDate")
        field("BILLING_PREMIUM_PRODUCT_ID", "billing.premiumProductId")
        field("PRIVACY_POLICY_URL", "legal.privacyPolicyUrl")
        field("IMPRINT_URL", "legal.imprintUrl")
    }

    signingConfigs {
        // Upload key for the Play Store (Play App Signing holds the app signing key)
        val storeFile = setting("snowthority.signing.storeFile", "SNOWTHORITY_SIGNING_STORE_FILE")
        if (storeFile.isNotEmpty()) {
            create("release") {
                this.storeFile = rootProject.file(storeFile)
                storePassword = setting("snowthority.signing.storePassword", "SNOWTHORITY_SIGNING_STORE_PASSWORD")
                keyAlias = setting("snowthority.signing.keyAlias", "SNOWTHORITY_SIGNING_KEY_ALIAS")
                keyPassword = setting("snowthority.signing.keyPassword", "SNOWTHORITY_SIGNING_KEY_PASSWORD")
            }
        }
    }

    // As in the wetter.com app: "environment" dev (QA API, ".develop", default) and store (production);
    // "data" live (matlocq API) and mock (fixtures and local consent, dev only).
    flavorDimensions += listOf("environment", "data")
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".develop"
            versionNameSuffix = " Dev"
            isDefault = true
            resValue("string", "app_name", "Alpy Dev")
            buildConfigField(
                "String",
                "BRAZE_API_KEY",
                quoted(setting("snowthority.braze.apiKey.dev", "SNOWTHORITY_BRAZE_API_KEY_DEV"))
            )
            buildConfigField(
                "String",
                "MATLOCQ_BASE_URL",
                quoted(
                    setting(
                        "snowthority.matlocq.qaUrl",
                        "SNOWTHORITY_MATLOCQ_QA_URL",
                        "https://qa.api.wttr.io/web-app/v2/"
                    )
                ),
            )
        }
        create("store") {
            dimension = "environment"
            resValue("string", "app_name", "Alpy")
            buildConfigField(
                "String",
                "BRAZE_API_KEY",
                quoted(setting("snowthority.braze.apiKey.store", "SNOWTHORITY_BRAZE_API_KEY_STORE"))
            )
            buildConfigField(
                "String",
                "MATLOCQ_BASE_URL",
                quoted(
                    setting(
                        "snowthority.matlocq.prodUrl",
                        "SNOWTHORITY_MATLOCQ_PROD_URL",
                        "https://api.wttr.io/web-app/v2/"
                    )
                ),
            )
        }
        create("live") {
            dimension = "data"
            isDefault = true
        }
        create("mock") {
            dimension = "data"
            applicationIdSuffix = ".mock"
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            isDebuggable = true
            manifestPlaceholders["crashlyticsEnabled"] = "false"
            extensions.getByName<CrashlyticsExtension>("firebaseCrashlytics").mappingFileUploadEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            // crash reports are on by default (wetter.com) and switched off when the user declines them
            manifestPlaceholders["crashlyticsEnabled"] = "true"
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
            // readable Crashlytics stack traces for store builds (needs the Firebase configuration)
            val crashlytics = extensions.getByName<CrashlyticsExtension>("firebaseCrashlytics")
            crashlytics.mappingFileUploadEnabled = hasFirebaseConfig
            // testers: ./gradlew assembleDevLiveRelease appDistributionUploadDevLiveRelease (needs the Firebase
            // configuration and a service account with the "Firebase App Distribution Admin" role)
            firebaseAppDistribution {
                artifactType = "APK"
                serviceCredentialsFile = setting(
                    "snowthority.appDistribution.serviceCredentialsFile",
                    "SNOWTHORITY_APP_DISTRIBUTION_CREDENTIALS",
                )
                groups = setting("snowthority.appDistribution.groups", "SNOWTHORITY_APP_DISTRIBUTION_GROUPS", "testers")
                releaseNotes = setting("snowthority.appDistribution.releaseNotes", "SNOWTHORITY_APP_DISTRIBUTION_NOTES")
            }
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
    // the app speaks English, German, French and Italian: only these ship, and Android 13+ lists them in the
    // per-app language settings (generated locales_config.xml)
    androidResources {
        localeFilters += listOf("en", "de", "fr", "it")
        generateLocaleConfig = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

androidComponents {
    // mock data never goes to the store
    beforeVariants { variant ->
        if (variant.productFlavors.containsAll(
                listOf("environment" to "store", "data" to "mock")
            )
        ) {
            variant.enable = false
        }
    }
}

// Until the ski app's google-services.json files are added, Firebase stays off (the app checks for it at start).
googleServices {
    missingGoogleServicesStrategy = GoogleServicesPlugin.MissingGoogleServicesStrategy.IGNORE
}

// Mock builds have their own application ID and no Firebase app: they log analytics to Logcat instead.
tasks.configureEach {
    if (name.startsWith("process") && name.contains("Mock") && name.endsWith("GoogleServices")) enabled = false
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(projects.feature.ski)
    implementation(projects.core.host)
    implementation(projects.core.consent)
    implementation(projects.core.network)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    implementation(libs.bundles.coil)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.braze.ui)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.bundles.unit.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
