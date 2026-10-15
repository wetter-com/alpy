package com.wetter.ski.feature.planner.data

import com.wetter.ski.core.network.MatlocqApi
import kotlinx.serialization.Serializable

/** A livecam for the 3D map, as the map page expects it (see `setLivecams` in assets/map/app.js). */
@Serializable
data class MapLivecamItem(
    val id: String,
    val title: String,
    val lat: Double,
    val lng: Double,
    val elevation: Int? = null,
    /** Thumbnail URL pattern with `<<WIDTH>>` and `<<HEIGHT>>`. */
    val thumbnail: String,
)

/** Livecams near a resort from the wetter.com matlocq API (`livecams/nearby`, as in the wetter.com app). */
class LivecamRepository(private val api: MatlocqApi) {
    /** Active livecams within [distanceKm] of the point; empty when the API cannot be reached. */
    suspend fun nearby(latitude: Double, longitude: Double, distanceKm: Int = NEARBY_KM): List<MapLivecamItem> =
        runCatching { api.getLivecamsNearby(latitude, longitude, NEARBY_LIMIT, distanceKm) }
            .getOrDefault(emptyList())
            .filter { it.active != false }
            .mapNotNull { cam ->
                val id = cam.id ?: return@mapNotNull null
                val lat = cam.coordinates.latitude ?: return@mapNotNull null
                val lng = cam.coordinates.longitude ?: return@mapNotNull null
                MapLivecamItem(
                    id = id,
                    title = cam.title.orEmpty(),
                    lat = lat,
                    lng = lng,
                    elevation = cam.coordinates.elevation?.toInt(),
                    thumbnail = cam.thumbnails?.pattern ?: "$THUMBNAILS/$id/<<WIDTH>>_<<HEIGHT>>.jpg",
                )
            }

    private companion object {
        const val NEARBY_LIMIT = 20
        const val NEARBY_KM = 30
        const val THUMBNAILS = "https://cs3.wettercomassets.com/thumbnails/variants"
    }
}
