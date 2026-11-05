package com.wetter.ski.core.consent

import com.wetter.ski.core.host.ConsentPurpose

/** A service of the CMP configuration and the user's choice for it. */
data class CmpService(val templateId: String, val name: String, val accepted: Boolean, val decidedAtMillis: Long?)

/**
 * Links the app's purposes to the services of the Usercentrics configuration. Template IDs are exact and
 * preferred; without them a purpose matches services by name (the data processor shown in the CMP).
 * A purpose is granted only when it has at least one service and the user accepted all of them, so a
 * configuration that forgot a service blocks the feature instead of silently allowing it.
 */
class ServiceMapping(
    private val templateIds: Map<ConsentPurpose, Set<String>> = emptyMap(),
    private val nameHints: Map<ConsentPurpose, List<String>> = DefaultNameHints,
    /** Not counted by the pay-or-okay test ([ConsentDecision.allAccepted]). */
    private val purIgnore: Set<String> = emptySet(),
) {
    fun servicesFor(purpose: ConsentPurpose, services: List<CmpService>): List<CmpService> {
        val ids = templateIds[purpose].orEmpty()
        return if (ids.isNotEmpty()) {
            services.filter { it.templateId in ids }
        } else {
            val hints = nameHints[purpose].orEmpty()
            services.filter { s -> hints.any { s.name.contains(it, ignoreCase = true) } }
        }
    }

    fun decision(services: List<CmpService>): ConsentDecision {
        val granted = ConsentPurpose.entries.filterTo(mutableSetOf()) { p ->
            servicesFor(p, services).let { it.isNotEmpty() && it.all(CmpService::accepted) }
        }
        val decidedAt = ConsentPurpose.entries.flatMap {
            servicesFor(it, services)
        }.mapNotNull { it.decidedAtMillis }.maxOrNull()
        val counted = services.filter { it.templateId !in purIgnore }
        return ConsentDecision(granted, decidedAt, allAccepted = counted.all(CmpService::accepted))
    }

    companion object {
        val DefaultNameHints = mapOf(
            ConsentPurpose.MAP_SERVICES to listOf("Esri", "ArcGIS", "Amazon Web Services", "MapLibre"),
            ConsentPurpose.ANALYTICS to listOf("Google Analytics", "Firebase Analytics"),
            ConsentPurpose.CRASH_REPORTS to listOf("Crashlytics"),
            ConsentPurpose.GAME_LEADERBOARD to listOf("Supabase"),
            ConsentPurpose.MESSAGING to listOf("Braze"),
        )
    }
}
