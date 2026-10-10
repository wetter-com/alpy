package com.wetter.ski.core.consent

import android.content.SharedPreferences
import com.wetter.ski.core.host.ConsentDisplayReason

/**
 * The consent flags the wetter.com app keeps next to the CMP (`ConsentPersistence`, `ConsentResurfacePreferences`).
 * Interface so the manager can be tested without Android.
 */
interface ConsentPersistence {
    var userMadeConsentDecision: Boolean

    /** Show the consent screen on the next start (e.g. after "Deny all" in the privacy settings). */
    var consentRequested: Boolean

    /** The screen was shown and not answered yet (app closed on it): show it again on the next start. */
    var purDisplayedButUnprocessed: Boolean

    /** Epoch millis of the last decision, or of the resurface date when that lies in the future. */
    var lastConsentActionMillis: Long?

    /** A forced resurface was detected and not answered yet. */
    var resurfaceRequired: Boolean
    var lastDisplayReason: ConsentDisplayReason?
}

class PrefsConsentPersistence(private val prefs: SharedPreferences) : ConsentPersistence {
    override var userMadeConsentDecision by flag("user_made_decision")
    override var consentRequested by flag("consent_requested")
    override var purDisplayedButUnprocessed by flag("pur_displayed_unprocessed")
    override var resurfaceRequired by flag("resurface_required")

    override var lastConsentActionMillis: Long?
        get() = prefs.getLong("last_action", 0L).takeIf { it > 0 }
        set(value) = prefs.edit().putLong("last_action", value ?: 0L).apply()

    override var lastDisplayReason: ConsentDisplayReason?
        get() = prefs.getString(
            "last_reason",
            null
        )?.let { runCatching { ConsentDisplayReason.valueOf(it) }.getOrNull() }
        set(value) = prefs.edit().putString("last_reason", value?.name).apply()

    private fun flag(key: String) = object : kotlin.properties.ReadWriteProperty<Any?, Boolean> {
        override fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>) = prefs.getBoolean(key, false)
        override fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: Boolean) =
            prefs.edit().putBoolean(key, value).apply()
    }
}
