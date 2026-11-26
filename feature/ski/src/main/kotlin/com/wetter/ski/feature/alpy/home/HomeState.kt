package com.wetter.ski.feature.alpy.home

import com.wetter.ski.feature.alpy.area.Avalanche
import com.wetter.ski.feature.alpy.area.BRIEF_TIME
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.BriefChange
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.SeasonState
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.data.seasonState
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.planner.conditions.WeatherWarning
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.Resort
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeParseException

/** One of the user's areas that is closed for the season, with its first lift day. */
data class ClosedArea(val resort: Resort, val opens: LocalDate)

/** The valley lift's last ride down today (Home on the mountain): the ring is the lift's day, [left] what remains. */
data class LastLift(val lift: String, val time: LocalTime, val from: LocalTime, val left: Duration) {
    /** The share of the lift's day that is left, 0 to 1. */
    val share: Float
        get() {
            val day = Duration.between(from, time).toMinutes().coerceAtLeast(1)
            return (left.toMinutes().toFloat() / day).coerceIn(0f, 1f)
        }

    /** Under 30 minutes the ring and its number turn red (part-5 `live`). */
    val soon: Boolean get() = left.toMinutes() < SOON_MINUTES

    private companion object {
        const val SOON_MINUTES = 30
    }
}

/**
 * Home (parts 4 to 6 and 8): the user's areas for the chosen day and what the top of the page needs. [areas] holds
 * every area of the app with its day; everything shown is derived from it, the favourites and the clock ([now]).
 */
data class HomeUiState(
    val day: MapDay = MapDay.TOMORROW,
    val loading: Boolean = true,
    val now: LocalDateTime = LocalDateTime.now(),
    val areas: List<AreaDay> = emptyList(),
    val favourites: Set<String> = emptySet(),
    /** Where the user stays; null until it is set ("Set your stay"). */
    val stay: String? = null,
    val briefOn: Boolean = false,
    /** The area the brief was started from: where the user skis on a ski day (open point of part-5). */
    val briefAreaId: String? = null,
    /** The official warnings for the area that leads the page: null while loading. */
    val avalanche: Avalanche? = null,
    val warnings: List<WeatherWarning> = emptyList(),
    val change: BriefChange? = null,
) {
    val date: LocalDate get() = now.toLocalDate().plusDays(if (day == MapDay.TOMORROW) 1 else 0)

    private val yours: List<AreaDay> get() = areas.filter { it.resort.id in favourites }

    /**
     * The answer: the best of the user's open areas; with none of them open or scored, the best open area of all
     * (off-season: the open glacier, D274). Null when no area has a day score.
     */
    val topPick: AreaDay?
        get() = best(yours.filter { it.open() }) ?: best(areas.filter { it.open() })

    /** The user's other open areas, best first; the top pick is not repeated (QA Q9). */
    val others: List<AreaDay>
        get() = yours.filter { it.open() && it.resort.id != topPick?.resort?.id }
            .sortedByDescending { it.score?.value ?: -1.0 }

    /** The user's areas that are closed for the season, soonest first. */
    val closed: List<ClosedArea>
        get() = yours.mapNotNull { day ->
            (day.resort.seasonState(date) as? SeasonState.Closed)?.let { ClosedArea(day.resort, it.opens) }
        }.sortedBy { it.opens }

    /** Every one of the user's areas is closed for the season: the brief pauses (part-8 `offseason-home`). */
    val offSeason: Boolean get() = yours.isNotEmpty() && closed.size == yours.size

    /** The user's areas not worth the day ("Skip tomorrow" in the brief). */
    val skip: List<AreaDay> get() = others.filter { it.score?.band == ScoreBand.POOR }

    /** The brief for tomorrow is out (19:00) and can be opened. */
    val briefReady: Boolean get() = briefOn && !offSeason && !now.toLocalTime().isBefore(BRIEF_TIME)

    /** Where the user skis today, while its lifts run: Home turns into Home on the mountain (part-5 `live`). */
    val skiing: Resort?
        get() {
            val resort = areas.firstOrNull { it.resort.id == briefAreaId }?.resort?.takeIf { briefOn }
            val time = now.toLocalTime()
            val running = resort != null && resort.seasonState(now.toLocalDate()) is SeasonState.Open &&
                !time.isBefore(resort.liftsFrom) && time.isBefore(resort.liftsTo)
            return resort.takeIf { day == MapDay.TODAY && running }
        }

    /** The lifts that are closed where the user skis; they lead Home while skiing. */
    val closures: List<LiftStatus> get() = skiing?.lifts.orEmpty().filter { it.state == LiftState.CLOSED }

    val lastLift: LastLift?
        get() = skiing?.let { resort ->
            val lift = resort.lifts.firstOrNull { it.lastLiftHome != null }
            val last = parseTime(lift?.lastLiftHome)
            if (lift == null || last == null) {
                null
            } else {
                val left = Duration.between(now.toLocalTime(), last)
                LastLift(lift.name, last, resort.liftsFrom, left).takeIf { !left.isNegative }
            }
        }

    /** The area the official warnings are for: where the user skis, else the top pick. */
    val warningArea: Resort? get() = skiing ?: topPick?.resort

    private fun AreaDay.open() = resort.seasonState(date) is SeasonState.Open

    private fun best(days: List<AreaDay>): AreaDay? =
        days.filter { it.score != null }.maxByOrNull { it.score?.value ?: 0.0 }

    private fun parseTime(value: String?): LocalTime? = try {
        value?.let(LocalTime::parse)
    } catch (_: DateTimeParseException) {
        null
    }
}
