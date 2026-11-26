package com.wetter.ski.feature.planner.data

import android.content.Context
import androidx.core.content.edit
import com.wetter.ski.feature.alpy.data.AlpyNotification
import com.wetter.ski.feature.alpy.data.BriefSnapshot
import com.wetter.ski.feature.alpy.data.GameProgress
import com.wetter.ski.feature.alpy.data.GameStreak
import com.wetter.ski.feature.alpy.data.StayPlace
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.time.LocalDate

data class PlannerSettings(
    val favourites: Set<String> = emptySet(),
    /** Ski areas picked through the wetter.com search, by id. */
    val pickedSkiAreas: Map<String, PickedSkiArea> = emptyMap(),
    /** Alpy onboarding (stories, privacy, favourite areas) done, and the one-time map explainer seen. */
    val alpyOnboardingDone: Boolean = false,
    val alpyCoachSeen: Boolean = false,
    /** The ski brief (design/alpy row 3): where the user stays, and the area it was started from; null = off. */
    val alpyBriefStay: String? = null,
    val alpyBriefAreaId: String? = null,
    /** At least one Snow Rush game was played: the Profile tab's Nussi changes from neutral to happy. */
    val gamePlayed: Boolean = false,
    /** Where the user stays (Home's place button); kept when the brief is off. */
    val alpyStay: StayPlace? = null,
    /** Last evening's brief, for "Changed since last night's brief" on Home Today. */
    val briefSnapshot: BriefSnapshot? = null,
    /** The Snow Rush streak, record and flakes of the Profile. */
    val game: GameProgress = GameProgress(),
    /** The pushes turned off in Settings (names of [AlpyNotification]); all others are on. */
    val notificationsOff: Set<String> = emptySet(),
)

/** The user's choices on the device (SharedPreferences). [initial] replaces what is stored, for tests. */
class PlannerStore(context: Context, initial: PlannerSettings? = null) {
    private val prefs = context.getSharedPreferences("ski_planner", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val _settings = MutableStateFlow(initial ?: read())
    val settings: StateFlow<PlannerSettings> = _settings.asStateFlow()

    fun update(transform: (PlannerSettings) -> PlannerSettings) {
        _settings.update(transform)
        write(_settings.value)
    }

    /** A Snow Rush run ended: the Profile's streak, record and flakes follow ([GameStreak]). */
    fun gamePlayed(score: Int = 0, flakes: Int = 0, today: LocalDate = LocalDate.now()) = update {
        it.copy(gamePlayed = true, game = GameStreak.played(it.game, today, score, flakes))
    }

    fun setNotification(notification: AlpyNotification, on: Boolean) = update {
        val off = if (on) it.notificationsOff - notification.name else it.notificationsOff + notification.name
        it.copy(notificationsOff = off)
    }

    fun toggleFavourite(resortId: String) = update {
        it.copy(favourites = if (resortId in it.favourites) it.favourites - resortId else it.favourites + resortId)
    }

    private fun read() = PlannerSettings(
        favourites = prefs.getStringSet("favourites", null)
            ?: MockSkiData.resorts.filter { it.isFavourite }.map { it.id }.toSet(),
        pickedSkiAreas = prefs.getString("picked_ski_areas", null)
            ?.let { runCatching { json.decodeFromString<List<PickedSkiArea>>(it) }.getOrNull() }
            .orEmpty()
            .associateBy { it.id },
        alpyOnboardingDone = prefs.getBoolean("alpy_onboarding_done", false),
        alpyCoachSeen = prefs.getBoolean("alpy_coach_seen", false),
        alpyBriefStay = prefs.getString("alpy_brief_stay", null),
        alpyBriefAreaId = prefs.getString("alpy_brief_area", null),
        gamePlayed = prefs.getBoolean("game_played", false),
        alpyStay = decoded("alpy_stay"),
        briefSnapshot = decoded("alpy_brief_snapshot"),
        game = decoded("game_progress") ?: GameProgress(),
        notificationsOff = prefs.getStringSet("notifications_off", null).orEmpty(),
    )

    private inline fun <reified T> decoded(key: String): T? =
        prefs.getString(key, null)?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    private fun write(s: PlannerSettings) {
        prefs.edit {
            putStringSet("favourites", s.favourites)
            putString("picked_ski_areas", json.encodeToString(s.pickedSkiAreas.values.toList()))
            putBoolean("alpy_onboarding_done", s.alpyOnboardingDone)
            putBoolean("alpy_coach_seen", s.alpyCoachSeen)
            putString("alpy_brief_stay", s.alpyBriefStay)
            putString("alpy_brief_area", s.alpyBriefAreaId)
            putBoolean("game_played", s.gamePlayed)
            putString("alpy_stay", s.alpyStay?.let { json.encodeToString(it) })
            putString("alpy_brief_snapshot", s.briefSnapshot?.let { json.encodeToString(it) })
            putString("game_progress", json.encodeToString(s.game))
            putStringSet("notifications_off", s.notificationsOff)
            // settings of screens that no longer exist
            LEGACY_KEYS.forEach(::remove)
        }
    }

    private companion object {
        val LEGACY_KEYS = listOf(
            "onboarding_done", "trip_resort", "trip_start", "trip_days", "group_skills", "group_size",
            "notify_evening", "notify_morning", "demo_phase", "map_snowfall", "map_style", "map_winter_look",
            "alerts_powder", "alerts_safety",
        )
    }
}
