package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.alpy.data.Season
import com.wetter.ski.feature.alpy.data.SeasonState
import com.wetter.ski.feature.alpy.data.seasonState
import com.wetter.ski.feature.planner.data.MockSkiData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

/** The season of a ski area: open over the turn of the year, the first lift day, the dates of the API. */
class SeasonTest {
    private val winter = Season(MonthDay.of(12, 5), MonthDay.of(4, 12))

    @Test
    fun `a winter season is open from its first to its last day over the turn of the year`() {
        assertFalse(winter.isOpen(LocalDate.of(2026, 11, 26)))
        assertTrue(winter.isOpen(LocalDate.of(2026, 12, 5)))
        assertTrue(winter.isOpen(LocalDate.of(2027, 1, 10)))
        assertTrue(winter.isOpen(LocalDate.of(2027, 4, 12)))
        assertFalse(winter.isOpen(LocalDate.of(2027, 4, 13)))
    }

    @Test
    fun `the first lift day is this winter's before the season and next winter's after it`() {
        assertEquals(LocalDate.of(2026, 12, 5), winter.nextOpening(LocalDate.of(2026, 11, 26)))
        assertEquals(LocalDate.of(2027, 12, 5), winter.nextOpening(LocalDate.of(2027, 4, 13)))
        assertEquals(LocalDate.of(2026, 12, 20), winter.nextOpening(LocalDate.of(2026, 12, 20)))
    }

    @Test
    fun `a season date of the API keeps its local day and drops the year`() {
        assertEquals("12-17", Season.stored("2022-12-16T23:00:00Z"))
        assertNull(Season.stored("next winter"))
        assertNull(Season.stored(null))
    }

    @Test
    fun `no season without both dates`() {
        assertEquals(winter, Season.of("12-05", "04-12"))
        assertNull(Season.of("12-05", null))
        assertNull(Season.of("13-40", "04-12"))
    }

    @Test
    fun `an area without season dates is never closed for the season`() {
        val glacier = MockSkiData.resorts.first { it.id == "hintertux" }
        val valley = MockSkiData.resorts.first { it.id == "hochzillertal" }
        val november = LocalDate.of(2026, 11, 26)

        assertEquals(SeasonState.Open, glacier.seasonState(november))
        assertEquals(SeasonState.Closed(LocalDate.of(2026, 12, 5)), valley.seasonState(november))
    }
}
