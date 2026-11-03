package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.alpy.data.DayScoreCalculator
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.SolarPosition
import com.wetter.ski.feature.alpy.data.distanceKm
import com.wetter.ski.feature.planner.conditions.MountainDay
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.conditions.MountainHour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Alpy's own data: the placeholder day score, the sun's position, distances. */
class AlpyDataTest {
    private val date = LocalDate.of(2026, 12, 19)

    /** Hours are stored by their end ("date" of the API), so 07:00 to 08:00 ends at 08:00. */
    private fun hour(start: Int, clouds: Int = 0, gusts: Int = 20, temp: Int = -5, precip: Int = 0) =
        MountainHour(
            date.atTime(start, 0).plusHours(1),
            temperature = temp,
            gustsKmh = gusts,
            cloudsEighths = clouds,
            precProbability = precip,
            windchill = temp
        )

    @Test
    fun `a clear calm day is great in the lift hours and poor at dusk`() {
        val forecast = MountainForecast(listOf(MountainDay(date)), (7..18).map { hour(it) })

        val score = DayScoreCalculator.score(forecast, date, LocalTime.of(8, 30), LocalTime.of(16, 30))!!

        assertEquals(12, score.hours.size)
        assertEquals(ScoreBand.GREAT, score.band)
        assertEquals(ScoreBand.POOR, score.hours.last().band)
        assertEquals(8 to 17, score.bestFrom to score.bestTo)
    }

    @Test
    fun `clouds, gusts and precipitation lower an hour, never below 0`() {
        val calm = DayScoreCalculator.hourScore(hour(11))
        val stormy = DayScoreCalculator.hourScore(hour(11, clouds = 8, gusts = 90, precip = 100))

        assertEquals(10.0, calm, 0.01)
        assertTrue(stormy < 4)
        assertTrue(stormy >= 0)
    }

    @Test
    fun `without enough hours there is no day score`() {
        val forecast = MountainForecast(listOf(MountainDay(date)), listOf(hour(9), hour(10)))

        assertNull(DayScoreCalculator.score(forecast, date, LocalTime.of(8, 30), LocalTime.of(16, 30)))
    }

    @Test
    fun `the winter sun at noon in Tyrol stands low in the south`() {
        val noon = ZonedDateTime.of(2026, 12, 21, 12, 15, 0, 0, ZoneId.of("Europe/Vienna"))

        val sun = SolarPosition.at(47.27, 11.82, noon)

        assertEquals(180.0, sun.azimuth, 3.0)
        assertEquals(19.3, sun.altitude, 1.0)
        assertTrue(SolarPosition.at(47.27, 11.82, noon.withHour(7)).altitude < 0)
    }

    @Test
    fun `distance between two villages`() {
        assertEquals(8, distanceKm(47.2833, 11.8667, 47.35, 11.85))
    }
}
