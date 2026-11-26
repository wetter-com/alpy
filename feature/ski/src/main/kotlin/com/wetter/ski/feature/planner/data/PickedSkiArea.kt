package com.wetter.ski.feature.planner.data

import kotlinx.serialization.Serializable

/**
 * A ski area found through the wetter.com search (matlocq API) and picked for a trip. Only what the API provides
 * is kept; it is stored with the settings so the trip still works after a restart. These areas have no live lift
 * status, brief or 3D map in the planner yet.
 */
@Serializable
data class PickedSkiArea(
    val id: String,
    val name: String,
    val countryName: String,
    val region: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val distanceKm: Int? = null,
    val topAltitude: Int? = null,
    val baseAltitude: Int? = null,
    val liftsOpen: Int? = null,
    val liftsTotal: Int? = null,
    val pistesKm: Int? = null,
    val snowSummitCm: Int? = null,
    val snowValleyCm: Int? = null,
    val temperatureSummit: Int? = null,
    val openFrom: String? = null,
    val openTo: String? = null,
    val easyPercent: Int = 0,
    val intermediatePercent: Int = 0,
    val difficultPercent: Int = 0,
    val seasonFrom: String? = null,
    val seasonTo: String? = null,
    val pisteMapUrl: String? = null,
) {
    @Suppress("CyclomaticComplexMethod") // one default per missing API value, no branching logic
    fun toResort(): Resort = Resort(
        id = id,
        name = name,
        countryCode = countryName,
        countryName = countryName,
        region = region,
        driveMinutes = distanceKm?.let(::estimatedDriveMinutes) ?: 0,
        distanceKm = distanceKm ?: 0,
        latitude = latitude ?: 0.0,
        longitude = longitude ?: 0.0,
        mapArea = null,
        isLive = false,
        freshness = Freshness.NoLiveStatus(source = "wetter.com"),
        weather = WeatherState.PARTLY_CLOUDY,
        temperatureSummit = temperatureSummit ?: 0,
        temperatureValley = temperatureSummit ?: 0,
        newSnowCm = 0,
        snowSummitCm = snowSummitCm ?: 0,
        snowValleyCm = snowValleyCm ?: 0,
        liftsOpen = liftsOpen ?: liftsTotal ?: 0,
        liftsTotal = liftsTotal ?: 0,
        pistesOpenKm = pistesKm ?: 0,
        pistesTotalKm = pistesKm ?: 0,
        openFrom = openFrom ?: DEFAULT_OPEN_FROM,
        openTo = openTo ?: DEFAULT_OPEN_TO,
        topAltitude = topAltitude ?: 0,
        baseAltitude = baseAltitude ?: 0,
        difficulty = DifficultyMix(easyPercent, intermediatePercent, difficultPercent),
        tags = emptySet(),
        sunNote = "",
        hourlySummit = emptyList(),
        lifts = emptyList(),
        skiAreaId = id,
        seasonFrom = seasonFrom,
        seasonTo = seasonTo,
        pisteMapUrl = pisteMapUrl,
    )
}

private const val DEFAULT_OPEN_FROM = "08:30"
private const val DEFAULT_OPEN_TO = "16:30"
private const val ROAD_FACTOR = 1.3
private const val AVERAGE_KMH = 70.0
private const val MINUTES_PER_HOUR = 60
private const val MAX_DRIVE_KM = 1_000

/**
 * Straight-line distance to drive time: about 1.3 × the distance on mountain roads at 70 km/h; 0 (unknown) beyond a
 * drive anyone would plan, e.g. a location far from the Alps.
 */
private fun estimatedDriveMinutes(km: Int): Int =
    if (km > MAX_DRIVE_KM) 0 else (km * ROAD_FACTOR / AVERAGE_KMH * MINUTES_PER_HOUR).toInt()
