package com.wetter.ski.demo

import android.content.Context
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.net.HttpURLConnection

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
        Regex(""".*/weather/ncast/.*""") to "weather_ncast_nearby",
        Regex(""".*/weather/fcast/.*""") to "weather_fcast_nearby",
        Regex(""".*/livecams/nearby/.*""") to "livecams_nearby",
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
            val json = context.assets.open("fixtures/$fixture.json").bufferedReader().use { it.readText() }
            builder.code(HttpURLConnection.HTTP_OK).message("OK").body(json.toResponseBody(JSON)).build()
        }
    }

    private companion object {
        val JSON = "application/json".toMediaType()
    }
}
