package com.wetter.ski.feature.data

import com.wetter.ski.core.common.LocaleMap
import com.wetter.ski.core.common.SkiResult
import com.wetter.ski.core.network.MatlocqApi
import com.wetter.ski.core.network.model.DailyForecastDto
import com.wetter.ski.core.network.model.NowcastDto
import com.wetter.ski.core.network.model.SkiAreaCountriesDto
import com.wetter.ski.core.network.model.SkiAreaDto
import com.wetter.ski.core.network.model.SkiAreasDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/** Combined ncast + fcast days for one coordinate (`api/combinedWeatherNearby.ts`). */
data class CombinedWeather(
    val timezone: String,
    val forecast: List<DailyForecastDto>,
    val nowcast: NowcastDto?,
)

/**
 * Data access for the ski screens. Mirrors the error semantics of `network/matlocq/api`:
 * most failures become [SkiResult.Empty] (`null` on the web), the list keeps a distinction between
 * "404 = no results" and real errors.
 */
class SkiAreaRepository(private val api: MatlocqApi) {

    private val skiAreaCache = ConcurrentHashMap<String, SkiAreaDto>()
    private val weatherCache = ConcurrentHashMap<String, CombinedWeather>()

    suspend fun getSkiAreas(params: SkiAreaListParams): SkiResult<SkiAreasDto> = try {
        val dto = api.getSkiAreas(
            limit = SkiAreaListParams.ITEMS_PER_PAGE,
            offset = params.offset,
            sortType = params.sortType.apiValue,
            sortDirection = params.sortDirection.apiValue,
            latitude = params.latitude,
            longitude = params.longitude,
            reviews = params.reviews.takeIf { it.isNotEmpty() }?.joinToString(",") { it.apiValue },
            status = if (params.onlyOpen) "open" else null,
            seasonMonths = params.seasonMonths.takeIf { it.isNotEmpty() }?.joinToString(","),
            country = params.country,
        )
        dto.items.forEach { skiAreaCache[it.id] = it }
        SkiResult.Success(dto)
    } catch (e: HttpException) {
        if (e.code() == java.net.HttpURLConnection.HTTP_NOT_FOUND) SkiResult.Empty else SkiResult.Error(e)
    } catch (e: IOException) {
        SkiResult.Error(e)
    } catch (e: SerializationException) {
        SkiResult.Error(e)
    }

    suspend fun getSkiAreaCountries(): SkiResult<SkiAreaCountriesDto> = apiCall { api.getSkiAreaCountries() }

    suspend fun getSkiArea(id: String): SkiResult<SkiAreaDto> {
        skiAreaCache[id]?.let { return SkiResult.Success(it) }
        return apiCall { api.getSkiArea(id).also { skiAreaCache[id] = it } }
    }

    /** ncast and fcast are fetched in parallel; a failing half is simply left out, as on the web. */
    suspend fun getCombinedWeather(latitude: Double, longitude: Double, country: String): CombinedWeather {
        val key = "$latitude,$longitude,$country"
        weatherCache[key]?.let { return it }
        return coroutineScope {
            val ncast = async { runCatching { api.getNcastNearby(latitude, longitude) }.getOrNull() }
            val fcast = async { runCatching { api.getFcastNearby(latitude, longitude) }.getOrNull() }
            val n = ncast.await()
            val f = fcast.await()
            CombinedWeather(
                timezone = LocaleMap.timezoneFor(country, n?.location?.timezone ?: f?.location?.timezone),
                forecast = (n?.forecast?.dailyForecasts ?: emptyList()) + (f?.forecast?.dailyForecasts ?: emptyList()),
                nowcast = n?.nowcast,
            ).also { if (n != null || f != null) weatherCache[key] = it }
        }
    }
}

private val com.wetter.ski.core.network.model.SkiAreaReviewType.apiValue: String
    get() = when (this) {
        com.wetter.ski.core.network.model.SkiAreaReviewType.FREESTYLE -> "freestyle"
        com.wetter.ski.core.network.model.SkiAreaReviewType.SNOW -> "snow"
        com.wetter.ski.core.network.model.SkiAreaReviewType.FAMILIES -> "families"
        com.wetter.ski.core.network.model.SkiAreaReviewType.ON_MOUNTAIN_DINING -> "onMountainDining"
        com.wetter.ski.core.network.model.SkiAreaReviewType.BEGINNER -> "beginner"
        com.wetter.ski.core.network.model.SkiAreaReviewType.FREERIDE -> "freeride"
        com.wetter.ski.core.network.model.SkiAreaReviewType.APRES -> "apres"
    }

/** Network, HTTP and parsing failures become [SkiResult.Error]; anything else is a bug and crashes. */
private inline fun <T> apiCall(block: () -> T): SkiResult<T> = try {
    SkiResult.Success(block())
} catch (e: HttpException) {
    SkiResult.Error(e)
} catch (e: IOException) {
    SkiResult.Error(e)
} catch (e: SerializationException) {
    SkiResult.Error(e)
}
