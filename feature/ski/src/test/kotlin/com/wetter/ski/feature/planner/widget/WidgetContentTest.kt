package com.wetter.ski.feature.planner.widget

import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Trip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WidgetContentTest {
    private val repository = MockPlannerRepository()
    private val today = LocalDate.of(2026, 12, 10)
    private val resortId = repository.resorts().first { it.isLive }.id

    @Test fun `no trip invites to plan one`() {
        val content = TripWidgetContent.of(PlannerSettings(), repository, today)

        assertEquals(TripWidgetContent.NoTrip, content)
    }

    @Test fun `before the trip it counts down with the snow range`() {
        val settings = PlannerSettings(trip = Trip(resortId, today.plusDays(5), 2))

        val content = TripWidgetContent.of(settings, repository, today)

        assertTrue(content is TripWidgetContent.Countdown)
        content as TripWidgetContent.Countdown
        assertEquals(5L, content.daysToGo)
        assertEquals(repository.snowBeforeTrip(resortId, 5), content.snowRange)
    }

    @Test fun `on the second day of a three day trip it shows day 2 of 3`() {
        val settings = PlannerSettings(trip = Trip(resortId, today.minusDays(1), 3))

        val content = TripWidgetContent.of(settings, repository, today)

        assertTrue(content is TripWidgetContent.SkiDay)
        content as TripWidgetContent.SkiDay
        assertEquals(2, content.day)
        assertEquals(3, content.days)
    }

    @Test fun `after the trip it invites to plan the next one`() {
        val settings = PlannerSettings(trip = Trip(resortId, today.minusDays(3), 2))

        val content = TripWidgetContent.of(settings, repository, today)

        assertEquals(TripWidgetContent.NoTrip, content)
    }

    @Test fun `snow widget shows favourites with the most fresh snow first`() {
        val favourites = repository.resorts().take(4).map { it.id }.toSet()

        val resorts = snowWidgetResorts(PlannerSettings(favourites = favourites), repository)

        assertEquals(SNOW_WIDGET_ROWS, resorts.size)
        assertTrue(resorts.all { it.id in favourites })
        assertEquals(resorts.sortedByDescending { it.newSnowCm }, resorts)
    }

    @Test fun `without favourites the snow widget shows the trip resort`() {
        val settings = PlannerSettings(trip = Trip(resortId, today.plusDays(2), 1))

        val resorts = snowWidgetResorts(settings, repository)

        assertEquals(listOf(resortId), resorts.map { it.id })
    }
}
