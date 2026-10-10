package com.wetter.ski.core.consent

import android.app.Activity
import android.content.SharedPreferences
import com.wetter.ski.core.host.ConsentPurpose

/**
 * Stand-in when no Usercentrics settings ID is configured (development, mock flavour): same flow and rules,
 * the decision is kept in SharedPreferences. Raising [version] asks everyone again, like a new CMP version.
 */
class LocalConsentEngine(
    private val prefs: SharedPreferences,
    private val version: Int = VERSION,
    private val now: () -> Long = System::currentTimeMillis,
) : ConsentEngine {

    override val hasSettingsScreen = false

    override suspend fun start(premium: Boolean): EngineStatus {
        val decidedAt = prefs.getLong(KEY_DECIDED_AT, 0L).takeIf { it > 0 }
        val granted = prefs.getStringSet(KEY_GRANTED, emptySet()).orEmpty()
            .mapNotNullTo(mutableSetOf()) { runCatching { ConsentPurpose.valueOf(it) }.getOrNull() }
        return EngineStatus(
            shouldCollect = decidedAt == null || prefs.getInt(KEY_VERSION, 0) != version,
            decision = ConsentDecision(granted, decidedAt, allAccepted = granted.containsAll(ConsentPurpose.entries)),
            partners = PARTNERS,
        )
    }

    override fun acceptAll() = save(ConsentPurpose.entries.toSet())
    override fun denyAll() = save(emptySet())

    override fun save(granted: Set<ConsentPurpose>): ConsentDecision {
        val at = now()
        prefs.edit().putStringSet(
            KEY_GRANTED,
            granted.map { it.name }.toSet()
        ).putLong(KEY_DECIDED_AT, at).putInt(KEY_VERSION, version).apply()
        return ConsentDecision(granted, at, allAccepted = granted.containsAll(ConsentPurpose.entries))
    }

    override suspend fun openSettings(activity: Activity): SettingsResult? = null

    companion object {
        const val VERSION = 1

        /** Esri, Amazon Web Services, MapLibre and the analytics provider. */
        const val PARTNERS = 4
        private const val KEY_GRANTED = "granted"
        private const val KEY_DECIDED_AT = "decided_at"
        private const val KEY_VERSION = "version"
    }
}
