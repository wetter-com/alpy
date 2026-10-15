package com.wetter.ski.feature.planner.offline

import com.wetter.ski.feature.planner.data.PickedSkiArea
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.formatSavedAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

/** What is kept for offline use: the saved places, their map terrain and fonts, and when it was stored. */
class OfflineDataTest {

    @Test
    fun `saved places are the trip resort, the favourites and the picked ski areas`() {
        val settings = PlannerSettings(
            trip = Trip("zermatt", LocalDate.of(2026, 12, 20), 3),
            favourites = setOf("hochzillertal", "zermatt"),
            pickedSkiAreas = mapOf("4105" to PickedSkiArea(id = "4105", name = "Portes du Soleil", countryName = "CH")),
        )

        assertEquals(setOf("zermatt", "hochzillertal", "4105"), settings.savedPlaceIds())
    }

    @Test
    fun `terrain tiles are addressed like the terrarium source`() {
        assertEquals(4365, OfflineMapTiles.tileX(11.86, 13))
        assertEquals(2872, OfflineMapTiles.tileY(47.27, 13))
        assertEquals(1, OfflineMapTiles.tileY(0.0, 1))
        assertEquals(
            listOf("${OfflineMapTiles.TERRAIN}/13/4365/2872.png"),
            OfflineMapTiles.tiles(GeoBounds(11.86, 47.27, 11.86, 47.27), 13),
        )
    }

    @Test
    fun `an area needs its terrain at every zoom the map opens with, and the label fonts`() {
        val terrain = OfflineMapTiles.terrain("zillertal")
        val urls = OfflineMapTiles.urls(listOf("zillertal", "zillertal"))

        assertEquals(344, terrain.size)
        assertEquals((8..13).toSet(), terrain.map { it.split('/').dropLast(2).last().toInt() }.toSet())
        assertEquals(terrain.size + 6, urls.size)
        assertTrue(urls.any { it.endsWith("/font/Noto%20Sans%20Bold/0-255.pbf") })
        assertEquals(emptyList<String>(), OfflineMapTiles.terrain("unknown"))
    }

    @Test
    fun `the time of saved data is a clock time today and a date with time before`() {
        val zone = ZoneId.of("Europe/Zurich")
        val at = ZonedDateTime.of(2026, 10, 14, 9, 12, 0, 0, zone).toInstant().toEpochMilli()
        val locale = Locale.getDefault()
        Locale.setDefault(Locale.ENGLISH)
        try {
            assertEquals("09:12", formatSavedAt(at, zone, today = LocalDate.of(2026, 10, 14)))
            assertEquals("14 Oct, 09:12", formatSavedAt(at, zone, today = LocalDate.of(2026, 10, 16)))
        } finally {
            Locale.setDefault(locale)
        }
    }
}
