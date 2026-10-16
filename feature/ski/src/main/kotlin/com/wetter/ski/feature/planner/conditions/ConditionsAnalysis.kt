package com.wetter.ski.feature.planner.conditions

import com.wetter.ski.feature.planner.data.LiftKind
import com.wetter.ski.feature.planner.data.LiftStatus
import java.time.LocalDate
import java.time.LocalTime

/** At least this much new snow within 48 hours is a powder alarm. */
const val POWDER_ALERT_CM = 15

/** Gusts from which gondolas and chairlifts may stop (wind hold); from [MOST_LIFTS_GUSTS] most lifts close. */
const val LIFT_HOLD_GUSTS_KMH = 60
const val MOST_LIFTS_GUSTS_KMH = 80

/** Fresh snow today and tomorrow: the powder alarm. [peakDate] is the day with most of it. */
data class PowderAlert(val totalCm: Int, val peakDate: LocalDate, val peakCm: Int)

/** The next day with new snow within a week, also below the alarm level. */
data class NextSnow(val date: LocalDate, val cm: Int)

enum class WindRisk { SOME_LIFTS, MOST_LIFTS }

/** Ski hours with strong gusts; [liftsAtRisk]: lifts of the resort that may stop, null when they are not known. */
data class WindHold(
    val date: LocalDate,
    val from: LocalTime,
    val until: LocalTime,
    val maxGustKmh: Int,
    val risk: WindRisk,
    val liftsAtRisk: Int? = null,
)

/** Snow line and how the snow changes over the day. */
data class SnowConditions(
    /** Snow falls above this altitude. */
    val snowLineM: Int?,
    /** Rain on the lower slopes, below this altitude (the snow line is above the resort's base). */
    val rainBelowM: Int?,
    /** From this time the snow turns soft (above +3 °C); null when it stays cold. */
    val softSnowFrom: LocalTime?,
)

enum class PackingTip { SUNSCREEN, LOW_LIGHT_GOGGLES, FACE_MASK, WARM_LAYERS, SHELL }

/** The best ski day of the coming week among a few resorts, with what makes it good. */
data class BestDay(
    val resortId: String,
    val date: LocalDate,
    val freshSnowCm: Int,
    val sunHours: Double,
    val gustsKmh: Int?,
)

/** The powder alarm when today and tomorrow bring at least [minimumCm] of new snow together. */
fun MountainForecast.powder(today: LocalDate, minimumCm: Int = POWDER_ALERT_CM): PowderAlert? {
    val coming = days.filter { it.date == today || it.date == today.plusDays(1) }
    val total = coming.sumOf { it.freshSnowCm }
    val peak = coming.maxByOrNull { it.freshSnowCm }
    return if (peak == null || total < minimumCm) null else PowderAlert(total, peak.date, peak.freshSnowCm)
}

fun MountainForecast.nextSnow(today: LocalDate, withinDays: Long = WEEK_DAYS): NextSnow? =
    days.firstOrNull { !it.date.isBefore(today) && it.date.isBefore(today.plusDays(withinDays)) && it.freshSnowCm > 0 }
        ?.let { NextSnow(it.date, it.freshSnowCm) }

/** Ski hours ([SKI_DAY]) of [date] with gusts that can stop lifts, merged into periods. */
fun MountainForecast.windHolds(date: LocalDate, lifts: List<LiftStatus> = emptyList()): List<WindHold> {
    val windy = hours.filter {
        it.time.toLocalDate() == date && it.time.toLocalTime() in SKI_DAY && (it.gustsKmh ?: 0) >= LIFT_HOLD_GUSTS_KMH
    }
    val periods = mutableListOf<MutableList<MountainHour>>()
    windy.forEach { hour ->
        val last = periods.lastOrNull()
        if (last != null && last.last().time.plusHours(1) == hour.time) last += hour else periods += mutableListOf(hour)
    }
    return periods.map { period ->
        val max = period.maxOf { it.gustsKmh ?: 0 }
        val risk = if (max >= MOST_LIFTS_GUSTS_KMH) WindRisk.MOST_LIFTS else WindRisk.SOME_LIFTS
        WindHold(
            date = date,
            from = period.first().time.toLocalTime(),
            until = period.last().time.toLocalTime().plusHours(1),
            maxGustKmh = max,
            risk = risk,
            liftsAtRisk = lifts.takeIf { it.isNotEmpty() }?.count { it.kind in risk.affectedKinds },
        )
    }
}

/** Gondolas, cable cars and chairs stop first in the wind; in a storm also the drag lifts. */
private val WindRisk.affectedKinds: Set<LiftKind>
    get() = when (this) {
        WindRisk.SOME_LIFTS -> setOf(LiftKind.GONDOLA, LiftKind.CABLE_CAR, LiftKind.CHAIR)
        WindRisk.MOST_LIFTS -> setOf(LiftKind.GONDOLA, LiftKind.CABLE_CAR, LiftKind.CHAIR, LiftKind.DRAG)
    }

fun MountainForecast.snowConditions(date: LocalDate, baseAltitude: Int): SnowConditions? {
    val day = day(date) ?: return null
    val rainBelow = day.snowLineM?.takeIf { it > baseAltitude && day.rainMm >= RAIN_MM }
    val soft = hours.firstOrNull {
        it.time.toLocalDate() == date &&
            it.time.toLocalTime() in SOFT_SNOW_HOURS &&
            (it.temperature ?: 0) >= SOFT_SNOW_C
    }?.time?.toLocalTime()
    return if (day.snowLineM == null && soft == null) null else SnowConditions(day.snowLineM, rainBelow, soft)
}

fun MountainDay.packingTips(): List<PackingTip> = buildList {
    if ((uvMax ?: 0) >= UV_SUNSCREEN) add(PackingTip.SUNSCREEN)
    if ((cloudsEighths ?: 0) >= FLAT_LIGHT_EIGHTHS || freshSnowCm > 0) add(PackingTip.LOW_LIGHT_GOGGLES)
    if ((windchillMin ?: 0) <= FACE_MASK_WINDCHILL_C) add(PackingTip.FACE_MASK)
    if ((tempMax ?: 0) <= WARM_LAYERS_C) add(PackingTip.WARM_LAYERS)
    if ((precProbability ?: 0) >= SHELL_PRECIPITATION_PERCENT) add(PackingTip.SHELL)
}

/**
 * The best day of the coming [horizonDays] among [forecasts] (by resort id): fresh snow (that day and the night
 * before) and sunshine count, strong gusts and likely precipitation count against it.
 */
fun bestDay(forecasts: Map<String, MountainForecast>, today: LocalDate, horizonDays: Long = WEEK_DAYS): BestDay? =
    forecasts.flatMap { (resortId, forecast) ->
        forecast.days.filter { !it.date.isBefore(today) && it.date.isBefore(today.plusDays(horizonDays)) }.map { day ->
            val snow = day.freshSnowCm + (forecast.day(day.date.minusDays(1))?.freshSnowCm ?: 0)
            BestDay(resortId, day.date, snow, day.sunHours, day.gustsKmh) to dayScore(day, snow)
        }
    }.maxByOrNull { it.second }?.first

@Suppress("MagicNumber") // weights of the ski-day score
private fun dayScore(day: MountainDay, freshSnowCm: Int): Double =
    minOf(freshSnowCm, 30) * 1.0 +
        day.sunHours * 1.5 -
        maxOf(0, (day.gustsKmh ?: 0) - 40) * 0.4 -
        (day.precProbability ?: 0) * 0.05

private const val WEEK_DAYS = 7L

@Suppress("MagicNumber") // lifts run about 08:00–16:00
private val SKI_DAY = LocalTime.of(8, 0)..LocalTime.of(16, 0)

@Suppress("MagicNumber") // the sun softens the snow late morning to afternoon
private val SOFT_SNOW_HOURS = LocalTime.of(10, 0)..LocalTime.of(16, 0)
private const val SOFT_SNOW_C = 3
private const val RAIN_MM = 0.5
private const val UV_SUNSCREEN = 5
private const val FLAT_LIGHT_EIGHTHS = 7
private const val FACE_MASK_WINDCHILL_C = -15
private const val WARM_LAYERS_C = -5
private const val SHELL_PRECIPITATION_PERCENT = 60
