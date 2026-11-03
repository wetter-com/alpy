package com.wetter.ski.core.network

import com.wetter.ski.core.network.model.ClimateNearbyDto
import com.wetter.ski.core.network.model.FcastNearbyDto
import com.wetter.ski.core.network.model.ForecastTextsDto
import com.wetter.ski.core.network.model.LivecamDto
import com.wetter.ski.core.network.model.LocationCodesDto
import com.wetter.ski.core.network.model.LocationDto
import com.wetter.ski.core.network.model.NcastNearbyDto
import com.wetter.ski.core.network.model.PlaylistDto
import com.wetter.ski.core.network.model.SearchResultDto
import com.wetter.ski.core.network.model.SkiAreaCountriesDto
import com.wetter.ski.core.network.model.SkiAreaDto
import com.wetter.ski.core.network.model.SkiAreaLiftsDto
import com.wetter.ski.core.network.model.SkiAreaSlopesDto
import com.wetter.ski.core.network.model.SkiAreasDto
import com.wetter.ski.core.network.model.SkiAreasNearbyDto
import com.wetter.ski.core.network.model.WarningsNearbyDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit definition of the matlocq endpoints used by the ski screens
 * (`network/matlocq/api` in the web app). Paths are relative to `.../web-app/v2/`.
 *
 * Error semantics are handled in the repositories: the web maps most failures to `null`
 * and a 404 on the list to an empty result.
 */
@Suppress("TooManyFunctions")
interface MatlocqApi {

    @GET("ski-areas/{id}")
    suspend fun getSkiArea(@Path("id") id: String): SkiAreaDto

    /** Array parameters (`reviews`, `seasonMonths`) are comma-joined, as in `fetcher()`. */
    @Suppress("LongParameterList")
    @GET("ski-areas/")
    suspend fun getSkiAreas(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("sortType") sortType: String? = null,
        @Query("sortDirection") sortDirection: String? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("reviews") reviews: String? = null,
        @Query("status") status: String? = null,
        @Query("seasonMonths") seasonMonths: String? = null,
        @Query("country") country: String? = null,
    ): SkiAreasDto

    @GET("ski-areas/countries")
    suspend fun getSkiAreaCountries(): SkiAreaCountriesDto

    @GET("ski-areas/{id}/lifts")
    suspend fun getSkiAreaLifts(@Path("id") id: String): SkiAreaLiftsDto

    @GET("ski-areas/{id}/slopes")
    suspend fun getSkiAreaSlopes(@Path("id") id: String): SkiAreaSlopesDto

    @GET("ski-areas/nearby/{latitude}/{longitude}/")
    suspend fun getSkiAreasNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
        @Query("limit") limit: Int,
        @Query("distance") distance: Int,
        /** `open`, `closed` or `openAndClosed` */
        @Query("status") status: String,
    ): SkiAreasNearbyDto

    /** Current weather + short-term daily forecasts for a coordinate (mountain or valley of a ski area). */
    @GET("weather/ncast/{latitude}/{longitude}")
    suspend fun getNcastNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): NcastNearbyDto

    /** Long-term daily forecasts; the web concatenates them after the ncast days. */
    @GET("weather/fcast/{latitude}/{longitude}")
    suspend fun getFcastNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): FcastNearbyDto

    @GET("livecams/nearby/{latitude}/{longitude}/")
    suspend fun getLivecamsNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
        @Query("limit") limit: Int,
        @Query("distance") distance: Int,
    ): List<LivecamDto>

    /** Search as you type (web app: `getAutosuggestSearch`); returns places, livecams, videos and ski areas. */
    @GET("search/autosuggest/{term}/")
    suspend fun autosuggest(@Path("term") term: String): SearchResultDto

    /** Places around a coordinate, closest first (web: `getLocationCodesNearby`). */
    @GET("locations/nearby/{latitude}/{longitude}/codes/")
    suspend fun getLocationCodesNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): LocationCodesDto

    @GET("locations/{code}/")
    suspend fun getLocation(@Path("code") code: String): LocationDto

    /** Official weather warnings around a coordinate (the web asks for DACH countries only). */
    @GET("warnings/nearby/{latitude}/{longitude}/")
    suspend fun getWarningsNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): WarningsNearbyDto

    /** wetter.com's written forecast for the coming days. */
    @GET("weather/forecast/{latitude}/{longitude}/texts/")
    suspend fun getForecastTexts(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
    ): ForecastTextsDto

    /** Monthly climate averages of the stations within [distance] km. */
    @GET("climate/by-coordinates/{latitude}/{longitude}/")
    suspend fun getClimateNearby(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double,
        @Query("limit") limit: Int,
        @Query("distance") distance: Int,
    ): ClimateNearbyDto

    @GET("playlists/{id}/")
    suspend fun getPlaylist(@Path("id") id: String, @Query("country") country: String): PlaylistDto
}
