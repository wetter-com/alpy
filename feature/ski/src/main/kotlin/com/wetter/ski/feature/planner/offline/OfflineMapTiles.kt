package com.wetter.ski.feature.planner.offline

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan

/** West, south, east and north edge in degrees. */
internal data class GeoBounds(val west: Double, val south: Double, val east: Double, val north: Double) {
    fun padded(degrees: Double) = GeoBounds(west - degrees, south - degrees, east + degrees, north + degrees)
}

/**
 * What the 3D map needs for an area in its relief style, the look it has without a connection: the terrain tiles and
 * the label fonts. Satellite imagery is not downloaded ahead (Esri's terms); the imagery a user looked at stays stored.
 */
internal object OfflineMapTiles {
    const val TERRAIN = "https://s3.amazonaws.com/elevation-tiles-prod/terrarium"
    const val GLYPHS = "https://demotiles.maplibre.org/font"

    /** The areas of `AREAS` in assets/map/app.js. */
    @Suppress("MagicNumber") // the bounds as in app.js
    private val AREA_BOUNDS = mapOf(
        "portes-du-soleil" to GeoBounds(6.60, 46.12, 6.95, 46.31),
        "zermatt" to GeoBounds(7.68, 45.88, 8.00, 46.14),
        "zillertal" to GeoBounds(11.60, 47.05, 12.12, 47.38),
    )

    /**
     * Zoom levels with the padding around the area in degrees: the map opens on the area with its surroundings, then
     * the detail zooms show the area itself (the terrain source ends at 14; MapLibre scales 13 up offline).
     */
    @Suppress("MagicNumber") // zoom levels and degrees
    private val ZOOMS = listOf(8..11 to 0.25, 12..13 to 0.03)

    /** The page's `text-font` stacks and the glyph ranges of Latin labels (incl. "–" and "·"). */
    private val FONTS = listOf("Noto%20Sans%20Regular", "Noto%20Sans%20Bold")
    private val GLYPH_RANGES = listOf("0-255", "256-511", "8192-8447")

    fun urls(areas: Collection<String>): List<String> =
        areas.flatMap(::terrain).distinct() + FONTS.flatMap { font -> GLYPH_RANGES.map { "$GLYPHS/$font/$it.pbf" } }

    fun terrain(area: String): List<String> {
        val bounds = AREA_BOUNDS[area] ?: return emptyList()
        return ZOOMS.flatMap { (zooms, padding) -> zooms.flatMap { tiles(bounds.padded(padding), it) } }
    }

    /** Terrarium tiles are addressed `{z}/{x}/{y}` (web mercator, y from the north). */
    fun tiles(bounds: GeoBounds, zoom: Int): List<String> {
        val xs = tileX(bounds.west, zoom)..tileX(bounds.east, zoom)
        val ys = tileY(bounds.north, zoom)..tileY(bounds.south, zoom)
        return xs.flatMap { x -> ys.map { y -> "$TERRAIN/$zoom/$x/$y.png" } }
    }

    fun tileX(longitude: Double, zoom: Int): Int = floor((longitude + HALF_TURN) / FULL_TURN * (1 shl zoom)).toInt()

    fun tileY(latitude: Double, zoom: Int): Int {
        val radians = Math.toRadians(latitude)
        return floor((1 - ln(tan(radians) + 1 / cos(radians)) / PI) / 2 * (1 shl zoom)).toInt()
    }
}

private const val HALF_TURN = 180.0
private const val FULL_TURN = 360.0
