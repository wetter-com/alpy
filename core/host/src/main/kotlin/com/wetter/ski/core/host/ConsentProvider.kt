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

    /** Usage statistics (page tracking) forwarded to the analytics stack. */
    ANALYTICS,
}

data class ConsentState(
    val status: Status,
    val granted: Set<ConsentPurpose> = emptySet(),
    /** "We and our up to N partners": vendors (TCF) or services of the CMP configuration; null while loading. */
    val partners: Int? = null,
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

        /** The CMP could not load its configuration (e.g. offline on the very first start); see [ConsentProvider.retry]. */
        UNAVAILABLE,
    }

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

    /** Re-checks when the app comes back to the foreground (expiry, new CMP version). */
    fun refresh() {}

    fun track(event: ConsentFirstLayerEvent) {}

    /** Saves a choice per purpose, e.g. from the in-app toggles or "Allow map services" on the map. */
    fun save(granted: Set<ConsentPurpose>)

    /** Opens the CMP's settings (second layer). Returns when the user closes it. */
    suspend fun openSettings(activity: Activity)
}
