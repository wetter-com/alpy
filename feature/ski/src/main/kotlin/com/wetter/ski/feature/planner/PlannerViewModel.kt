package com.wetter.ski.feature.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiEvent
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.MapStyle
import com.wetter.ski.feature.planner.data.PickedSkiArea
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.offline.OfflineSync
import com.wetter.ski.feature.planner.offline.savedPlaceIds
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/** Phase of the user journey the Brief tab shows. */
enum class BriefPhase { GENERAL, COUNTDOWN, EVENING, MORNING, SKI_DAY }

/**
 * Shared state of the planner: settings (trip, group, notifications, favourites, demo clock) and the
 * mocked repository. Screens derive their content from these; nothing here does I/O except prefs.
 */
@Suppress("TooManyFunctions")
class PlannerViewModel(
    val repository: PlannerRepository,
    private val store: PlannerStore,
    private val scheduler: com.wetter.ski.feature.planner.notify.BriefScheduler,
    private val analytics: SkiAnalytics,
    offlineSync: OfflineSync,
) : ViewModel() {

    val settings: StateFlow<PlannerSettings> = store.settings

    /** When the saved places' data was last stored for offline use. */
    val offlineSavedAt: StateFlow<Long?> = offlineSync.lastSync

    init {
        // the saved places' data is kept for the mountain: on start, and right after a place is saved
        viewModelScope.launch {
            store.settings.map { it.savedPlaceIds() }.distinctUntilChanged().collectIndexed { index, _ ->
                offlineSync.schedule(placesChanged = index > 0)
            }
        }
    }

    fun resort(id: String?): Resort? = id?.let(repository::resort)

    fun tripResort(): Resort = resort(settings.value.trip?.resortId) ?: repository.resorts().first()

    fun phase(
        s: PlannerSettings,
        today: LocalDate = LocalDate.now(),
        now: LocalTime = LocalTime.now(),
    ): BriefPhase = briefPhase(s, today, now)

    fun completeOnboarding(trip: Trip?, group: Group?, evening: Boolean, morning: Boolean) {
        store.update {
            it.copy(onboardingDone = true, trip = trip, group = group, eveningBrief = evening, morningUpdate = morning)
        }
        scheduler.apply(evening, morning)
        track(
            if (trip == null) {
                PlannerEvents.onboardingSkipped()
            } else {
                PlannerEvents.onboardingCompleted(trip.resortId, trip.days, group?.size, evening || morning)
            },
        )
    }

    /** [source]: where the trip was planned, e.g. "resort_detail". */
    fun setTrip(trip: Trip?, source: String) {
        store.update { it.copy(trip = trip) }
        trip?.let {
            val startsIn = ChronoUnit.DAYS.between(LocalDate.now(), it.startDate)
            track(PlannerEvents.tripPlanned(it.resortId, it.days, startsIn, source))
        }
    }

    /** Keeps a ski area found in the wetter.com search, so the planner can use it for a trip. */
    fun rememberSkiArea(area: PickedSkiArea) = store.update {
        it.copy(
            pickedSkiAreas = it.pickedSkiAreas + (area.id to area)
        )
    }
    fun setGroup(group: Group?) = store.update { it.copy(group = group) }
    fun toggleFavourite(id: String) {
        store.toggleFavourite(id)
        track(PlannerEvents.favouriteChanged(id, id in settings.value.favourites))
    }

    /** The 3D map's falling snow on or off (remembered). */
    fun setMapSnowfall(on: Boolean) {
        store.update { it.copy(mapSnowfall = on) }
        track(PlannerEvents.mapLayerChanged("snowfall", on))
    }

    /** The 3D map's style: winter, natural or relief (remembered). */
    fun setMapStyle(style: MapStyle) {
        store.update { it.copy(mapStyle = style) }
        track(PlannerEvents.mapStyleChanged(style.key))
    }

    /** Snow and safety push alerts on or off (remembered; the alert job checks them on every run). */
    fun setAlerts(powder: Boolean = settings.value.powderAlerts, safety: Boolean = settings.value.safetyAlerts) {
        store.update { it.copy(powderAlerts = powder, safetyAlerts = safety) }
        track(PlannerEvents.alertsChanged(powder, safety))
    }

    fun onNotificationPermission(granted: Boolean) = track(PlannerEvents.notificationPermission(granted))

    /** Screens report user actions through here (see [PlannerEvents]). */
    fun track(event: SkiEvent) = analytics.trackEvent(event)
    fun setDemoPhase(phase: DemoPhase) = store.update { it.copy(demoPhase = phase) }

    fun setNotifications(
        evening: Boolean = settings.value.eveningBrief,
        morning: Boolean = settings.value.morningUpdate,
    ) {
        store.update { it.copy(eveningBrief = evening, morningUpdate = morning) }
        scheduler.apply(evening, morning)
    }

    fun sendSampleEveningBrief() = scheduler.sendNow(evening = true)
    fun sendSampleMorningUpdate() = scheduler.sendNow(evening = false)

    fun restartOnboarding() {
        store.reset()
        scheduler.apply(evening = false, morning = false) // no trip any more; onboarding schedules again
    }
}

/**
 * The ski day a brief talks about: the next day for the evening brief, today for the morning update and
 * the ski day, always kept inside the trip (the demo clock can show an evening brief on the trip day itself).
 */
fun briefDay(s: PlannerSettings, phase: BriefPhase, today: LocalDate): LocalDate {
    val trip = s.trip ?: return today
    val lastDay = trip.startDate.plusDays(trip.days - 1L)
    val wanted = if (phase == BriefPhase.EVENING) today.plusDays(1) else today
    return wanted.coerceIn(trip.startDate, lastDay)
}

/** Which journey phase the Brief tab shows for these settings at this moment. */
@Suppress("CyclomaticComplexMethod")
fun briefPhase(s: PlannerSettings, today: LocalDate, now: LocalTime): BriefPhase {
    val trip = s.trip ?: return BriefPhase.GENERAL
    return when (s.demoPhase) {
        DemoPhase.COUNTDOWN -> BriefPhase.COUNTDOWN
        DemoPhase.EVENING -> BriefPhase.EVENING
        DemoPhase.MORNING -> BriefPhase.MORNING
        DemoPhase.SKI_DAY -> BriefPhase.SKI_DAY
        DemoPhase.AUTO -> {
            val lastDay = trip.startDate.plusDays(trip.days - 1L)
            when {
                today.isBefore(trip.startDate.minusDays(1)) -> BriefPhase.COUNTDOWN
                today.isBefore(
                    trip.startDate
                ) -> if (now.hour >= EVENING_BRIEF_HOUR) BriefPhase.EVENING else BriefPhase.COUNTDOWN
                today.isAfter(lastDay) -> BriefPhase.GENERAL
                now.hour < MORNING_UPDATE_UNTIL_HOUR -> BriefPhase.MORNING
                now.hour >= EVENING_BRIEF_HOUR && today.isBefore(lastDay) -> BriefPhase.EVENING
                else -> BriefPhase.SKI_DAY
            }
        }
    }
}

/** From this hour the evening brief replaces the day's view. */
private const val EVENING_BRIEF_HOUR = 17

/** Until this hour a ski day starts with the morning update. */
private const val MORNING_UPDATE_UNTIL_HOUR = 10
