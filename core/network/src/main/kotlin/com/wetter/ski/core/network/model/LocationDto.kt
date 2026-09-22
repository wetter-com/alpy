package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET /locations/{code}/` (`types/locations.ts`). Used to label "sorted by distance to {location}". */
@Serializable
data class LocationDto(
    val name: String? = null,
    val code: String? = null,
    val timezone: String? = null,
    val coordinates: CoordinatesDto? = null,
    val normalized: NormalizedLocationDto? = null,
) {
    @Serializable
    data class CoordinatesDto(val latitude: Double, val longitude: Double)

    @Serializable
    data class NormalizedLocationDto(val name: String? = null, val country: SkiAreaDto.NamedDto? = null)
}
