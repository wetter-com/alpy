package com.wetter.ski.feature.alpy.data

import com.wetter.ski.feature.planner.conditions.ConditionsRepository
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

/** An area's forecast and its day score for one day; [fetchedAt] for the Freshness line. */
data class AreaDay(
    val resort: Resort,
    val forecast: MountainForecast?,
    val score: DayScore?,
    val fetchedAt: LocalTime?,
)

/**
 * Ski areas with their forecast and day score (Alpy's own data, apart from the resorts' official data). The
 * forecasts come from wetter.com (`ncast` + `fcast`, HTTP-cached for offline use) and are kept for the process.
 */
class AlpyAreaRepository(
    private val planner: PlannerRepository,
    private val conditions: ConditionsRepository,
) {
    private val lock = Mutex()
    private val forecasts = mutableMapOf<String, Pair<MountainForecast?, LocalTime>>()

    fun areas(): List<Resort> = planner.resorts()

    fun area(id: String): Resort? = planner.resort(id)

    suspend fun day(resort: Resort, date: LocalDate): AreaDay {
        val (forecast, at) = forecast(resort)
        // closed for the season: no lift day, so nothing to score (no fake numbers, part-8)
        val inSeason = resort.seasonState(date) is SeasonState.Open
        val score = forecast?.takeIf { inSeason }
            ?.let { DayScoreCalculator.score(it, date, resort.liftsFrom, resort.liftsTo) }
        return AreaDay(resort, forecast, score, at)
    }

    suspend fun days(resorts: List<Resort>, date: LocalDate): List<AreaDay> = coroutineScope {
        resorts.map { async { day(it, date) } }.awaitAll()
    }

    private suspend fun forecast(resort: Resort): Pair<MountainForecast?, LocalTime> {
        lock.withLock { forecasts[resort.id] }?.let { if (it.first != null) return it }
        val loaded = conditions.forecast(resort) to LocalTime.now()
        lock.withLock { forecasts[resort.id] = loaded }
        return loaded
    }
}

/** The lift hours of a resort ("08:30" to "16:30"). */
val Resort.liftsFrom: LocalTime get() = time(openFrom, DEFAULT_FROM)
val Resort.liftsTo: LocalTime get() = time(openTo, DEFAULT_TO)

private fun time(value: String, fallback: LocalTime): LocalTime = try {
    LocalTime.parse(value)
} catch (_: DateTimeParseException) {
    fallback
}

private val DEFAULT_FROM: LocalTime = LocalTime.parse("08:30")
private val DEFAULT_TO: LocalTime = LocalTime.parse("16:30")
