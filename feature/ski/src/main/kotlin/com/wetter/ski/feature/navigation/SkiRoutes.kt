package com.wetter.ski.feature.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe routes of the ski feature. They replace the web URLs
 * `/skigebiete/`, `/skigebiete/{country}/{name}-{id}/`, `.../wetter-schnee/#{bergwetter|talwetter|YYYYMMDD}`
 * and `.../pisten-lifte/#{pisten|lifte}`.
 */
sealed interface SkiRoute {
    @Serializable
    data object SkiAreaList : SkiRoute

    @Serializable
    data class SkiAreaDetail(val id: String) : SkiRoute

    @Serializable
    data class SkiAreaWeather(
        val id: String,
        /** `mountain` or `valley`; web hash `#bergwetter` / `#talwetter`. */
        val elevation: String = ELEVATION_MOUNTAIN,
        /** Day to expand, `yyyyMMdd`; web hash `#YYYYMMDD`. */
        val date: String? = null,
    ) : SkiRoute

    @Serializable
    data class SkiAreaSlopes(
        val id: String,
        /** `slopes` or `lifts`; web hash `#pisten` / `#lifte`. */
        val anchor: String? = null,
    ) : SkiRoute

    companion object {
        const val ELEVATION_MOUNTAIN = "mountain"
        const val ELEVATION_VALLEY = "valley"
        const val ANCHOR_SLOPES = "slopes"
        const val ANCHOR_LIFTS = "lifts"
    }
}
