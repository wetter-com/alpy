package com.wetter.ski.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Port of `network/matlocq/types/skiArea.ts`. Field names follow the JSON contract. */
@Serializable
data class SkiAreaDto(
    val id: String,
    val name: String,
    val normalized: NormalizedDto,
    val avalancheInformation: AvalancheInformationDto = AvalancheInformationDto(),
    val locationInformation: LocationInformationDto = LocationInformationDto(),
    val season: SeasonDto = SeasonDto(),
    val coordinates: CoordinatesDto = CoordinatesDto(),
    val trailCount: CountDto = CountDto(),
    val slopeCount: CountDto = CountDto(),
    val slopeMeters: SlopeMetersDto = SlopeMetersDto(),
    val liftCount: LiftCountDto = LiftCountDto(),
    val reviews: List<SkiAreaReviewDto> = emptyList(),
    val mapUrls: MapUrlsDto = MapUrlsDto(),
    val prices: PricesDto = PricesDto(),
    val infrastructure: InfrastructureDto = InfrastructureDto(),
    val features: FeaturesDto = FeaturesDto(),
    val text: String? = null,
    val contact: ContactDto = ContactDto(),
    val sponsoring: SponsoringDto = SponsoringDto(),
    val meta: SkiAreaMetaDto? = null,
    val snowInformation: SnowInformationDto = SnowInformationDto(),
) {
    @Serializable
    data class NormalizedDto(val name: String, val countryName: String)

    @Serializable
    data class AvalancheInformationDto(
        /** 1..5 or null */
        val warningLevel: Int? = null,
    )

    @Serializable
    data class LocationInformationDto(
        val region: NamedDto? = null,
        val state: NamedDto? = null,
        val localities: List<String> = emptyList(),
    )

    @Serializable
    data class NamedDto(val name: String? = null)

    @Serializable
    data class SeasonDto(
        val start: String? = null,
        val end: String? = null,
        val open: Boolean? = null,
        val openingHours: OpeningHoursDto = OpeningHoursDto(),
    )

    @Serializable
    data class OpeningHoursDto(val start: String? = null, val end: String? = null)

    @Serializable
    data class CoordinatesDto(
        val mountain: ElevationPointDto = ElevationPointDto(),
        val valley: ElevationPointDto = ElevationPointDto(),
    )

    @Serializable
    data class ElevationPointDto(
        val elevation: Double? = null,
        val latitude: Double? = null,
        val longitude: Double? = null,
    )

    @Serializable
    data class CountDto(val overall: Int? = null, val open: Int? = null)

    @Serializable
    data class SlopeMetersDto(
        val blue: Double? = null,
        val red: Double? = null,
        val black: Double? = null,
        val skiroute: Double? = null,
        val overall: Double? = null,
        val lighted: LightedDto = LightedDto(),
    )

    @Serializable
    data class LightedDto(val slope: Double? = null, val trail: Double? = null)

    @Serializable
    data class LiftCountDto(
        val overall: Int? = null,
        val open: Int? = null,
        val tbar: Int? = null,
        val chair: Int? = null,
        val ropeTow: Int? = null,
        val gondolas: Int? = null,
        val funiculars: Int? = null,
        val magicCarpets: Int? = null,
        val aerialCableway: Int? = null,
        val mixed: Int? = null,
    )

    @Serializable
    data class MapUrlsDto(val slope: String? = null, val trail: String? = null)

    @Serializable
    data class PricesDto(
        val currency: String? = null,
        val peakSeason: List<PriceDto> = emptyList(),
    )

    @Serializable
    data class PriceDto(
        /** e.g. `1day`, `7days` */
        val type: String,
        val adult: Double? = null,
        val kid: Double? = null,
        val senior: Double? = null,
        val youth: Double? = null,
    )

    @Serializable
    data class InfrastructureDto(
        val hospital: PoiDto = PoiDto(),
        val airport: PoiDto = PoiDto(),
        val trainStation: PoiDto = PoiDto(),
    )

    @Serializable
    data class PoiDto(val name: String? = null, val distance: Double? = null)

    @Serializable
    data class FeaturesDto(
        val bars: Int? = null,
        val restaurants: Int? = null,
        val skiSchools: Int? = null,
        val terrainParks: Int? = null,
        val kidsParks: Int? = null,
        val tobogganRuns: Int? = null,
        val hasValleyRun: Boolean = false,
        val hasMogulSlopes: Boolean = false,
        val snowMaking: SnowMakingDto = SnowMakingDto(),
    )

    @Serializable
    data class SnowMakingDto(val percentage: Double? = null, val numberOfMachines: Int? = null)

    @Serializable
    data class ContactDto(
        val name: String? = null,
        val city: String? = null,
        val street: String? = null,
        val streetNumber: String? = null,
        val zipCode: String? = null,
        val phone: String? = null,
        val email: String? = null,
        val url: String? = null,
    )

    @Serializable
    data class SponsoringDto(
        val isSponsored: Boolean = false,
        val headerLinkUrl: String? = null,
        val headerImageUrl: String? = null,
        val logoImageUrl: String? = null,
        val playlistId: String? = null,
    )

    @Serializable
    data class SkiAreaMetaDto(
        /** Distance in km, only present when the list is sorted by distance. */
        val distance: Double? = null,
    )

    @Serializable
    data class SnowInformationDto(
        /** Snow depth in mm (the web divides by 100 to show cm). */
        val heightMountain: Double? = null,
        val heightValley: Double? = null,
    )
}

@Serializable
data class SkiAreaReviewDto(
    /** Unknown review types deserialize to null and are dropped by the mapper. */
    val type: SkiAreaReviewType? = null,
    val value: Double? = null,
    val tags: List<String>? = null,
)

/** Order matters: it is the display order (`app/common/skiAreaReviewIconMapping.ts`). */
@Serializable
enum class SkiAreaReviewType {
    @SerialName("freestyle")
    FREESTYLE,

    @SerialName("snow")
    SNOW,

    @SerialName("families")
    FAMILIES,

    @SerialName("onMountainDining")
    ON_MOUNTAIN_DINING,

    @SerialName("beginner")
    BEGINNER,

    @SerialName("freeride")
    FREERIDE,

    @SerialName("apres")
    APRES,
}
