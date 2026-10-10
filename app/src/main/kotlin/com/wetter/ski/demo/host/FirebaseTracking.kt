package com.wetter.ski.demo.host

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.FirebaseAnalytics.ConsentStatus
import com.google.firebase.analytics.FirebaseAnalytics.ConsentType
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiEvent
import com.wetter.ski.core.host.SkiPageTrack
import com.wetter.ski.demo.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Firebase Analytics and Crashlytics, driven by the consent (wetter.com: `FirebaseConsentHandler`,
 * `CrashlyticsConsentHandler`):
 * - analytics only with the ANALYTICS consent; declining also deletes the data collected on the device;
 * - crash reports until the user declines them, never from debug builds;
 * - Google Consent Mode: the ski app has no ads, so all ad signals are denied;
 * - set-up comes before the consent screen: its events wait in memory and are only sent once analytics is allowed
 *   (dropped when it is declined), so nothing leaves the device without consent.
 * Without the ski app's google-services.json (or in mock builds) there is no Firebase app: events go to Logcat.
 */
class FirebaseTracking(context: Context, consent: ConsentProvider, scope: CoroutineScope) : SkiAnalytics {
    private val firebase = FirebaseApp.getApps(context).isNotEmpty()
    private val analytics = if (firebase) FirebaseAnalytics.getInstance(context) else null
    private val crashlytics = if (firebase) FirebaseCrashlytics.getInstance() else null

    @Volatile private var analyticsAllowed = false

    @Volatile private var consentDecided = false

    /** Events from before the consent decision (main thread only). */
    private val beforeConsent = ArrayDeque<Pair<String, Bundle>>()

    init {
        scope.launch { consent.state.collect(::apply) }
    }

    private fun apply(state: ConsentState) {
        val allowed = state.allows(ConsentPurpose.ANALYTICS)
        analytics?.run {
            setConsent(
                mapOf(
                    ConsentType.ANALYTICS_STORAGE to if (allowed) ConsentStatus.GRANTED else ConsentStatus.DENIED,
                    ConsentType.AD_STORAGE to ConsentStatus.DENIED,
                    ConsentType.AD_USER_DATA to ConsentStatus.DENIED,
                    ConsentType.AD_PERSONALIZATION to ConsentStatus.DENIED,
                ),
            )
            setAnalyticsCollectionEnabled(allowed)
            if (analyticsAllowed && !allowed) resetAnalyticsData()
        }
        analyticsAllowed = allowed
        consentDecided = state.status == ConsentState.Status.DECIDED
        if (allowed) {
            while (beforeConsent.isNotEmpty()) beforeConsent.removeFirst().let { (event, params) ->
                send(
                    event,
                    params
                )
            }
        } else if (consentDecided) {
            beforeConsent.clear()
        }
        crashlytics?.setCrashlyticsCollectionEnabled(state.crashReportsAllowed && !BuildConfig.DEBUG)
    }

    override fun trackPage(track: SkiPageTrack) = log(
        "ski_page",
        mapOf(
            "page_type" to track.pageType,
            "page_type_detail" to track.pageTypeDetail.value,
            "page_name" to track.pageName,
            "page_id" to track.pageId,
            "page_country" to track.pageCountry,
        ).toBundle(),
    )

    override fun trackOverlay(overlayType: String, open: Boolean) =
        log("ski_overlay", mapOf("overlay_type" to overlayType, "open" to open).toBundle())

    override fun trackScreen(screen: String) = log(
        FirebaseAnalytics.Event.SCREEN_VIEW,
        mapOf(
            FirebaseAnalytics.Param.SCREEN_NAME to screen,
            FirebaseAnalytics.Param.SCREEN_CLASS to "PlannerApp",
        ).toBundle(),
    )

    override fun trackEvent(event: SkiEvent) = log(event.name, event.params.toBundle())

    override fun setUserProperty(name: String, value: String?) {
        if (analytics != null) analytics.setUserProperty(name, value) else Log.d(TAG, "user property $name=$value")
    }

    private fun log(event: String, params: Bundle) {
        when {
            analyticsAllowed -> send(event, params)
            !consentDecided && beforeConsent.size < MAX_EVENTS_BEFORE_CONSENT -> beforeConsent.addLast(event to params)
        }
    }

    private fun send(event: String, params: Bundle) {
        if (analytics != null) analytics.logEvent(event, params) else Log.d(TAG, "$event $params")
    }

    private companion object {
        const val TAG = "SkiAnalytics"
        const val MAX_EVENTS_BEFORE_CONSENT = 30
    }
}

/** Firebase takes text, whole numbers and decimals; booleans go as "true"/"false" like the wetter.com app's events. */
private fun Map<String, Any?>.toBundle() = Bundle().apply {
    forEach { (key, value) ->
        when (value) {
            null -> Unit
            is String -> putString(key, value)
            is Int -> putLong(key, value.toLong())
            is Long -> putLong(key, value)
            is Number -> putDouble(key, value.toDouble())
            else -> putString(key, value.toString())
        }
    }
}
