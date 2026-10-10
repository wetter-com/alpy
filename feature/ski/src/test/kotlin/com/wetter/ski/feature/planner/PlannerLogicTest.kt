package com.wetter.ski.feature.planner

import com.wetter.ski.feature.planner.data.BestMatch
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.MatchReason
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalTime

class PlannerLogicTest {
    private val repo = MockPlannerRepository()
    private val day = LocalDate.of(2026, 12, 18)
    private fun settings(start: LocalDate, days: Int = 3, demo: DemoPhase = DemoPhase.AUTO) =
        PlannerSettings(onboardingDone = true, trip = Trip("hochzillertal", start, days), demoPhase = demo)

    @Test fun `no trip means general mode`() =
        assertEquals(BriefPhase.GENERAL, briefPhase(PlannerSettings(), day, LocalTime.NOON))

    @Test fun `ten days before is countdown`() =
        assertEquals(BriefPhase.COUNTDOWN, briefPhase(settings(day.plusDays(10)), day, LocalTime.of(19, 0)))

    @Test fun `day before trip shows countdown until the evening brief`() {
        assertEquals(BriefPhase.COUNTDOWN, briefPhase(settings(day.plusDays(1)), day, LocalTime.of(14, 0)))
        assertEquals(BriefPhase.EVENING, briefPhase(settings(day.plusDays(1)), day, LocalTime.of(19, 0)))
    }

    @Test fun `ski days cycle through morning, ski day and evening`() {
        val s = settings(day, days = 3)
        assertEquals(BriefPhase.MORNING, briefPhase(s, day, LocalTime.of(7, 0)))
        assertEquals(BriefPhase.SKI_DAY, briefPhase(s, day, LocalTime.of(12, 55)))
        assertEquals(BriefPhase.EVENING, briefPhase(s, day, LocalTime.of(19, 0)))
        // no evening brief after the last ski day
        assertEquals(BriefPhase.SKI_DAY, briefPhase(s, day.plusDays(2), LocalTime.of(19, 0)))
        assertEquals(BriefPhase.GENERAL, briefPhase(s, day.plusDays(3), LocalTime.NOON))
    }

    @Test fun `demo clock overrides the real time`() =
        assertEquals(
            BriefPhase.MORNING,
            briefPhase(settings(day.plusDays(10), demo = DemoPhase.MORNING), day, LocalTime.of(19, 0))
        )

    @Test fun `evening brief talks about the next ski day, never one outside the trip`() {
        val s = settings(day, days = 2)
        assertEquals(day, briefDay(s, BriefPhase.EVENING, day.minusDays(1))) // the evening before the trip
        assertEquals(day.plusDays(1), briefDay(s, BriefPhase.EVENING, day)) // evening of ski day 1
        // demo clock on the trip day: still the trip day, not the day after the trip
        assertEquals(day, briefDay(settings(day, days = 1, demo = DemoPhase.EVENING), BriefPhase.EVENING, day))
        assertEquals(day.plusDays(1), briefDay(s, BriefPhase.MORNING, day.plusDays(1)))
    }

    @Test fun `mixed group gets the resort that suits everyone first`() {
        val ranked = BestMatch.rank(
            repo.resorts(),
            Group(4, setOf(SkillLevel.BEGINNER, SkillLevel.INTERMEDIATE, SkillLevel.ADVANCED))
        )
        assertEquals("hochzillertal", ranked.first().resort.id)
        assertTrue(ranked.first().reasons.contains(MatchReason.WholeGroup))
    }

    @Test fun `resorts without live status rank last`() {
        val ranked = BestMatch.rank(repo.resorts(), Group(2, setOf(SkillLevel.INTERMEDIATE)))
        assertEquals("portes-du-soleil", ranked.last().resort.id)
    }

    @Test fun `leave-by time is first lift minus drive and buffer`() {
        val brief = repo.eveningBrief("hochzillertal")
        assertEquals("08:30", brief.firstLift)
        assertEquals("07:40", brief.leaveBy)
    }

    @Test fun `mocked lift names exist in the bundled 3D map data`() {
        val features = Json.parseToJsonElement(
            File("src/main/assets/map/data/zillertal.geojson").readText()
        ).jsonObject["features"]!!.jsonArray
        val liftNames = features.map { it.jsonObject["properties"]!!.jsonObject }
            .filter { it["kind"]?.jsonPrimitive?.content == "lift" }
            .mapNotNull { it["name"]?.jsonPrimitive?.content }.toSet()
        repo.resorts().filter { it.mapArea == "zillertal" }.flatMap { it.lifts }.forEach { lift ->
            assertTrue("${lift.name} missing from zillertal.geojson", lift.name in liftNames)
        }
    }
}
