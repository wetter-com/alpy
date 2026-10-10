package com.wetter.ski.feature.planner.widget

import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Resort
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** What the trip widget shows, worked out from the settings and planner data (no Android types, unit-tested). */
sealed interface TripWidgetContent {
    /** No trip, or the trip is over: invite to plan one, with where the fresh snow is right now. */
    data class NoTrip(val freshSnow: List<Resort>) : TripWidgetContent

    /** Before the trip: days to go, the snow expected until then and the plan for the first day. */
    data class Countdown(
        val resort: Resort,
        val daysToGo: Long,
        val startDate: LocalDate,
        val tripDays: Int,
        val snowRange: String,
        val plan: EveningBrief,
    ) : TripWidgetContent

    /** On a ski day of the trip: which day, whether the plan still holds after the night, and the day's plan. */
    data class SkiDay(
        val resort: Resort,
        val day: Int,
        val days: Int,
        val planStillHolds: Boolean,
        val leaveBy: String,
        val plan: EveningBrief,
    ) : TripWidgetContent

    companion object {
        const val FRESH_SNOW_CHIPS = 3

        fun of(settings: PlannerSettings, repository: PlannerRepository, today: LocalDate): TripWidgetContent {
            val trip = settings.trip
            val resort = trip?.let { repository.resort(it.resortId) }
            if (trip == null || resort == null) return noTrip(repository)
            val daysToGo = ChronoUnit.DAYS.between(today, trip.startDate)
            val day = (-daysToGo).toInt() + 1
            val plan = repository.eveningBrief(resort.id)
            return when {
                daysToGo > 0 -> Countdown(
                    resort,
                    daysToGo,
                    trip.startDate,
                    trip.days,
                    repository.snowBeforeTrip(resort.id, daysToGo),
                    plan,
                )
                day <= trip.days -> {
                    val morning = repository.morningUpdate(resort.id)
                    SkiDay(resort, day, trip.days, morning.planStillHolds, morning.leaveBy, plan)
                }
                else -> noTrip(repository)
            }
        }

        private fun noTrip(repository: PlannerRepository) =
            NoTrip(repository.nearbySnow().mapNotNull { repository.resort(it.resortId) }.take(FRESH_SNOW_CHIPS))
    }
}

/**
 * Resorts on the snow widget: the favourites with the most fresh snow first (without favourites the trip resort),
 * then, to fill the widget, the other live resorts with the most fresh snow.
 */
fun snowWidgetResorts(
    settings: PlannerSettings,
    repository: PlannerRepository,
    max: Int = SNOW_WIDGET_ROWS
): List<Resort> {
    val favourites = settings.favourites.mapNotNull(repository::resort).sortedByDescending { it.newSnowCm }
    val mine = favourites.ifEmpty { listOfNotNull(settings.trip?.resortId?.let(repository::resort)) }
    val more = repository.resorts().filter { it.isLive && mine.none { m -> m.id == it.id } }
        .sortedByDescending { it.newSnowCm }
    return (mine + more).take(max)
}

/** Rows of the large snow widget; the medium one shows three. */
const val SNOW_WIDGET_ROWS = 4
