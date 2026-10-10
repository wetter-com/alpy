package com.wetter.ski.feature.planner.widget

import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Resort
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** What the trip widget shows, worked out from the settings and planner data (no Android types, unit-tested). */
sealed interface TripWidgetContent {
    /** No trip, or the trip is over: invite to plan one. */
    data object NoTrip : TripWidgetContent

    /** Before the trip: days to go and the snow expected until then. */
    data class Countdown(val resort: Resort, val daysToGo: Long, val snowRange: String) : TripWidgetContent

    /** On a ski day of the trip: which day, and whether the plan still holds after the night. */
    data class SkiDay(
        val resort: Resort,
        val day: Int,
        val days: Int,
        val planStillHolds: Boolean,
        val leaveBy: String,
        val firstLift: String,
    ) : TripWidgetContent

    companion object {
        fun of(settings: PlannerSettings, repository: PlannerRepository, today: LocalDate): TripWidgetContent {
            val trip = settings.trip
            val resort = trip?.let { repository.resort(it.resortId) }
            if (trip == null || resort == null) return NoTrip
            val daysToGo = ChronoUnit.DAYS.between(today, trip.startDate)
            val day = (-daysToGo).toInt() + 1
            return when {
                daysToGo > 0 -> Countdown(resort, daysToGo, repository.snowBeforeTrip(resort.id, daysToGo))
                day <= trip.days -> {
                    val morning = repository.morningUpdate(resort.id)
                    val evening = repository.eveningBrief(resort.id)
                    SkiDay(resort, day, trip.days, morning.planStillHolds, morning.leaveBy, evening.firstLift)
                }
                else -> NoTrip
            }
        }
    }
}

/**
 * Resorts on the snow widget: the favourites with the most fresh snow first; without favourites the trip resort,
 * otherwise the live resorts with the most fresh snow.
 */
fun snowWidgetResorts(
    settings: PlannerSettings,
    repository: PlannerRepository,
    max: Int = SNOW_WIDGET_ROWS
): List<Resort> {
    val favourites = settings.favourites.mapNotNull(repository::resort)
    val chosen = favourites.ifEmpty {
        listOfNotNull(settings.trip?.resortId?.let(repository::resort)).ifEmpty {
            repository.resorts().filter { it.isLive }
        }
    }
    return chosen.sortedByDescending { it.newSnowCm }.take(max)
}

const val SNOW_WIDGET_ROWS = 3
