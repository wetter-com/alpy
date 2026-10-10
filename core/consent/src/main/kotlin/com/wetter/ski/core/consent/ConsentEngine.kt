package com.wetter.ski.core.consent

import android.app.Activity
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentPurpose

/**
 * What a CMP reports: the purposes it allows, whether every service of the configuration is accepted
 * (the pay-or-okay test, as `PURManager.shouldDisplayPUR`) and when the user last decided (null = never).
 */
data class ConsentDecision(
    val granted: Set<ConsentPurpose>,
    val decidedAtMillis: Long?,
    val allAccepted: Boolean = false
)

data class EngineStatus(
    /** The CMP itself asks for a decision (first start, new configuration version, new services). */
    val shouldCollect: Boolean,
    val decision: ConsentDecision,
    /** Vendors (TCF) or services of the configuration, for "we and our up to N partners". */
    val partners: Int? = null,
)

/** What the user did in the CMP's own settings screen (Usercentrics `UsercentricsUserInteraction`). */
enum class SettingsInteraction { ACCEPT_ALL, DENY_ALL, GRANULAR }

data class SettingsResult(val interaction: SettingsInteraction, val decision: ConsentDecision)

/** One consent backend: Usercentrics, or the local fallback. Called on the main thread. */
interface ConsentEngine {
    val hasSettingsScreen: Boolean

    /** Starts (or restarts) the CMP with the configuration for [premium]. Throws when it cannot load it. */
    suspend fun start(premium: Boolean): EngineStatus

    fun acceptAll(): ConsentDecision
    fun denyAll(): ConsentDecision
    fun save(granted: Set<ConsentPurpose>): ConsentDecision

    /** Shows the CMP's settings (second layer); null when the user closed it without a decision. */
    suspend fun openSettings(activity: Activity): SettingsResult?

    fun track(event: ConsentFirstLayerEvent) {}
}
