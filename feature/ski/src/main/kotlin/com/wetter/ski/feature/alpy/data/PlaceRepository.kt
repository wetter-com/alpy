package com.wetter.ski.feature.alpy.data

import com.wetter.ski.core.network.MatlocqApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** A place to stay (village, town) for the ski brief; [region] like "Zillertal, Tyrol". */
data class Place(val code: String, val name: String, val region: String, val latitude: Double, val longitude: Double)

/** Places from wetter.com's location API: nearby a coordinate (closest first) and by search term. */
class PlaceRepository(private val api: MatlocqApi) {

    suspend fun nearby(latitude: Double, longitude: Double, limit: Int = NEARBY): List<Place> = coroutineScope {
        val codes = runCatching { api.getLocationCodesNearby(latitude, longitude) }.getOrNull()?.items.orEmpty()
        codes.take(limit).map { c -> async { place(c.code) } }.awaitAll().filterNotNull()
    }

    suspend fun search(term: String): List<Place> =
        runCatching { api.autosuggest(term.trim()) }.getOrNull()?.locations.orEmpty().mapNotNull { hit ->
            val lat = hit.latitude ?: return@mapNotNull null
            val lng = hit.longitude ?: return@mapNotNull null
            Place(hit.code, hit.title, "", lat, lng)
        }

    private suspend fun place(code: String): Place? = runCatching { api.getLocation(code) }.getOrNull()?.let { dto ->
        val c = dto.coordinates ?: return null
        Place(code, dto.name ?: return null, dto.admin1?.location?.name.orEmpty(), c.latitude, c.longitude)
    }

    private companion object {
        const val NEARBY = 3
    }
}

/** Straight-line distance in km. */
fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    return (2 * EARTH_KM * asin(sqrt(a))).roundToInt()
}

/** A stay farther than this from the area cannot pick it for the brief ("Too far from …"). */
const val REACH_KM = 60

private const val EARTH_KM = 6371.0
