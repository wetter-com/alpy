package com.wetter.ski.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** `GET /ski-areas/{id}/slopes` (`types/skiAreaSlopes.ts`). */
@Serializable
data class SkiAreaSlopesDto(val items: List<SkiAreaSlopeDto> = emptyList())

@Serializable
data class SkiAreaSlopeDto(
    val name: String? = null,
    /** Unknown slope types deserialize to null. */
    val type: SlopeType? = null,
    val open: Boolean? = null,
)

/** `SLOPE_TYPES` in `network/matlocq/enums.ts`. */
@Serializable
enum class SlopeType {
    @SerialName("blue")
    BLUE,

    @SerialName("red")
    RED,

    @SerialName("black")
    BLACK,

    @SerialName("skiroute")
    SKIROUTE,
}

/** `GET /ski-areas/{id}/lifts` (`types/skiAreaLifts.ts`). */
@Serializable
data class SkiAreaLiftsDto(val items: List<SkiAreaLiftDto> = emptyList())

@Serializable
data class SkiAreaLiftDto(
    val name: String? = null,
    /** Unknown lift types deserialize to null (web shows an empty indicator). */
    val type: LiftType? = null,
    val open: Boolean? = null,
)

/**
 * `LIFT_TYPES` in `network/matlocq/enums.ts`.
 * Note the API mismatch the web app also has: lifts use `funicular`, `SkiArea.liftCount` uses `funiculars`.
 */
@Serializable
enum class LiftType {
    @SerialName("tbar")
    TBAR,

    @SerialName("chair")
    CHAIR,

    @SerialName("gondolas")
    GONDOLAS,

    @SerialName("aerialCableway")
    AERIAL_CABLEWAY,

    @SerialName("ropeTow")
    ROPE_TOW,

    @SerialName("magicCarpets")
    MAGIC_CARPETS,

    @SerialName("mixed")
    MIXED,

    @SerialName("funicular")
    FUNICULAR,
}
