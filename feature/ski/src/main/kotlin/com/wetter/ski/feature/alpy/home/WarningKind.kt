package com.wetter.ski.feature.alpy.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.wetter.ski.feature.R

/**
 * What an official weather warning warns of, with the library warning icon per level (design-system
 * `assets/warnings/<kind>_<level>`): 1 tolerable (yellow), 2 difficult (orange), 3 danger (red), 4 extreme (dark red).
 */
enum class WarningKind(@param:StringRes val word: Int?, private val icons: List<Int>) {
    WIND(
        R.string.ski_alpy_warning_wind,
        listOf(
            R.drawable.ski_alpy_wind_tolerable,
            R.drawable.ski_alpy_wind_difficult,
            R.drawable.ski_alpy_wind_danger,
            R.drawable.ski_alpy_wind_extreme,
        ),
    ),
    SNOW(
        R.string.ski_alpy_warning_snow,
        listOf(
            R.drawable.ski_alpy_snowfall_tolerable,
            R.drawable.ski_alpy_snowfall_difficult,
            R.drawable.ski_alpy_snowfall_danger,
            R.drawable.ski_alpy_snowfall_extreme,
        ),
    ),
    RAIN(
        R.string.ski_alpy_warning_rain,
        listOf(
            R.drawable.ski_alpy_heavy_rain_tolerable,
            R.drawable.ski_alpy_heavy_rain_difficult,
            R.drawable.ski_alpy_heavy_rain_danger,
            R.drawable.ski_alpy_heavy_rain_extreme,
        ),
    ),
    FROST(
        R.string.ski_alpy_warning_frost,
        listOf(
            R.drawable.ski_alpy_frost_tolerable,
            R.drawable.ski_alpy_frost_difficult,
            R.drawable.ski_alpy_frost_danger,
            R.drawable.ski_alpy_frost_extreme,
        ),
    ),
    FOG(
        R.string.ski_alpy_warning_fog,
        listOf(
            R.drawable.ski_alpy_fog_tolerable,
            R.drawable.ski_alpy_fog_difficult,
            R.drawable.ski_alpy_fog_danger,
            R.drawable.ski_alpy_fog_extreme,
        ),
    ),
    THUNDERSTORM(
        R.string.ski_alpy_warning_thunderstorm,
        listOf(
            R.drawable.ski_alpy_thunderstorm_tolerable,
            R.drawable.ski_alpy_thunderstorm_difficult,
            R.drawable.ski_alpy_thunderstorm_danger,
            R.drawable.ski_alpy_thunderstorm_extreme,
        ),
    ),
    ICE(
        R.string.ski_alpy_warning_ice,
        listOf(
            R.drawable.ski_alpy_glaze_tolerable,
            R.drawable.ski_alpy_glaze_difficult,
            R.drawable.ski_alpy_glaze_danger,
            R.drawable.ski_alpy_glaze_extreme,
        ),
    ),

    /** A warning the app cannot name: its own headline is the title. */
    GENERAL(
        null,
        listOf(
            R.drawable.ski_alpy_general_tolerable,
            R.drawable.ski_alpy_general_difficult,
            R.drawable.ski_alpy_general_danger,
            R.drawable.ski_alpy_general_extreme,
        ),
    ),
    ;

    /** The icon for a severity of 1 (minor) to 4 (extreme). */
    @DrawableRes
    fun icon(severity: Int): Int = icons[(severity - 1).coerceIn(icons.indices)]

    companion object {
        /** From the warning service's group ("STORM", "SNOWFALL", "THUNDERSTORM"); unknown groups are general. */
        fun of(group: String?): WarningKind {
            val name = group.orEmpty().uppercase()
            return when {
                "THUNDER" in name -> THUNDERSTORM
                "STORM" in name || "WIND" in name -> WIND
                "SNOW" in name -> SNOW
                "RAIN" in name -> RAIN
                "FROST" in name -> FROST
                "FOG" in name -> FOG
                "GLAZE" in name || "ICE" in name || "SLIPPER" in name -> ICE
                else -> GENERAL
            }
        }
    }
}
