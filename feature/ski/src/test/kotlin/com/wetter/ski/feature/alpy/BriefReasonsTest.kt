package com.wetter.ski.feature.alpy

import com.wetter.ski.feature.alpy.data.BriefChange
import com.wetter.ski.feature.alpy.data.BriefReasons
import com.wetter.ski.feature.alpy.data.BriefSnapshot
import com.wetter.ski.feature.alpy.data.PackItem
import com.wetter.ski.feature.alpy.data.Reason
import com.wetter.ski.feature.alpy.data.ReasonKind
import com.wetter.ski.feature.alpy.data.ReasonTime
import com.wetter.ski.feature.alpy.data.briefChange
import com.wetter.ski.feature.planner.conditions.MountainDay
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.conditions.MountainHour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/** The plain reasons of the brief and Home, what to bring, and the morning's change since the brief. */
class BriefReasonsTest {
    private val date = LocalDate.of(2026, 12, 19)
    private val liftsFrom = LocalTime.of(8, 30)
    private val liftsTo = LocalTime.of(16, 30)

    /** Hours are stored by their end, so 07:00 to 08:00 ends at 08:00. */
    private fun hour(start: Int, clouds: Int = 0, gusts: Int = 20, feels: Int = -5) = MountainHour(
        date.atTime(start, 0).plusHours(1),
        temperature = feels,
        gustsKmh = gusts,
        cloudsEighths = clouds,
        windchill = feels,
    )

    private fun forecast(freshSnowCm: Int = 0, sunHours: Double = 0.0, hours: (Int) -> MountainHour) =
        MountainForecast(listOf(MountainDay(date, freshSnowCm = freshSnowCm, sunHours = sunHours)), (7..18).map(hours))

    @Test
    fun `the why names what is good first, then what to watch`() {
        val day = forecast(freshSnowCm = 15) { h -> if (h < 13) hour(h) else hour(h, clouds = 6, gusts = 60) }

        val reasons = BriefReasons.reasons(day, date, liftsFrom, liftsTo)

        assertEquals(
            listOf(
                Reason(ReasonKind.SNOW, amount = 15, good = true),
                Reason(ReasonKind.SUN, ReasonTime.UNTIL, hour = 13, good = true),
                Reason(ReasonKind.WIND, ReasonTime.FROM, hour = 13),
            ),
            reasons,
        )
        assertEquals(
            Reason(ReasonKind.WIND, ReasonTime.FROM, hour = 13),
            BriefReasons.main(day, date, liftsFrom, liftsTo),
        )
    }

    @Test
    fun `low cloud in the morning is the reason of an area's row`() {
        val day = forecast { h -> if (h < 10) hour(h, clouds = 7) else hour(h) }

        assertEquals(
            Reason(ReasonKind.CLOUD, ReasonTime.UNTIL, hour = 10),
            BriefReasons.main(day, date, liftsFrom, liftsTo),
        )
    }

    @Test
    fun `before you go asks for the buff in the cold and sun cream in the sun`() {
        val cold = forecast(sunHours = 6.0) { h -> hour(h, feels = -12) }
        val mild = forecast(sunHours = 1.0) { h -> hour(h, clouds = 7) }

        assertEquals(listOf(PackItem.Cold(-12), PackItem.Sun), BriefReasons.pack(cold, date, liftsFrom, liftsTo))
        assertEquals(emptyList<PackItem>(), BriefReasons.pack(mild, date, liftsFrom, liftsTo))
    }

    @Test
    fun `the morning tells the area whose day score changed its band since the brief`() {
        val brief = BriefSnapshot(date.toEpochDay(), mapOf("hochzillertal" to 8.2, "kitzbuehel" to 7.8), "hintertux")

        val change = briefChange(brief, date, mapOf("hochzillertal" to 5.4, "kitzbuehel" to 7.6))

        assertEquals(BriefChange("hochzillertal", was = 8.2, now = 5.4, briefTopPickId = "hintertux"), change)
    }

    @Test
    fun `no change card without last night's brief or without a change`() {
        val brief = BriefSnapshot(date.toEpochDay(), mapOf("hochzillertal" to 8.2))

        assertNull(briefChange(null, date, mapOf("hochzillertal" to 5.4)))
        assertNull(briefChange(brief, date.plusDays(1), mapOf("hochzillertal" to 5.4)))
        assertNull(briefChange(brief, date, mapOf("hochzillertal" to 8.0)))
    }
}
