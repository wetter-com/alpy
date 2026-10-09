package com.wetter.ski.feature.planner

import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.notify.BriefNotifications
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationTimingTest {
    private val berlin = ZoneId.of("Europe/Berlin")
    private val start = LocalDate.of(2026, 12, 19)
    private val trip = PlannerSettings(onboardingDone = true, trip = Trip("hochzillertal", start, 2))

    @Test fun `next run is later today or tomorrow`() {
        val morning = ZonedDateTime.of(2026, 12, 18, 10, 0, 0, 0, berlin)
        assertEquals(Duration.ofHours(9), BriefNotifications.delayUntil(LocalTime.of(19, 0), morning))
        assertEquals(Duration.ofMinutes(20 * 60 + 30), BriefNotifications.delayUntil(LocalTime.of(6, 30), morning))
    }

    @Test fun `daylight saving change keeps the wall-clock time`() {
        // clocks go back on 25 Oct 2026: 06:30 the next morning is 25 h away, not 24
        val evening = ZonedDateTime.of(2026, 10, 24, 6, 30, 0, 0, berlin).plusMinutes(1)
        assertEquals(Duration.ofHours(25).minusMinutes(1), BriefNotifications.delayUntil(LocalTime.of(6, 30), evening))
    }

    @Test fun `briefs only arrive around the trip`() {
        assertFalse(BriefNotifications.isDue(PlannerSettings(), evening = true, today = start))
        assertTrue(BriefNotifications.isDue(trip, evening = true, today = start.minusDays(1)))
        assertTrue(BriefNotifications.isDue(trip, evening = true, today = start))
        assertFalse(BriefNotifications.isDue(trip, evening = true, today = start.plusDays(1))) // last ski day
        assertFalse(BriefNotifications.isDue(trip, evening = false, today = start.minusDays(1)))
        assertTrue(BriefNotifications.isDue(trip, evening = false, today = start.plusDays(1)))
    }
}
