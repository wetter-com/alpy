package com.wetter.ski.demo.host

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import com.wetter.ski.core.host.HostDestination
import com.wetter.ski.core.host.LocationProvider
import com.wetter.ski.core.host.NetworkStatus
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiHostCallbacks
import com.wetter.ski.core.host.SkiHostConfig
import com.wetter.ski.core.host.SkiHostConfigProvider
import com.wetter.ski.core.host.SkiHostNavigator
import com.wetter.ski.feature.planner.data.PlannerStore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.util.Locale

private const val TAG = "WetterSkiDemo"

/**
 * Demo implementations of the host interfaces. The real wetter.com app replaces this module
 * with adapters to its consent manager, location service, navigation and analytics.
 */
val demoHostModule = module {
    single<SkiHostConfigProvider> { DemoHostConfigProvider() }
    single<LocationProvider> { AndroidLocationProvider(androidContext()) }
    single<SkiHostNavigator> { IntentHostNavigator(androidContext()) }
    single<NetworkStatus> { AndroidNetworkStatus(androidContext()) }
    single<SkiHostCallbacks> { LoggingHostCallbacks() }
    single { BrazeMessaging(androidContext(), get(), get<PlannerStore>().settings.map { it.favourites }, MainScope()) }
    single<SkiAnalytics> {
        HostAnalytics(listOf(FirebaseTracking(androidContext(), get(), MainScope()), get<BrazeMessaging>()))
    }
}

/** The demo mimics the DACH app: German UI, country `de`. The real host passes its own locale. */
class DemoHostConfigProvider : SkiHostConfigProvider {
    override val config: StateFlow<SkiHostConfig> = MutableStateFlow(
        SkiHostConfig(locale = Locale.GERMANY, country = "de"),
    )
}

class IntentHostNavigator(private val context: Context) : SkiHostNavigator {
    override fun open(destination: HostDestination) {
        val intent = when (destination) {
            is HostDestination.RadarMap -> view(destination.url)
            is HostDestination.ExternalUrl -> view(destination.url)
            is HostDestination.LivecamDetail -> view(
                "https://www.wetter.com/hd-live-webcams/${destination.slug}/${destination.id}/"
            )
            is HostDestination.Dial -> Intent(Intent.ACTION_DIAL, "tel:${destination.phoneNumber}".toUri())
            is HostDestination.Email -> Intent(Intent.ACTION_SENDTO, "mailto:${destination.address}".toUri())
            is HostDestination.Video -> view("https://www.wetter.com/videos/${destination.id}/")
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { Log.w(TAG, "No activity for $destination", it) }
    }

    private fun view(url: String) = Intent(Intent.ACTION_VIEW, url.toUri())
}

class LoggingHostCallbacks : SkiHostCallbacks {
    override fun onSkiAreaLoaded(id: String, isSponsored: Boolean) {
        Log.d(TAG, "skiArea loaded id=$id sponsored=$isSponsored")
    }
}
