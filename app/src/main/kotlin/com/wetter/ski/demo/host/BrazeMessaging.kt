package com.wetter.ski.demo.host

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.core.content.edit
import com.braze.Braze
import com.braze.BrazeActivityLifecycleCallbackListener
import com.braze.configuration.BrazeConfig
import com.braze.enums.DeviceKey
import com.braze.models.outgoing.BrazeProperties
import com.braze.ui.inappmessage.BrazeInAppMessageManager
import com.google.firebase.FirebaseApp
import com.google.firebase.installations.FirebaseInstallations
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiEvent
import com.wetter.ski.core.host.SkiPageTrack
import com.wetter.ski.demo.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.util.EnumSet

/**
 * Braze push and in-app messages, driven by the MESSAGING consent (wetter.com: `BrazeManagerImpl`):
 * - delayed initialization (res/values/braze.xml): the SDK does nothing until the user allows messaging, then it is
 *   configured, enabled and registers with Firebase Cloud Messaging;
 * - withdrawing the consent disables the SDK, wipes its data on the device and deletes the Firebase installation (and
 *   with it the push token);
 * - without the ski app's Braze workspace (API key, endpoint) or Firebase configuration it stays off.
 * The user is anonymous. Braze gets the favourite ski areas (custom attribute `favourite_areas`, to target pushes per
 * area) and only the events in [BRAZE_EVENTS]: Braze bills every data point.
 */
class BrazeMessaging(
    private val context: Context,
    consent: ConsentProvider,
    favourites: Flow<Set<String>>,
    scope: CoroutineScope,
) : SkiAnalytics {
    private val firebase = FirebaseApp.getApps(context).isNotEmpty()
    private val configured =
        firebase && BuildConfig.BRAZE_API_KEY.isNotBlank() && BuildConfig.BRAZE_ENDPOINT.isNotBlank()
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Volatile private var enabled = false
    private var lifecycleInstalled = false

    /** The activity on screen, so a session opens at once when the consent arrives (main thread only). */
    private var started = WeakReference<Activity>(null)

    init {
        (context.applicationContext as Application).registerActivityLifecycleCallbacks(StartedActivity())
        scope.launch {
            consent.state.combine(favourites) { state, areas -> state to areas }.collect { (state, areas) ->
                apply(state)
                if (enabled) {
                    Braze.getInstance(context).currentUser?.setCustomAttributeArray(
                        FAVOURITES_ATTRIBUTE,
                        areas.sorted().toTypedArray(),
                    )
                }
            }
        }
    }

    private fun apply(state: ConsentState) {
        when {
            state.allows(MESSAGING) -> if (configured) enable()
            state.status == ConsentState.Status.DECIDED -> disable()
            else -> Unit // still loading or asking: nothing starts, nothing is deleted
        }
    }

    private fun enable() {
        if (enabled) return
        val ok = safe("enable") {
            Braze.configure(
                context,
                BrazeConfig.Builder()
                    .setApiKey(BuildConfig.BRAZE_API_KEY)
                    .setCustomEndpoint(BuildConfig.BRAZE_ENDPOINT)
                    .setIsFirebaseCloudMessagingRegistrationEnabled(true)
                    .setFirebaseCloudMessagingSenderIdKey(FirebaseApp.getInstance().options.gcmSenderId.orEmpty())
                    // alpy:// links open screens of the app (MainActivity), web links the browser
                    .setHandlePushDeepLinksAutomatically(true)
                    .setSmallNotificationIcon(SMALL_ICON)
                    .setDefaultNotificationAccentColor(ACCENT)
                    .setIsAutomaticLocationCollectionEnabled(false)
                    .setDeviceObjectAllowlistEnabled(true)
                    .setDeviceObjectAllowlist(EnumSet.complementOf(EnumSet.of(DeviceKey.CARRIER)))
                    .build(),
            )
            Braze.enableSdk(context)
            Braze.disableDelayedInitialization(context)
            true
        } == true
        if (!ok) return
        enabled = true
        prefs.edit { putBoolean(KEY_USED, true) }
        if (!lifecycleInstalled) {
            (context.applicationContext as Application)
                .registerActivityLifecycleCallbacks(BrazeActivityLifecycleCallbackListener())
            lifecycleInstalled = true
        }
        // the consent is usually given on a screen that is already showing: its session starts now
        started.get()?.let { activity ->
            safe("openSession") {
                Braze.getInstance(context).openSession(activity)
                BrazeInAppMessageManager.getInstance().registerInAppMessageManager(activity)
            }
        }
    }

    /** Off, and nothing left behind: SDK data on the device and the push token. Only if Braze was ever used. */
    private fun disable() {
        enabled = false
        if (!prefs.getBoolean(KEY_USED, false)) return
        safe("disable") {
            Braze.disableSdk(context)
            Braze.wipeData(context)
            // the push token belongs to the Firebase installation: deleting it drops the token too
            if (firebase) FirebaseInstallations.getInstance().delete()
        }
        prefs.edit { putBoolean(KEY_USED, false) }
    }

    override fun trackPage(track: SkiPageTrack) = Unit

    override fun trackOverlay(overlayType: String, open: Boolean) = Unit

    override fun trackEvent(event: SkiEvent) {
        if (!enabled || event.name !in BRAZE_EVENTS) return
        val properties = event.params.filterValues { it != null }.mapValues { (_, value) -> value as Any }
        safe("event ${event.name}") {
            Braze.getInstance(context).logCustomEvent(event.name, BrazeProperties(properties))
        }
    }

    /** A Braze failure (network, SDK state) is logged, never a crash of the app. */
    private inline fun <T> safe(what: String, block: () -> T): T? = runCatching(block)
        .onFailure { Log.w(TAG, "Braze $what failed", it) }
        .getOrNull()

    private inner class StartedActivity : Application.ActivityLifecycleCallbacks {
        override fun onActivityStarted(activity: Activity) {
            started = WeakReference(activity)
        }

        override fun onActivityStopped(activity: Activity) {
            if (started.get() === activity) started = WeakReference(null)
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

        override fun onActivityResumed(activity: Activity) = Unit

        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
    }

    private companion object {
        const val TAG = "SkiBraze"
        const val PREFS = "ski_braze"
        const val KEY_USED = "used"
        const val FAVOURITES_ATTRIBUTE = "favourite_areas"
        val MESSAGING = ConsentPurpose.MESSAGING

        /** Events worth a Braze data point: they decide which pushes make sense for someone. */
        val BRAZE_EVENTS = setOf("onboarding_complete", "brief_activate", "game_run_end")

        /** Status bar icon (the Alpy mountain) and the Alpy primary colour (#1F68BC). */
        const val SMALL_ICON = "ski_alpy_ic_resorts_filled"
        const val ACCENT = 0xFF1F68BC.toInt()
    }
}
