package com.wetter.ski.feature.planner.conditions

import com.wetter.ski.core.network.model.DailyForecastDto
import com.wetter.ski.core.network.model.FcastNearbyDto
import com.wetter.ski.core.network.model.ForecastDto
import com.wetter.ski.core.network.model.ForecastHourlyDto
import com.wetter.ski.core.network.model.ForecastSummaryDto
import com.wetter.ski.core.network.model.GustsDto
import com.wetter.ski.core.network.model.NcastNearbyDto
import com.wetter.ski.core.network.model.SummaryWindDto
import com.wetter.ski.feature.planner.data.LiftKind
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Trip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/** Powder alarm, wind holds, snow line, packing tips, best day and the alert days, from wetter.com forecasts. */
class ConditionsAnalysisTest {
    private val today = LocalDate.of(2026, 1, 10)

    private fun day(offset: Long, snow: Int = 0, sun: Double = 0.0, gusts: Int = 20, rain: Double = 0.0) = MountainDay(
        date = today.plusDays(offset),
        freshSnowCm = snow,
        sunHours = sun,
        gustsKmh = gusts,
        snowLineM = 1100,
        rainMm = rain,
    )

    private fun hours(gusts: List<Int>, temperatures: List<Int> = gusts.map { -5 }) = gusts.indices.map { i ->
        MountainHour(today.atTime(8 + i, 0), temperature = temperatures[i], gustsKmh = gusts[i])
    }

    @Test
    fun `fresh snow today and tomorrow of 15 cm or more is a powder alarm`() {
        val forecast = MountainForecast(listOf(day(0, snow = 6), day(1, snow = 10), day(2, snow = 30)), emptyList())

        assertEquals(PowderAlert(16, today.plusDays(1), 10), forecast.powder(today))
        assertNull(MountainForecast(listOf(day(0, snow = 6), day(1, snow = 8)), emptyList()).powder(today))
    }

    @Test
    fun `the next snow is the first snowy day of the week`() {
        val forecast = MountainForecast(listOf(day(0), day(1), day(3, snow = 4), day(9, snow = 20)), emptyList())

        assertEquals(NextSnow(today.plusDays(3), 4), forecast.nextSnow(today))
        assertNull(MountainForecast(listOf(day(0), day(9, snow = 20)), emptyList()).nextSnow(today))
    }

    @Test
    fun `strong gusts in ski hours make wind holds, merged per period`() {
        val lifts = listOf(
            LiftStatus("Gondola", LiftKind.GONDOLA, LiftState.OPEN, ""),
            LiftStatus("Chair", LiftKind.CHAIR, LiftState.OPEN, ""),
            LiftStatus("Drag", LiftKind.DRAG, LiftState.OPEN, ""),
        )
        // 08 … 16 h
        val forecast = MountainForecast(listOf(day(0)), hours(listOf(30, 62, 70, 40, 40, 85, 81, 30, 30)))

        val holds = forecast.windHolds(today, lifts)

        assertEquals(2, holds.size)
        assertEquals(WindHold(today, LocalTime.of(9, 0), LocalTime.of(11, 0), 70, WindRisk.SOME_LIFTS, 2), holds[0])
        assertEquals(WindHold(today, LocalTime.of(13, 0), LocalTime.of(15, 0), 85, WindRisk.MOST_LIFTS, 3), holds[1])
        assertEquals(emptyList<WindHold>(), forecast.windHolds(today.plusDays(1)))
    }

    @Test
    fun `rain on the lower slopes and soft snow in the afternoon`() {
        val warmAfternoon = hours(List(9) { 20 }, temperatures = listOf(-2, -1, 0, 1, 2, 4, 5, 3, 1))
        val forecast = MountainForecast(listOf(day(0, rain = 2.0)), warmAfternoon)

        val snow = forecast.snowConditions(today, baseAltitude = 600)

        assertEquals(SnowConditions(1100, 1100, LocalTime.of(13, 0)), snow)
        assertEquals(
            SnowConditions(1100, null, null),
            MountainForecast(listOf(day(0)), hours(List(9) { 20 })).snowConditions(today, baseAltitude = 1300),
        )
    }

    @Test
    fun `packing tips follow UV, light, cold and precipitation`() {
        val sunnyCold = MountainDay(today, uvMax = 6, cloudsEighths = 1, windchillMin = -20, tempMax = -8)
        val greySnowy = MountainDay(today, freshSnowCm = 5, cloudsEighths = 8, precProbability = 80, tempMax = 0)

        assertEquals(
            listOf(PackingTip.SUNSCREEN, PackingTip.FACE_MASK, PackingTip.WARM_LAYERS),
            sunnyCold.packingTips(),
        )
        assertEquals(listOf(PackingTip.LOW_LIGHT_GOGGLES, PackingTip.SHELL), greySnowy.packingTips())
    }

    @Test
    fun `the best day weighs fresh snow and sun against wind`() {
        val a = MountainForecast(listOf(day(0, sun = 8.0, gusts = 90), day(1, sun = 3.0)), emptyList())
        val b = MountainForecast(listOf(day(1, snow = 15), day(2, sun = 8.0)), emptyList())

        val best = bestDay(mapOf("a" to a, "b" to b), today)

        assertEquals(BestDay("b", today.plusDays(2), 0, 8.0, 20), best?.copy(freshSnowCm = 0))
        assertEquals(15, best?.freshSnowCm) // the night before counts
    }

    @Test
    fun `safety alerts look at today or tomorrow only while they are trip days`() {
        val trip = PlannerSettings(trip = Trip("zermatt", today.plusDays(1), days = 2))

        assertEquals(today.plusDays(1), alertDay(trip, today))
        assertEquals(today.plusDays(2), alertDay(trip, today.plusDays(2)))
        assertNull(alertDay(trip, today.minusDays(3)))
        assertNull(alertDay(PlannerSettings(), today))
    }

    @Test
    fun `ncast days come first, fcast adds the later days`() {
        fun daily(date: String, snow: Double, hourly: List<ForecastHourlyDto> = emptyList()) = DailyForecastDto(
            date = "${date}T00:00:00+01:00",
            summary = ForecastSummaryDto(
                from = date,
                to = date,
                freshSnow = snow,
                wind = SummaryWindDto(gusts = GustsDto(value = 61.4)),
            ),
            hourly = hourly,
        )
        val hour = ForecastHourlyDto(date = "2026-01-10T13:00:00+01:00", from = "", to = "")
        val ncast = NcastNearbyDto(
            forecast = ForecastDto(listOf(daily("2026-01-10", 5.0, listOf(hour)), daily("2026-01-11", 3.0))),
        )
        val fcast = FcastNearbyDto(forecast = ForecastDto(listOf(daily("2026-01-11", 99.0), daily("2026-01-12", 7.0))))

        val forecast = MountainForecast.from(ncast, fcast)!!

        assertEquals(listOf(5, 3, 7), forecast.days.map { it.freshSnowCm })
        assertEquals(61, forecast.days.first().gustsKmh)
        assertEquals(today.atTime(13, 0), forecast.hours.single().time)
        assertNull(MountainForecast.from(null, null))
    }
}
