package com.wetter.ski.feature.planner.conditions

import com.wetter.ski.core.network.MatlocqApi
import com.wetter.ski.core.network.model.ClimateDto
import com.wetter.ski.core.network.model.WarningsNearbyDto
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import java.time.OffsetDateTime
import kotlin.math.roundToInt

/** An official weather warning (storm, heavy snow, frost …) for the resort's region. */
data class WeatherWarning(
    val id: String,
    val headline: String,
    /** 1 (minor) to 4 (extreme). */
    val severity: Int,
    val until: OffsetDateTime?,
    /** When it starts; null when the service gives no start. */
    val from: OffsetDateTime? = null,
    /** What it warns of, as the service names it ("STORM", "SNOW"); null when unknown. */
    val group: String? = null,
)

/** Avalanche danger (European scale 1–5, from the wetter.com ski area) and the region's weather warnings. */
data class Safety(val avalancheLevel: Int? = null, val warnings: List<WeatherWarning> = emptyList()) {
    val isEmpty get() = avalancheLevel == null && warnings.isEmpty()
}

/** Long-term averages of one month at the nearest climate station. */
data class ClimateMonth(val month: Int, val sunHoursPerDay: Double?, val tempMax: Int?, val tempMin: Int?)

data class ResortClimate(val station: String?, val months: List<ClimateMonth>)

/** Everything the app knows about the conditions at a resort, from the wetter.com APIs. */
data class ResortConditions(
    val forecast: MountainForecast? = null,
    val safety: Safety = Safety(),
    /** wetter.com's written forecast for today. */
    val forecastText: String? = null,
    val climate: ResortClimate? = null,
)

/**
 * Conditions at a resort from the wetter.com matlocq API: forecast (`weather/ncast` + `fcast`), warnings, the written
 * forecast, climate and the ski area's avalanche level. Each part may fail on its own (offline, not available for the
 * region); the HTTP cache keeps the answers for offline use.
 */
class ConditionsRepository(private val api: MatlocqApi) {

    suspend fun forecast(resort: Resort): MountainForecast? = coroutineScope {
        val ncast = async { runCatching { api.getNcastNearby(resort.latitude, resort.longitude) }.getOrNull() }
        val fcast = async { runCatching { api.getFcastNearby(resort.latitude, resort.longitude) }.getOrNull() }
        MountainForecast.from(ncast.await(), fcast.await())
    }

    suspend fun safety(resort: Resort, now: OffsetDateTime = OffsetDateTime.now()): Safety = coroutineScope {
        val avalanche = async { avalanche(resort).getOrNull() }
        val warnings = async { warnings(resort, now) }
        Safety(avalanche.await(), warnings.await())
    }

    /** The official weather warnings of the resort's region that are active or still to come, strongest first. */
    suspend fun warnings(resort: Resort, now: OffsetDateTime = OffsetDateTime.now()): List<WeatherWarning> =
        runCatching { api.getWarningsNearby(resort.latitude, resort.longitude) }.getOrNull()?.active(now).orEmpty()

    /**
     * The ski area's official avalanche level (1 to 5): null when the area has no bulletin (no ski area, no level),
     * a failure when the bulletin could not be loaded.
     */
    suspend fun avalanche(resort: Resort): Result<Int?> {
        val id = resort.skiAreaId ?: return Result.success(null)
        return runCatching { api.getSkiArea(id).avalancheInformation.warningLevel?.takeIf { it in AVALANCHE_LEVELS } }
    }

    suspend fun conditions(resort: Resort, today: LocalDate = LocalDate.now()): ResortConditions = coroutineScope {
        val forecast = async { forecast(resort) }
        val safety = async { safety(resort) }
        val text = async {
            runCatching { api.getForecastTexts(resort.latitude, resort.longitude) }.getOrNull()?.items.orEmpty()
                .filterNotNull()
                .let { items ->
                    items.firstOrNull { it.date?.startsWith(today.toString()) == true } ?: items.firstOrNull()
                }
                ?.long?.joinToString(" ")?.takeIf { it.isNotBlank() }
        }
        val climate = async {
            runCatching { api.getClimateNearby(resort.latitude, resort.longitude, limit = 1, distance = CLIMATE_KM) }
                .getOrNull()?.items?.firstOrNull()?.toClimate()
        }
        ResortConditions(forecast.await(), safety.await(), text.await(), climate.await())
    }

    private fun WarningsNearbyDto.active(now: OffsetDateTime): List<WeatherWarning> = activeWarnings.mapNotNull { w ->
        val until = w.expires?.let { runCatching { OffsetDateTime.parse(it) }.getOrNull() }
        val headline = w.headline?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        if (until != null && until.isBefore(now)) return@mapNotNull null
        val from = (w.onset ?: w.effective)?.let { runCatching { OffsetDateTime.parse(it) }.getOrNull() }
        WeatherWarning(w.id ?: headline, headline, w.severity ?: 1, until, from, w.groups?.firstOrNull())
    }.sortedByDescending { it.severity }

    private fun ClimateDto.toClimate(): ResortClimate? {
        val months = climateData.mapNotNull { m ->
            val month = m.month?.takeIf { it in MONTHS } ?: return@mapNotNull null
            ClimateMonth(month, m.sunshineHoursAverage, m.tempMaxAverage?.roundToInt(), m.tempMinAverage?.roundToInt())
        }.sortedBy { it.month }
        return months.takeIf { it.isNotEmpty() }?.let { ResortClimate(location.label, it) }
    }

    private companion object {
        val AVALANCHE_LEVELS = 1..5
        val MONTHS = 1..12
        const val CLIMATE_KM = 50
    }
}
