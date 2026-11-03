package com.wetter.ski.feature.planner.data

import android.content.Context
import androidx.core.content.edit
import com.wetter.ski.feature.planner.widget.PlannerWidgets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.time.LocalDate

/** Journey phase the Brief tab shows. [AUTO] derives it from the trip date and the clock. */
enum class DemoPhase { AUTO, COUNTDOWN, EVENING, MORNING, SKI_DAY }

data class PlannerSettings(
    val onboardingDone: Boolean = false,
    val trip: Trip? = null,
    val group: Group? = null,
    val eveningBrief: Boolean = true,
    val morningUpdate: Boolean = true,
    val favourites: Set<String> = emptySet(),
    val demoPhase: DemoPhase = DemoPhase.AUTO,
    /** Ski areas picked through the wetter.com search, by id. */
    val pickedSkiAreas: Map<String, PickedSkiArea> = emptyMap(),
    /** 3D map look: falling snow over the map, and the map style. */
    val mapSnowfall: Boolean = true,
    val mapStyle: MapStyle = MapStyle.WINTER,
    /** Push alerts: powder alarm at saved resorts; wind holds, avalanche danger and warnings at the trip's resort. */
    val powderAlerts: Boolean = true,
    val safetyAlerts: Boolean = true,
    /** Alpy onboarding (stories, privacy, favourite areas) done, and the one-time map explainer seen. */
    val alpyOnboardingDone: Boolean = false,
    val alpyCoachSeen: Boolean = false,
    /** The ski brief (design/alpy row 3): where the user stays, and the area it was started from; null = off. */
    val alpyBriefStay: String? = null,
    val alpyBriefAreaId: String? = null,
)

/**
 * Local persistence of the planner set-up (SharedPreferences). [initial] replaces what is stored, for previews and
 * tests.
 */
class PlannerStore(context: Context, initial: PlannerSettings? = null) {
    private val appContext = context.applicationContext
    private val prefs = context.getSharedPreferences("ski_planner", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val _settings = MutableStateFlow(initial ?: read())
    val settings: StateFlow<PlannerSettings> = _settings.asStateFlow()

    fun update(transform: (PlannerSettings) -> PlannerSettings) {
        _settings.update(transform)
        write(_settings.value)
        PlannerWidgets.refresh(appContext)
    }

    fun toggleFavourite(resortId: String) = update {
        it.copy(favourites = if (resortId in it.favourites) it.favourites - resortId else it.favourites + resortId)
    }

    fun reset() {
        prefs.edit { clear() }
        _settings.value = PlannerSettings()
        PlannerWidgets.refresh(appContext)
    }

    private fun read(): PlannerSettings {
        val tripResort = prefs.getString("trip_resort", null)
        val trip = tripResort?.let {
            Trip(
                it,
                LocalDate.ofEpochDay(prefs.getLong("trip_start", LocalDate.now().plusDays(1).toEpochDay())),
                prefs.getInt("trip_days", 1)
            )
        }
        val skills = prefs.getStringSet("group_skills", null)
        val group = skills?.let { s ->
            Group(
                prefs.getInt("group_size", 2),
                s.mapNotNull { runCatching { SkillLevel.valueOf(it) }.getOrNull() }.toSet()
            )
        }
        return PlannerSettings(
            onboardingDone = prefs.getBoolean("onboarding_done", false),
            trip = trip,
            group = group,
            eveningBrief = prefs.getBoolean("notify_evening", true),
            morningUpdate = prefs.getBoolean("notify_morning", true),
            favourites = prefs.getStringSet("favourites", null) ?: MockSkiData.resorts.filter {
                it.isFavourite
            }.map { it.id }.toSet(),
            demoPhase = runCatching {
                DemoPhase.valueOf(prefs.getString("demo_phase", "AUTO")!!)
            }.getOrDefault(DemoPhase.AUTO),
            pickedSkiAreas = prefs.getString("picked_ski_areas", null)
                ?.let { runCatching { json.decodeFromString<List<PickedSkiArea>>(it) }.getOrNull() }
                .orEmpty()
                .associateBy { it.id },
            mapSnowfall = prefs.getBoolean("map_snowfall", true),
            mapStyle = MapStyle.stored(prefs.getString("map_style", null), prefs.getBoolean("map_winter_look", true)),
            powderAlerts = prefs.getBoolean("alerts_powder", true),
            safetyAlerts = prefs.getBoolean("alerts_safety", true),
            alpyOnboardingDone = prefs.getBoolean("alpy_onboarding_done", false),
            alpyCoachSeen = prefs.getBoolean("alpy_coach_seen", false),
            alpyBriefStay = prefs.getString("alpy_brief_stay", null),
            alpyBriefAreaId = prefs.getString("alpy_brief_area", null),
        )
    }

    private fun write(s: PlannerSettings) {
        prefs.edit {
            putBoolean("onboarding_done", s.onboardingDone)
            putString("picked_ski_areas", json.encodeToString(s.pickedSkiAreas.values.toList()))
            if (s.trip != null) {
                putString(
                    "trip_resort",
                    s.trip.resortId
                )
                putLong("trip_start", s.trip.startDate.toEpochDay())
                putInt("trip_days", s.trip.days)
            } else {
                remove("trip_resort")
                remove("trip_start")
                remove("trip_days")
            }
            if (s.group != null) {
                putStringSet("group_skills", s.group.skills.map { it.name }.toSet())
                putInt("group_size", s.group.size)
            } else {
                remove("group_skills")
                remove("group_size")
            }
            putBoolean("notify_evening", s.eveningBrief)
            putBoolean("notify_morning", s.morningUpdate)
            putStringSet("favourites", s.favourites)
            putString("demo_phase", s.demoPhase.name)
            putBoolean("map_snowfall", s.mapSnowfall)
            putString("map_style", s.mapStyle.key)
            putBoolean("alerts_powder", s.powderAlerts)
            putBoolean("alerts_safety", s.safetyAlerts)
            putBoolean("alpy_onboarding_done", s.alpyOnboardingDone)
            putBoolean("alpy_coach_seen", s.alpyCoachSeen)
            putString("alpy_brief_stay", s.alpyBriefStay)
            putString("alpy_brief_area", s.alpyBriefAreaId)
            remove("map_winter_look")
        }
    }
}
