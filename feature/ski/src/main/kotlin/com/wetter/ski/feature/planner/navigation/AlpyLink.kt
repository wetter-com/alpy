package com.wetter.ski.feature.planner.navigation

/**
 * The app's own links (`alpy://…`), for Braze pushes and in-app messages:
 * `alpy://home`, `alpy://brief`, `alpy://map`, `alpy://resorts`, `alpy://profile`, `alpy://game`,
 * `alpy://area/<id>` and `alpy://area/<id>/weather|lifts|pistes|3d`.
 */
sealed interface AlpyLink {
    data object Home : AlpyLink

    /** Tomorrow's ski brief (the 19:00 push). */
    data object Brief : AlpyLink
    data object Map : AlpyLink
    data object Resorts : AlpyLink
    data object Profile : AlpyLink
    data object Game : AlpyLink
    data class Area(val areaId: String, val tab: String? = null) : AlpyLink

    companion object {
        const val SCHEME = "alpy"
        private val AREA_TABS = setOf("weather", "lifts", "pistes", "3d")

        /** The link, or null for anything that is not an alpy:// link the app knows. */
        fun parse(link: String): AlpyLink? {
            val rest = link.removePrefix("$SCHEME://").takeIf { it != link } ?: return null
            val parts = rest.substringBefore('?').trim('/').split('/').filter(String::isNotEmpty)
            return when (parts.firstOrNull()) {
                "home" -> Home
                "brief" -> Brief
                "map" -> Map
                "resorts" -> Resorts
                "profile" -> Profile
                "game" -> Game
                "area" -> parts.getOrNull(1)?.let { Area(it, parts.getOrNull(2)?.takeIf(AREA_TABS::contains)) }
                else -> null
            }
        }
    }
}
