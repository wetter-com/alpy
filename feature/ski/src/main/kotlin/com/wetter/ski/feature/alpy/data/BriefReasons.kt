package com.wetter.ski.feature.alpy.data

import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.conditions.MountainHour
import java.time.LocalDate
import java.time.LocalTime

/** What a reason is about; the picture and the words follow it (kit/why-rows.md). */
enum class ReasonKind { SNOW, SUN, WIND, CLOUD, RAIN }

/** When a reason holds on the lift day: all day, until an hour or from an hour. */
enum class ReasonTime { ALL_DAY, UNTIL, FROM }

/**
 * One reason behind a day score ("From 13:00 · wind at the top", "15 cm · fresh snow"): [hour] for
 * [ReasonTime.UNTIL] and [ReasonTime.FROM], [amount] the centimetres of fresh snow. [good] is the tone screen readers
 * hear ("Good:", "Caution:"); it is never drawn as a colour.
 */
data class Reason(
    val kind: ReasonKind,
    val time: ReasonTime = ReasonTime.ALL_DAY,
    val hour: Int? = null,
    val amount: Int? = null,
    val good: Boolean = false,
)

/** What to bring ("Before you go"): against the cold with the felt temperature, or against the sun. */
sealed interface PackItem {
    data class Cold(val feelsLike: Int) : PackItem

    data object Sun : PackItem
}

/**
 * The plain reasons of the brief and Home, read from wetter.com's hourly forecast for the lift hours. PLACEHOLDER
 * rules next to the placeholder day score (the scoring is an open point of every SCREENS.md); pure, tuned by tests.
 */
object BriefReasons {
    private const val SUNNY_EIGHTHS = 3
    private const val STRONG_GUSTS = 50
    private const val FRESH_SNOW_CM = 5
    private const val RAIN_MM = 0.3
    private const val RAIN_ABOVE = 1
    private const val COLD_FEELS = -10
    private const val SUN_HOURS = 4.0
    private const val MAX_REASONS = 3

    /** The brief's "Why": what is good first (fresh snow, sun), then what to watch (wind, cloud, rain); at most 3. */
    fun reasons(forecast: MountainForecast, date: LocalDate, liftsFrom: LocalTime, liftsTo: LocalTime): List<Reason> {
        val hours = liftHours(forecast, date, liftsFrom, liftsTo)
        val snow = forecast.day(date)?.freshSnowCm?.takeIf { it >= FRESH_SNOW_CM }
            ?.let { Reason(ReasonKind.SNOW, amount = it, good = true) }
        return listOfNotNull(snow, sun(hours), wind(hours), rain(hours)).sortedByDescending { it.good }
            .take(MAX_REASONS)
    }

    /** The one reason of an area's row: what limits the day, else what makes it. */
    fun main(forecast: MountainForecast, date: LocalDate, liftsFrom: LocalTime, liftsTo: LocalTime): Reason? {
        val all = reasons(forecast, date, liftsFrom, liftsTo)
        return all.firstOrNull { !it.good } ?: all.firstOrNull()
    }

    /** "Before you go": the buff below −10° felt, sun cream from 4 h of sun. */
    fun pack(forecast: MountainForecast, date: LocalDate, liftsFrom: LocalTime, liftsTo: LocalTime): List<PackItem> {
        val hours = liftHours(forecast, date, liftsFrom, liftsTo)
        val feels = hours.mapNotNull { it.windchill ?: it.temperature }.minOrNull()
        val sunHours = forecast.day(date)?.sunHours ?: 0.0
        return listOfNotNull(
            feels?.takeIf { it <= COLD_FEELS }?.let(PackItem::Cold),
            PackItem.Sun.takeIf { sunHours >= SUN_HOURS },
        )
    }

    private fun liftHours(forecast: MountainForecast, date: LocalDate, from: LocalTime, to: LocalTime) =
        forecast.hours.filter { it.start.toLocalDate() == date && it.start.hour in from.hour until to.hour }

    private fun sun(hours: List<MountainHour>): Reason? {
        if (hours.isEmpty()) return null
        val sunny = hours.map { (it.cloudsEighths ?: 0) <= SUNNY_EIGHTHS }
        return when {
            sunny.all { it } -> Reason(ReasonKind.SUN, good = true)
            sunny.none { it } -> Reason(ReasonKind.CLOUD)
            sunny.first() -> {
                val turns = hours[sunny.indexOf(false)].start.hour
                Reason(ReasonKind.SUN, ReasonTime.UNTIL, turns, good = true)
            }
            else -> Reason(ReasonKind.CLOUD, ReasonTime.UNTIL, hours[sunny.indexOf(true)].start.hour)
        }
    }

    private fun wind(hours: List<MountainHour>): Reason? {
        val first = hours.indexOfFirst { (it.gustsKmh ?: 0) >= STRONG_GUSTS }
        return when {
            first < 0 -> null
            first == 0 -> Reason(ReasonKind.WIND)
            else -> Reason(ReasonKind.WIND, ReasonTime.FROM, hours[first].start.hour)
        }
    }

    private fun rain(hours: List<MountainHour>): Reason? {
        val wet = hours.map { it.precMm >= RAIN_MM && it.snowCm <= 0.0 && (it.temperature ?: 0) >= RAIN_ABOVE }
        val first = wet.indexOf(true)
        return when {
            first < 0 || wet.count { it } * 2 < wet.size -> null
            first == 0 -> Reason(ReasonKind.RAIN)
            else -> Reason(ReasonKind.RAIN, ReasonTime.FROM, hours[first].start.hour)
        }
    }
}

/** What changed for one of the user's areas since last evening's brief (Home Today's change card). */
data class BriefChange(val areaId: String, val was: Double, val now: Double, val briefTopPickId: String? = null) {
    val better: Boolean get() = now > was
}

/**
 * The change worth telling in the morning: the area of the brief whose day score moved the most, when it changed its
 * band (Great, Good, Poor) or moved by a whole point. Null when nothing did: Home then shows no change card.
 */
fun briefChange(snapshot: BriefSnapshot?, today: LocalDate, now: Map<String, Double>): BriefChange? {
    if (snapshot == null || snapshot.day != today.toEpochDay()) return null
    return snapshot.scores.mapNotNull { (id, was) -> now[id]?.let { BriefChange(id, was, it, snapshot.topPickId) } }
        .filter { ScoreBand.of(it.was) != ScoreBand.of(it.now) || kotlin.math.abs(it.was - it.now) >= WHOLE_POINT }
        .maxByOrNull { kotlin.math.abs(it.was - it.now) }
}

private const val WHOLE_POINT = 1.0
