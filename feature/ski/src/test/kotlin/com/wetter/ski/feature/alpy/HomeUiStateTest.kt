package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.DayScore
import com.wetter.ski.feature.alpy.home.ClosedArea
import com.wetter.ski.feature.alpy.home.HomeUiState
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.planner.data.MockSkiData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/** What Home shows by day, season and time: the top pick, the user's areas, the brief, Home on the mountain. */
class HomeUiStateTest {
    private fun resort(id: String) = MockSkiData.resorts.first { it.id == id }

    private fun day(id: String, date: LocalDate, score: Double?) = AreaDay(
        resort(id),
        forecast = null,
        score = score?.let { DayScore(date, it, emptyList(), null, null) },
        fetchedAt = null,
    )

    @Test
    fun `off-season the open glacier leads and the user's areas show when they open`() {
        val now = LocalDateTime.of(2026, 11, 26, 19, 30)
        val tomorrow = now.toLocalDate().plusDays(1)
        val state = HomeUiState(
            day = MapDay.TOMORROW,
            now = now,
            areas = listOf(day("hochzillertal", tomorrow, null), day("hintertux", tomorrow, 8.4)),
            favourites = setOf("hochzillertal"),
            briefOn = true,
        )

        assertEquals("hintertux", state.topPick?.resort?.id)
        assertEquals(listOf(ClosedArea(resort("hochzillertal"), LocalDate.of(2026, 12, 5))), state.closed)
        assertTrue(state.offSeason)
        assertFalse(state.briefReady)
    }

    @Test
    fun `in season the best of the user's areas is the top pick and a poor one is to skip`() {
        val now = LocalDateTime.of(2026, 12, 19, 19, 30)
        val tomorrow = now.toLocalDate().plusDays(1)
        val state = HomeUiState(
            day = MapDay.TOMORROW,
            now = now,
            areas = listOf(
                day("hochzillertal", tomorrow, 8.2),
                day("arena", tomorrow, 3.4),
                day("hintertux", tomorrow, 9.0),
            ),
            favourites = setOf("hochzillertal", "arena"),
            briefOn = true,
        )

        assertEquals("hochzillertal", state.topPick?.resort?.id)
        assertEquals(listOf("arena"), state.others.map { it.resort.id })
        assertEquals(listOf("arena"), state.skip.map { it.resort.id })
        assertFalse(state.offSeason)
        assertTrue(state.briefReady)
    }

    @Test
    fun `while the lifts run where the user skis, Home shows the closures and the last lift down`() {
        val now = LocalDateTime.of(2026, 12, 19, 10, 44)
        val state = HomeUiState(
            day = MapDay.TODAY,
            now = now,
            areas = listOf(day("hochzillertal", now.toLocalDate(), 5.4)),
            favourites = setOf("hochzillertal"),
            briefOn = true,
            briefAreaId = "hochzillertal",
        )

        assertEquals("hochzillertal", state.skiing?.id)
        assertEquals(listOf("2er Pfaffenbühel"), state.closures.map { it.name })
        assertEquals("Hochzillertal I", state.lastLift?.lift)
        assertEquals(331L, state.lastLift?.left?.toMinutes())
        assertFalse(state.lastLift?.soon ?: true)
    }

    @Test
    fun `after the last lift and on the day before, Home is not on the mountain`() {
        val evening = LocalDateTime.of(2026, 12, 19, 17, 0)
        val state = HomeUiState(
            day = MapDay.TODAY,
            now = evening,
            areas = listOf(day("hochzillertal", evening.toLocalDate(), 5.4)),
            favourites = setOf("hochzillertal"),
            briefOn = true,
            briefAreaId = "hochzillertal",
        )

        assertNull(state.skiing)
        assertNull(state.lastLift)
        assertNull(state.copy(now = evening.withHour(10), day = MapDay.TOMORROW).skiing)
    }
}
