package com.wetter.ski.core.network

import com.wetter.ski.core.network.model.ClimateNearbyDto
import com.wetter.ski.core.network.model.FcastNearbyDto
import com.wetter.ski.core.network.model.ForecastTextsDto
import com.wetter.ski.core.network.model.LivecamDto
import com.wetter.ski.core.network.model.LocationDto
import com.wetter.ski.core.network.model.NcastNearbyDto
import com.wetter.ski.core.network.model.PlaylistDto
import com.wetter.ski.core.network.model.SkiAreaCountriesDto
import com.wetter.ski.core.network.model.SkiAreaDto
import com.wetter.ski.core.network.model.SkiAreaLiftsDto
import com.wetter.ski.core.network.model.SkiAreaReviewType
import com.wetter.ski.core.network.model.SkiAreaSlopesDto
import com.wetter.ski.core.network.model.SkiAreasDto
import com.wetter.ski.core.network.model.SkiAreasNearbyDto
import com.wetter.ski.core.network.model.WarningsNearbyDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every DTO must accept the real API shapes captured in the web app's fixtures. */
class FixtureDeserializationTest {

    @Test
    fun `ski area detail`() {
        val dto = matlocqJson.decodeFromString<SkiAreaDto>(Fixtures.json("ski_area_4105"))
        assertEquals("4105", dto.id)
        assertEquals("Portes du Soleil", dto.name)
        assertEquals("schweiz", dto.normalized.countryName)
        assertEquals(3, dto.avalancheInformation.warningLevel)
        assertEquals(7, dto.reviews.size)
        assertTrue(dto.reviews.all { it.type != null })
        assertTrue(dto.reviews.any { it.type == SkiAreaReviewType.ON_MOUNTAIN_DINING })
        assertNotNull(dto.coordinates.mountain.latitude)
        assertEquals(12, dto.locationInformation.localities.size)
    }

    @Test
    fun `ski area list page`() {
        val dto = matlocqJson.decodeFromString<SkiAreasDto>(Fixtures.json("ski_areas_page_1"))
        assertTrue(dto.items.isNotEmpty())
        assertTrue(dto.meta.total >= dto.items.size)
        assertEquals("4105", dto.items.first().id)
    }

    @Test
    fun `lifts and slopes`() {
        val lifts = matlocqJson.decodeFromString<SkiAreaLiftsDto>(Fixtures.json("ski_area_lifts"))
        val slopes = matlocqJson.decodeFromString<SkiAreaSlopesDto>(Fixtures.json("ski_area_slopes"))
        assertTrue(lifts.items.isNotEmpty())
        assertTrue(lifts.items.any { it.type != null })
        assertTrue(slopes.items.isNotEmpty())
    }

    @Test
    fun `nearby and countries`() {
        val nearby = matlocqJson.decodeFromString<SkiAreasNearbyDto>(Fixtures.json("ski_areas_nearby"))
        val countries = matlocqJson.decodeFromString<SkiAreaCountriesDto>(Fixtures.json("ski_area_countries"))
        assertTrue(nearby.items.isNotEmpty())
        assertTrue(countries.items.any { it.code == "DE" })
    }

    @Test
    fun `weather ncast and fcast`() {
        val ncast = matlocqJson.decodeFromString<NcastNearbyDto>(Fixtures.json("weather_ncast_nearby"))
        val fcast = matlocqJson.decodeFromString<FcastNearbyDto>(Fixtures.json("weather_fcast_nearby"))
        assertNotNull(ncast.nowcast)
        assertTrue(ncast.forecast.dailyForecasts.isNotEmpty())
        assertTrue(ncast.forecast.dailyForecasts.first().hourly.isNotEmpty())
        assertTrue(fcast.forecast.dailyForecasts.size >= 7)
    }

    @Test
    fun `livecams, location and playlist`() {
        val livecams = matlocqJson.decodeFromString<List<LivecamDto>>(Fixtures.json("livecams_nearby"))
        val location = matlocqJson.decodeFromString<LocationDto>(Fixtures.json("location_berlin"))
        val playlist = matlocqJson.decodeFromString<PlaylistDto>(Fixtures.json("playlist"))
        assertTrue(livecams.isNotEmpty())
        assertNotNull(livecams.first().id)
        assertEquals("Berlin", location.name)
        assertTrue(playlist.items.isNotEmpty())
    }

    @Test
    fun `warnings, forecast texts and climate`() {
        val warnings = matlocqJson.decodeFromString<WarningsNearbyDto>(Fixtures.json("warnings_nearby"))
        val texts = matlocqJson.decodeFromString<ForecastTextsDto>(Fixtures.json("forecast_texts"))
        val climate = matlocqJson.decodeFromString<ClimateNearbyDto>(Fixtures.json("climate_nearby"))
        assertEquals("FROST", warnings.highestWarnGroup)
        assertTrue(warnings.activeWarnings.isNotEmpty())
        assertNotNull(warnings.activeWarnings.first().headline)
        assertTrue(texts.items.first()!!.long.isNotEmpty())
        assertTrue(climate.items.isNotEmpty())
        assertTrue(climate.items.first().climateData.any { it.sunshineHoursAverage != null })
    }
}
