package com.wetter.ski.feature.alpy.data

import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.conditions.MountainHour
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

/** Great 7 to 10, Good 4 to 6.9, Poor below 4 (placeholders until the scoring is defined, kit/day-score.md). */
enum class ScoreBand {
    GREAT, GOOD, POOR;

    companion object {
        fun of(score: Double): ScoreBand = when {
            score >= GREAT_FROM -> GREAT
            score >= GOOD_FROM -> GOOD
            else -> POOR
        }
    }
}

/** One hour of the day strip (07 to 18): [hour] is its start. */
/** One hour of the strip; [lifts] false before the first and after the last lift (drawn red at the poor height). */
data class HourScore(val hour: Int, val score: Double, val band: ScoreBand, val lifts: Boolean = true)

/**
 * Tomorrow's (or today's) ski day at an area: the day score over the lift hours, the hours 07 to 18 and the best
 * window. [bestFrom] to [bestTo] are hours ("08 to 13": 08:00 to 13:00); null when no hour is good.
 */
data class DayScore(
    val date: LocalDate,
    val value: Double,
    val hours: List<HourScore>,
    val bestFrom: Int?,
    val bestTo: Int?,
) {
    val band: ScoreBand get() = ScoreBand.of(value)

    /** "8.2": one decimal, as on the markers. */
    val label: String get() = "%.1f".format(java.util.Locale.ROOT, value)
}

/**
 * The day score from wetter.com's hourly forecast. PLACEHOLDER formula until Falco defines the scoring (open point
 * in every SCREENS.md): every hour starts at 10 and loses points for cloud, precipitation, gusts, biting cold and
 * soft snow; the day is the mean of the lift hours. Pure, so it can be tuned with tests.
 */
object DayScoreCalculator {

    /** The day strip: one segment per hour, 07 to 18 (D168). */
    val STRIP_HOURS = FIRST_STRIP_HOUR..LAST_STRIP_HOUR

    private const val FIRST_STRIP_HOUR = 7
    private const val LAST_STRIP_HOUR = 18

    private const val MAX = 10.0
    private const val TENTHS = 10.0
    private const val MINUTES = 60.0
    private const val PERCENT = 100.0
    private const val CLEAR_EIGHTHS = 2
    private const val CLOUD_PENALTY = 0.55
    private const val PRECIPITATION_PENALTY = 4.0
    private const val CALM_GUSTS = 35
    private const val GUST_PENALTY = 0.09
    private const val BITING_COLD = -15
    private const val COLD_PENALTY = 0.15
    private const val SOFT_SNOW = 4
    private const val SOFT_PENALTY = 0.3

    /** Flat light and cold shade early and late in the winter day (the sun is low before 09 and after 15). */
    @Suppress("MagicNumber") // hour to penalty
    private val LIGHT_PENALTY = mapOf(7 to 3.5, 8 to 1.5, 15 to 1.0, 16 to 3.0, 17 to 6.5, 18 to 8.0)

    fun score(forecast: MountainForecast, date: LocalDate, liftsFrom: LocalTime, liftsTo: LocalTime): DayScore? {
        val byHour = forecast.hours.filter { it.start.toLocalDate() == date }.associateBy { it.start.hour }
        val from = liftsFrom.hour + liftsFrom.minute / MINUTES
        val to = liftsTo.hour + liftsTo.minute / MINUTES
        val hours = STRIP_HOURS.mapNotNull { h ->
            byHour[h]?.let {
                val score = hourScore(it)
                HourScore(h, score, ScoreBand.of(score), lifts = h + 1 > from && h < to)
            }
        }
        if (hours.size < STRIP_HOURS.count() / 2) return null
        val liftHours = hours.filter { it.lifts }.ifEmpty { hours }
        val value = (liftHours.map { it.score }.average() * TENTHS).roundToInt() / TENTHS
        // the best window lies in the lift hours
        val best = bestWindow(liftHours)
        return DayScore(date, value, hours, best?.first, best?.last?.plus(1))
    }

    /** One hour: 10 minus cloud, precipitation, gusts, cold and soft snow; 0 to 10. */
    fun hourScore(hour: MountainHour): Double {
        var score = MAX
        score -= ((hour.cloudsEighths ?: 0) - CLEAR_EIGHTHS).coerceAtLeast(0) * CLOUD_PENALTY
        score -= (hour.precProbability ?: 0) / PERCENT * PRECIPITATION_PENALTY
        score -= ((hour.gustsKmh ?: 0) - CALM_GUSTS).coerceAtLeast(0) * GUST_PENALTY
        score -= (BITING_COLD - (hour.windchill ?: hour.temperature ?: 0)).coerceAtLeast(0) * COLD_PENALTY
        score -= ((hour.temperature ?: 0) - SOFT_SNOW).coerceAtLeast(0) * SOFT_PENALTY
        score -= LIGHT_PENALTY[hour.start.hour] ?: 0.0
        return score.coerceIn(0.0, MAX)
    }

    /** The longest run of great hours, or of good ones when no hour is great. */
    private fun bestWindow(hours: List<HourScore>): IntRange? {
        val band = if (hours.any { it.band == ScoreBand.GREAT }) ScoreBand.GREAT else ScoreBand.GOOD
        val runs = mutableListOf<IntRange>()
        hours.filter { it.band == band }.forEach { h ->
            val last = runs.lastOrNull()
            if (last != null && last.last + 1 == h.hour) {
                runs[runs.lastIndex] = last.first..h.hour
            } else {
                runs += h.hour..h.hour
            }
        }
        return runs.maxByOrNull { it.count() }
    }
}

private const val GREAT_FROM = 7.0
private const val GOOD_FROM = 4.0
