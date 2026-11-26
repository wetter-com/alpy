package com.wetter.ski.feature.planner.data

import com.wetter.ski.core.network.MatlocqApi
import com.wetter.ski.core.network.model.SkiAreaDto
import com.wetter.ski.feature.alpy.data.Season
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A ski area in the search results: from the wetter.com search, the nearby list, or the planner's own resorts
 * ([live]: with live lift status, brief and 3D map).
 */
data class SkiAreaHit(
    val id: String,
    val name: String,
    val country: String,
    val distanceKm: Int? = null,
    val live: Boolean = false,
)

/**
 * Ski areas from the wetter.com matlocq API (the web app's endpoints): search as you type, nearby by location,
 * and the details for a picked area. Failures (offline, missing credentials) give empty results or null.
 */
class SkiAreaSearchRepository(private val api: MatlocqApi) {

    suspend fun search(term: String): List<SkiAreaHit> = runCatching { api.autosuggest(term.trim()) }
        .map { result -> result.skiAreas.map { SkiAreaHit(it.id, it.title, countryLabel(it.normalized?.country)) } }
        .getOrDefault(emptyList())

    suspend fun nearby(latitude: Double, longitude: Double): List<SkiAreaHit> =
        runCatching { api.getSkiAreasNearby(latitude, longitude, NEARBY_LIMIT, NEARBY_KM, "openAndClosed") }
            .map { result ->
                result.items.map {
                    SkiAreaHit(
                        id = it.id,
                        name = it.name,
                        country = it.locationInformation.countryName ?: countryLabel(it.normalized.countryName),
                        distanceKm = it.distance?.roundToInt(),
                    )
                }
            }
            .getOrDefault(emptyList())

    /** Details for a picked ski area; null when the API cannot be reached (the hit alone is then kept). */
    suspend fun details(hit: SkiAreaHit, userLatitude: Double?, userLongitude: Double?): PickedSkiArea? =
        runCatching { api.getSkiArea(hit.id) }.getOrNull()?.let { dto ->
            val mountain = dto.coordinates.mountain
            val temperature = mountain.latitude?.let { lat ->
                mountain.longitude?.let { lng ->
                    runCatching {
                        api.getNcastNearby(
                            lat,
                            lng
                        ).nowcast?.temperature
                    }.getOrNull()
                }
            }
            dto.toPicked(hit, temperature, userLatitude, userLongitude)
        }

    private fun SkiAreaDto.toPicked(
        hit: SkiAreaHit,
        temperature: Double?,
        userLat: Double?,
        userLng: Double?,
    ): PickedSkiArea {
        val point = coordinates.valley.takeIf { it.latitude != null } ?: coordinates.mountain
        val distance = hit.distanceKm ?: distanceKm(userLat, userLng, point.latitude, point.longitude)
        val slopes = slopeMeters
        val total = listOfNotNull(slopes.blue, slopes.red, slopes.black).sum().takeIf { it > 0 }
        fun share(part: Double?) = if (total == null || part == null) 0 else (part / total * PERCENT).roundToInt()
        return PickedSkiArea(
            id = id,
            name = hit.name.ifBlank { name },
            countryName = hit.country,
            region = locationInformation.region?.name.orEmpty(),
            latitude = point.latitude,
            longitude = point.longitude,
            distanceKm = distance,
            topAltitude = coordinates.mountain.elevation?.roundToInt(),
            baseAltitude = coordinates.valley.elevation?.roundToInt(),
            liftsOpen = liftCount.open,
            liftsTotal = liftCount.overall,
            pistesKm = slopes.overall?.let { (it / METERS_PER_KM).roundToInt() },
            snowSummitCm = snowInformation.heightMountain?.let { (it / MM_PER_CM).roundToInt() },
            snowValleyCm = snowInformation.heightValley?.let { (it / MM_PER_CM).roundToInt() },
            temperatureSummit = temperature?.roundToInt(),
            openFrom = season.openingHours.start,
            openTo = season.openingHours.end,
            easyPercent = share(slopes.blue),
            intermediatePercent = share(slopes.red),
            difficultPercent = share(slopes.black),
            seasonFrom = Season.stored(season.start),
            seasonTo = Season.stored(season.end),
            pisteMapUrl = mapUrls.slope?.takeIf { it.isNotBlank() },
        )
    }

    private companion object {
        const val NEARBY_LIMIT = 10
        const val NEARBY_KM = 150
        const val METERS_PER_KM = 1000.0

        /** Snow depth arrives as `heightMountain`; the web shows it divided by 100 as centimetres. */
        const val MM_PER_CM = 100.0
        const val PERCENT = 100
        const val EARTH_RADIUS_KM = 6371.0

        /** Country slugs of the search ("schweiz") as a readable label ("Schweiz"). */
        fun countryLabel(slug: String?): String =
            slug.orEmpty().replace('-', ' ').replaceFirstChar { it.uppercase() }

        /** Straight-line distance, null when one of the two locations is unknown. */
        fun distanceKm(lat1: Double?, lng1: Double?, lat2: Double?, lng2: Double?): Int? =
            if (lat1 == null || lng1 == null || lat2 == null) null else lng2?.let { haversineKm(lat1, lng1, lat2, it) }

        fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
            val dLat = Math.toRadians(lat2 - lat1)
            val dLng = Math.toRadians(lng2 - lng1)
            val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
            return (2 * EARTH_RADIUS_KM * asin(sqrt(a))).roundToInt()
        }
    }
}
