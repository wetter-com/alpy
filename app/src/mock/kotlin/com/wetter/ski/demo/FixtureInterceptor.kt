package com.wetter.ski.demo

import android.content.Context
import android.net.Uri
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Serves the JSON fixtures in `assets/fixtures` (dumped from the web app's mocked responses)
 * instead of calling the matlocq API. Used by the `mock` flavor for offline development,
 * demos and screenshot tests.
 */
class FixtureInterceptor(private val context: Context) : Interceptor {

    private val routes: List<Pair<Regex, String>> = listOf(
        Regex(""".*/ski-areas/countries/?$""") to "ski_area_countries",
        Regex(""".*/ski-areas/nearby/[^/]+/[^/]+/?$""") to "ski_areas_nearby",
        Regex(""".*/ski-areas/[^/]+/lifts/?$""") to "ski_area_lifts",
        Regex(""".*/ski-areas/[^/]+/slopes/?$""") to "ski_area_slopes",
        Regex(""".*/ski-areas/?$""") to "ski_areas_page_1",
        Regex(""".*/ski-areas/[^/]+/?$""") to "ski_area_4105",
        // the alpine demo scenario (scripts/fixtures/alpine-scenario.mjs), moved to today
        Regex(""".*/weather/ncast/.*""") to "weather_ncast_alpine",
        Regex(""".*/weather/fcast/.*""") to "weather_fcast_alpine",
        Regex(""".*/weather/forecast/[^/]+/[^/]+/texts/?$""") to "forecast_texts_alpine",
        Regex(""".*/warnings/nearby/.*""") to "warnings_nearby_alpine",
        Regex(""".*/climate/by-coordinates/.*""") to "climate_nearby",
        Regex(""".*/livecams/nearby/.*""") to "livecams_nearby",
        Regex(""".*/search/autosuggest/[^/]+/?$""") to "search_autosuggest",
        Regex(""".*/locations/[^/]+/?$""") to "location_berlin",
        Regex(""".*/playlists/[^/]+/?$""") to "playlist",
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val fixture = routes.firstOrNull { (regex, _) -> regex.matches(path) }?.second
        val builder = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
        return if (fixture == null) {
            builder.code(HttpURLConnection.HTTP_NOT_FOUND).message("No fixture for $path")
                .body("""{"error":"no fixture for $path"}""".toResponseBody(JSON)).build()
        } else {
            val raw = context.assets.open("fixtures/$fixture.json").bufferedReader().use { it.readText() }
            val json = when {
                fixture == "search_autosuggest" -> filterSearch(raw, path)
                fixture.startsWith("weather_") && fixture.endsWith("_alpine") -> variedByPlace(movedToToday(raw), path)
                fixture.endsWith("_alpine") -> movedToToday(raw)
                else -> raw
            }
            builder.code(HttpURLConnection.HTTP_OK).message("OK").body(json.toResponseBody(JSON)).build()
        }
    }

    /** The fixture holds sample ski areas; like the real search, only names containing the term come back. */
    private fun filterSearch(raw: String, path: String): String {
        val term = Uri.decode(path.trimEnd('/').substringAfterLast('/')).lowercase()
        val root = JSONObject(raw)
        val all = root.getJSONArray("skiAreas")
        val hits = JSONArray()
        for (i in 0 until all.length()) {
            val item = all.getJSONObject(i)
            if (item.getString("title").lowercase().contains(term)) hits.put(item)
        }
        return root.put("skiAreas", hits).toString()
    }

    /** The scenario's dates start at [SCENARIO_START]; they move by the same days so its first day is today. */
    private fun movedToToday(raw: String): String {
        val days = ChronoUnit.DAYS.between(SCENARIO_START, LocalDate.now())
        return ISO_DATE.replace(raw) { LocalDate.parse(it.value).plusDays(days).toString() }
    }

    /**
     * The scenario is one forecast for every coordinate; for the score map each place gets its own clouds, gusts and
     * precipitation chance (made up, deterministic per coordinate) so the areas differ.
     */
    private fun variedByPlace(raw: String, path: String): String {
        val seed = COORDINATES.find(path)?.let { m ->
            (m.groupValues[1].toDouble() * GRID).toInt() * PRIME + (m.groupValues[2].toDouble() * GRID).toInt()
        }?.let { kotlin.math.abs(it) } ?: return raw
        val clouds = seed % CLOUD_STEPS - CLOUD_STEPS / 2
        val gusts = (seed / CLOUD_STEPS) % GUST_STEPS * GUST_STEP - GUST_SHIFT
        return raw
            .replace(EIGHTS) { "\"eights\": ${(it.groupValues[1].toInt() + clouds).coerceIn(0, MAX_EIGHTS)}" }
            .replace(GUSTS) { "${it.groupValues[1]}${(it.groupValues[2].toInt() + gusts).coerceAtLeast(0)}" }
    }

    private companion object {
        val JSON = "application/json".toMediaType()
        val COORDINATES = Regex("""/weather/[nf]cast/([\d.-]+)/([\d.-]+)""")
        val EIGHTS = Regex(""""eights":\s*(\d+)""")
        val GUSTS = Regex("""("gusts":\s*\{\s*"value":\s*)(\d+)""")
        const val GRID = 100
        const val PRIME = 31
        const val CLOUD_STEPS = 5
        const val GUST_STEPS = 4
        const val GUST_STEP = 12
        const val GUST_SHIFT = 12
        const val MAX_EIGHTS = 8

        /** Keep in sync with BASE_DATE in scripts/fixtures/alpine-scenario.mjs. */
        val SCENARIO_START: LocalDate = LocalDate.of(2025, 1, 10)
        val ISO_DATE = Regex("""\d{4}-\d{2}-\d{2}(?=T)""")
    }
}
