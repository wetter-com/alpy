package com.wetter.ski.feature.alpy.data

import com.wetter.ski.feature.planner.data.Resort
import java.time.DateTimeException
import java.time.LocalDate
import java.time.MonthDay
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * A ski area's winter season, the same days every year ("5 Dec to 12 Apr"). An area without season dates runs all
 * year (the glaciers) or has not published them: it is never shown as closed for the season (part-8: no fake state).
 */
data class Season(val from: MonthDay, val to: MonthDay) {

    /** Whether the lifts run on [date]; a season over the turn of the year (Dec to Apr) wraps. */
    fun isOpen(date: LocalDate): Boolean {
        val day = MonthDay.from(date)
        return if (from <= to) day in from..to else day >= from || day <= to
    }

    /** The first lift day on or after [date]: [date] itself while the season runs. */
    fun nextOpening(date: LocalDate): LocalDate {
        if (isOpen(date)) return date
        val thisYear = from.atYear(date.year)
        return if (thisYear.isBefore(date)) from.atYear(date.year + 1) else thisYear
    }

    companion object {
        private val STORED: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd")

        /** From the stored form ("12-05" and "04-12"); null when one of them is missing or not a date. */
        fun of(from: String?, to: String?): Season? {
            val start = monthDay(from)
            val end = monthDay(to)
            return if (start != null && end != null) Season(start, end) else null
        }

        /**
         * The stored form of a wetter.com season date ("2022-12-16T23:00:00Z", midnight in Central Europe given in
         * UTC, often from an earlier winter): the local day of the month, the year dropped.
         */
        fun stored(apiDate: String?): String? = try {
            apiDate?.let { OffsetDateTime.parse(it).plusHours(UTC_TO_LOCAL_HOURS).format(STORED) }
        } catch (_: DateTimeParseException) {
            null
        }

        private fun monthDay(value: String?): MonthDay? = try {
            value?.let { MonthDay.parse("--$it") }
        } catch (_: DateTimeException) {
            null
        }

        private const val UTC_TO_LOCAL_HOURS = 2L
    }
}

/** Where an area stands in its season on a day. */
sealed interface SeasonState {
    /** The lifts run (or the area has no season dates). */
    data object Open : SeasonState

    /** Closed for the season; [opens] is the first lift day. */
    data class Closed(val opens: LocalDate) : SeasonState
}

val Resort.season: Season? get() = Season.of(seasonFrom, seasonTo)

fun Resort.seasonState(date: LocalDate): SeasonState {
    val season = season ?: return SeasonState.Open
    return if (season.isOpen(date)) SeasonState.Open else SeasonState.Closed(season.nextOpening(date))
}
