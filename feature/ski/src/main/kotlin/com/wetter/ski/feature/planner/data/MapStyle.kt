package com.wetter.ski.feature.planner.data

/**
 * How the 3D map looks ([key] as in the map page's `setStyle`):
 * snow-covered imagery, true-colour imagery for every season, or an illustrated relief without photos.
 */
enum class MapStyle(val key: String) {
    WINTER("winter"),
    NATURAL("natural"),
    RELIEF("relief"),
    ;

    companion object {
        /** The stored style; before there were styles only "winter look" on or off was stored. */
        fun stored(key: String?, legacyWinterLook: Boolean): MapStyle =
            entries.firstOrNull { it.key == key } ?: if (legacyWinterLook) WINTER else NATURAL
    }
}
