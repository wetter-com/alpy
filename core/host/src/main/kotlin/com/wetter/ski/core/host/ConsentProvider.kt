package com.wetter.ski.core.host

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * What the ski app does that needs the user's consent. Each purpose maps to one or more services
 * in the consent management platform (Usercentrics), e.g. MAP_SERVICES = Esri + AWS + MapLibre.
 */
enum class ConsentPurpose {
    /** 3D map: satellite imagery (Esri), terrain tiles (AWS) and map fonts (MapLibre) load from third parties. */
    MAP_SERVICES,

    /** Usage statistics (screens opened) in Firebase Analytics. */
    ANALYTICS,

    /**
     * Crash reports in Firebase Crashlytics. As in the wetter.com app (`CrashlyticsConsent`, default true) they are
     * sent until the user declines them.
     */
    CRASH_REPORTS,

    /** Snow Rush online leaderboard: player name, scores and medals are stored at Supabase. */
    GAME_LEADERBOARD,

    /** Push and in-app messages from Braze (e.g. the ski brief): device ID, push token and message interactions. */
    MESSAGING,
}

/** Why the consent screen is shown (wetter.com `ConsentDisplayReason`), for tracking and debugging. */
enum class ConsentDisplayReason {
    /** No decision yet: first start after the install. */
    APP_INSTALL,

    /** The screen was shown before and the app was closed without a choice. */
    UNFINISHED_PUR,

    /** A resurface date configured for a release is later than the user's last decision. */
    FORCED_RESURFACE,

    /** The last decision is 13 months old (TCF string expiry). */
    TC_STRING_EXPIRED,

    /** The CMP asks for it: new configuration version or services. */
    POLICY_UPDATE,

    /** Requested earlier (e.g. "Deny all" in the privacy settings) for the next start. */
    REQUESTED,

    /** A free user has not accepted every service (pay or okay). */
    PUR_REQUIRED,
}

data class ConsentState(
    val status: Status,
    val granted: Set<ConsentPurpose> = emptySet(),
    /** "We and our up to N partners": vendors (TCF) or services of the CMP configuration; null while loading. */
    val partners: Int? = null,
    val reason: ConsentDisplayReason? = null,
) {
    enum class Status {
        /** The CMP is starting; nothing that needs consent may run yet. */
        LOADING,

        /**
         * The consent screen must be shown: never asked, the configuration changed, the decision is 13 months old,
         * or (pay or okay) a non-premium user has not accepted everything.
         */
        REQUIRED,

        /** The user decided; [granted] holds what they allowed. */
        DECIDED,

        /**
         * The CMP could not load its configuration (e.g. offline on the very first start); see
         * [ConsentProvider.retry].
         */
        UNAVAILABLE,

        /** Just became Premium: everything was declined; ask once whether pseudonymous analytics may stay on. */
        PREMIUM_OPT_IN,
    }

    /** Crash reports are on by default and only off once the user declined them (wetter.com behaviour). */
    val crashReportsAllowed: Boolean get() = status != Status.DECIDED || ConsentPurpose.CRASH_REPORTS in granted

    fun allows(purpose: ConsentPurpose) = status == Status.DECIDED && purpose in granted

    companion object {
        val Loading = ConsentState(Status.LOADING)
    }
}

/** First-layer events reported to the CMP's analytics (wetter.com: `ConsentFirstLayerEvent`). */
enum class ConsentFirstLayerEvent { SHOWN, ACCEPT_ALL, PRIVACY_POLICY_LINK, IMPRINT_LINK }

/**
 * Consent for the ski app. Replaces the `consentStatus` / `getUsercentricsUserSessionData` bridge of the
 * WebView: a standalone app uses its own CMP (`:core:consent`); inside the wetter.com app the host adapts
 * its `ConsentManager` to this interface.
 */
interface ConsentProvider {
    val state: StateFlow<ConsentState>

    /** True: [openSettings] shows the CMP's own settings screen. False: the app shows its own toggles. */
    val hasSettingsScreen: Boolean

    fun acceptAll()
    fun denyAll()

    /** Starts the CMP again after [ConsentState.Status.UNAVAILABLE]. */
    fun retry()

    /**
     * The app came back to the foreground (wetter.com `ConsentLifecycleObserver`): a forced resurface shows the
     * screen at once, any other reason schedules it for the next start.
     */
    fun refresh() {}

    /** The consent screen is visible: tracked, and remembered in case the app is closed without a choice. */
    fun onScreenShown() {}

    /** Premium opt-in screen: keep pseudonymous analytics on, or decline everything. */
    fun completePremiumOptIn(analytics: Boolean) {}

    fun track(event: ConsentFirstLayerEvent) {}

    /** Saves a choice per purpose, e.g. from the in-app toggles or "Allow map services" on the map. */
    fun save(granted: Set<ConsentPurpose>)

    /** Opens the CMP's settings (second layer). Returns when the user closes it. */
    suspend fun openSettings(activity: Activity)
}
