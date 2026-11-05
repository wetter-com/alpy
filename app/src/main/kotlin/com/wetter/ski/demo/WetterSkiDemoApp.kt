package com.wetter.ski.demo

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import com.wetter.ski.core.consent.ConsentConfig
import com.wetter.ski.core.consent.SkiConsentManager
import com.wetter.ski.core.consent.consentModule
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.GameLeaderboard
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.network.HttpCacheConfig
import com.wetter.ski.core.network.MatlocqConfig
import com.wetter.ski.core.network.networkModule
import com.wetter.ski.demo.host.demoHostModule
import com.wetter.ski.feature.di.skiFeatureModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import java.io.File
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class WetterSkiDemoApp : Application(), SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        com.wetter.ski.feature.planner.notify.BriefNotifications.createChannels(this)
        startKoin {
            androidLogger()
            androidContext(this@WetterSkiDemoApp)
            modules(
                demoHostModule,
                flavorModule,
                networkModule(
                    MatlocqConfig(BuildConfig.MATLOCQ_BASE_URL, BuildConfig.MATLOCQ_TOKEN, BuildConfig.MATLOCQ_APP_ID),
                    debugLogging = BuildConfig.DEBUG,
                    // kept apart from the cache folder, which the system may clear: it is the offline data
                    cache = HttpCacheConfig(File(noBackupFilesDir, "http/matlocq")),
                ),
                skiFeatureModule,
                consentModule(consentConfig(), logoRes = R.drawable.launcher_artwork),
                module {
                    single { LegalLinks(BuildConfig.PRIVACY_POLICY_URL, BuildConfig.IMPRINT_URL) }
                    single { GameLeaderboard(BuildConfig.SNOWRUSH_SUPABASE_URL, BuildConfig.SNOWRUSH_SUPABASE_KEY) }
                },
            )
        }
        // as in the wetter.com app the CMP starts with the process; screens wait for its state
        GlobalContext.get().get<SkiConsentManager>().start()
        // Firebase follows the consent from the first moment on
        GlobalContext.get().get<SkiAnalytics>()
    }

    private fun consentConfig(): ConsentConfig {
        fun ids(csv: String) = csv.split(',').map(String::trim).filter(String::isNotEmpty).toSet()
        val locale = Locale.getDefault()
        val isMock = BuildConfig.FLAVOR_data == "mock"
        return ConsentConfig(
            // the mock flavour never talks to Usercentrics: the decision stays on the device
            settingsId = if (isMock) "" else BuildConfig.UC_SETTINGS_ID,
            nonGermanSettingsId = if (isMock) "" else BuildConfig.UC_SETTINGS_ID_NON_DE,
            premiumSettingsId = if (isMock) "" else BuildConfig.UC_SETTINGS_ID_PREMIUM,
            language = locale.language,
            country = locale.country,
            templateIds = mapOf(
                ConsentPurpose.MAP_SERVICES to ids(BuildConfig.UC_MAP_SERVICES),
                ConsentPurpose.ANALYTICS to ids(BuildConfig.UC_ANALYTICS),
                ConsentPurpose.CRASH_REPORTS to ids(BuildConfig.UC_CRASH_REPORTS),
                ConsentPurpose.GAME_LEADERBOARD to ids(BuildConfig.UC_GAME_LEADERBOARD),
                ConsentPurpose.MESSAGING to ids(BuildConfig.UC_MESSAGING),
            ),
            purIgnoreTemplateIds = ids(BuildConfig.UC_PUR_IGNORE),
            resurfaceAtMillis = BuildConfig.CONSENT_RESURFACE_DATE.takeIf { it.isNotBlank() }?.let {
                runCatching {
                    OffsetDateTime.parse(
                        it,
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm XXX")
                    ).toInstant().toEpochMilli()
                }.getOrNull()
            },
            debug = BuildConfig.DEBUG,
        )
    }

    /** Weather icons are SVG URLs, so the image loader needs the SVG decoder. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
