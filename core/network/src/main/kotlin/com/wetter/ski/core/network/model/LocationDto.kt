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
    /** State or province, e.g. Tirol. */
    val admin1: AdminDto? = null,
) {
    @Serializable
    data class AdminDto(val location: AdminLocationDto? = null)

    @Serializable
    data class AdminLocationDto(val name: String? = null, val code: String? = null)

    @Serializable
    data class CoordinatesDto(val latitude: Double, val longitude: Double)

    @Serializable
    data class NormalizedLocationDto(val name: String? = null, val country: SkiAreaDto.NamedDto? = null)
}

/** `GET /locations/nearby/{lat}/{lng}/codes/` (`types/locationCodesNearby.ts`): places nearby, closest first. */
@Serializable
data class LocationCodesDto(val items: List<CodeDto> = emptyList()) {
    @Serializable
    data class CodeDto(val code: String)
}
