package com.wetter.ski.feature.planner

import androidx.lifecycle.ViewModel
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.Trip
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.StateFlow

/** Phase of the user journey the Brief tab shows. */
enum class BriefPhase { GENERAL, COUNTDOWN, EVENING, MORNING, SKI_DAY }

/**
 * Shared state of the planner: settings (trip, group, notifications, favourites, demo clock) and the
 * mocked repository. Screens derive their content from these; nothing here does I/O except prefs.
 */
class PlannerViewModel(
    val repository: PlannerRepository,
    private val store: PlannerStore,
    private val scheduler: com.wetter.ski.feature.planner.notify.BriefScheduler,
) : ViewModel() {

    val settings: StateFlow<PlannerSettings> = store.settings

    fun resort(id: String?): Resort? = id?.let(repository::resort)

    fun tripResort(): Resort = resort(settings.value.trip?.resortId) ?: repository.resorts().first()

    fun phase(s: PlannerSettings, today: LocalDate = LocalDate.now(), now: LocalTime = LocalTime.now()): BriefPhase = briefPhase(s, today, now)

    fun completeOnboarding(trip: Trip?, group: Group?, evening: Boolean, morning: Boolean) {
        store.update { it.copy(onboardingDone = true, trip = trip, group = group, eveningBrief = evening, morningUpdate = morning) }
        scheduler.apply(evening, morning)
    }

    fun setTrip(trip: Trip?) = store.update { it.copy(trip = trip) }
    fun setGroup(group: Group?) = store.update { it.copy(group = group) }
    fun toggleFavourite(id: String) = store.toggleFavourite(id)
    fun setDemoPhase(phase: DemoPhase) = store.update { it.copy(demoPhase = phase) }

    fun setNotifications(evening: Boolean = settings.value.eveningBrief, morning: Boolean = settings.value.morningUpdate) {
        store.update { it.copy(eveningBrief = evening, morningUpdate = morning) }
        scheduler.apply(evening, morning)
    }

    fun sendSampleEveningBrief() = scheduler.sendNow(evening = true)
    fun sendSampleMorningUpdate() = scheduler.sendNow(evening = false)

    fun restartOnboarding() = store.reset()
}

/** Which journey phase the Brief tab shows for these settings at this moment. */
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
                today.isBefore(trip.startDate) -> if (now.hour >= 17) BriefPhase.EVENING else BriefPhase.COUNTDOWN
                today.isAfter(lastDay) -> BriefPhase.GENERAL
                now.hour < 10 -> BriefPhase.MORNING
                now.hour >= 17 && today.isBefore(lastDay) -> BriefPhase.EVENING
                else -> BriefPhase.SKI_DAY
            }
        }
    }
}
