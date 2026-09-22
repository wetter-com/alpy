package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/**
 * `GET /livecams/nearby/{lat}/{lng}/` (`types/livecam.ts`).
 * Only the fields used by the ski-area livecam teaser are mapped; the rest is ignored.
 */
@Serializable
data class LivecamDto(
    val id: String? = null,
    val title: String? = null,
    val active: Boolean? = null,
    val canonicalName: String? = null,
    val mappedLocation: MappedLocationDto = MappedLocationDto(),
    val normalized: NormalizedTitleDto = NormalizedTitleDto(),
    val coordinates: LivecamCoordinatesDto = LivecamCoordinatesDto(),
    /** e.g. `https://cs3.wettercomassets.com/thumbnails/{id}/{width}_{height}.webp` */
    val thumbnails: ThumbnailsDto? = null,
    val seo: SeoDto = SeoDto(),
    val meta: SkiAreaDto.SkiAreaMetaDto? = null,
) {
    @Serializable
    data class MappedLocationDto(
        val city: CityDto = CityDto(),
        val region: String? = null,
        val country: String? = null,
        val timezone: String? = null,
    )

    @Serializable
    data class CityDto(val code: String? = null, val title: String? = null)

    @Serializable
    data class NormalizedTitleDto(val title: String? = null)

    @Serializable
    data class LivecamCoordinatesDto(
        val latitude: Double? = null,
        val longitude: Double? = null,
        val elevation: Double? = null,
    )

    @Serializable
    data class ThumbnailsDto(val pattern: String? = null)

    @Serializable
    data class SeoDto(val slug: String? = null, val title: String? = null, val description: String? = null)
}
