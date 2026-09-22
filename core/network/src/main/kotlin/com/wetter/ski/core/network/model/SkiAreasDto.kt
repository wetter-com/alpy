package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET /ski-areas/` – paginated list (`types/skiAreas.ts`). */
@Serializable
data class SkiAreasDto(
    val items: List<SkiAreaDto> = emptyList(),
    val meta: MetaDto = MetaDto(),
) {
    @Serializable
    data class MetaDto(
        val total: Int = 0,
        val limit: Int = 0,
        val offset: Int = 0,
        val searchTerm: String? = null,
    )
}

/** `GET /ski-areas/countries` (`types/SkiAreaCountries.ts`). */
@Serializable
data class SkiAreaCountriesDto(val items: List<SkiAreaCountryDto> = emptyList())

@Serializable
data class SkiAreaCountryDto(val code: String, val name: String)

/** `GET /ski-areas/nearby/{lat}/{lng}/` (`types/skiAreasNearby.ts`). */
@Serializable
data class SkiAreasNearbyDto(val items: List<SkiAreaNearbyDto> = emptyList())

@Serializable
data class SkiAreaNearbyDto(
    val id: String,
    val name: String,
    val distance: Double? = null,
    val normalized: SkiAreaDto.NormalizedDto,
    val locationInformation: NearbyLocationInformationDto = NearbyLocationInformationDto(),
    val season: NearbySeasonDto = NearbySeasonDto(),
    val sponsoring: NearbySponsoringDto = NearbySponsoringDto(),
) {
    @Serializable
    data class NearbyLocationInformationDto(val countryName: String? = null)

    @Serializable
    data class NearbySeasonDto(val open: Boolean? = null)

    @Serializable
    data class NearbySponsoringDto(val isSponsored: Boolean = false)
}
