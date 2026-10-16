package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET /weather/ncast/{lat}/{lng}` (`types/ncastNearby.ts`): current weather + short-term forecast. */
@Serializable
data class NcastNearbyDto(
    val nowcast: NowcastDto? = null,
    val nearcast: NearcastDto? = null,
    val forecast: ForecastDto = ForecastDto(),
    val location: WeatherLocationDto = WeatherLocationDto(),
)

/** `GET /weather/fcast/{lat}/{lng}` (`types/fcastNearby.ts`): long-term daily forecast. */
@Serializable
data class FcastNearbyDto(
    val forecast: ForecastDto = ForecastDto(),
    val location: WeatherLocationDto = WeatherLocationDto(),
)

@Serializable
data class WeatherLocationDto(val timezone: String? = null)

@Serializable
data class ForecastDto(val dailyForecasts: List<DailyForecastDto> = emptyList())

/** `types/nowcast.ts` */
@Serializable
data class NowcastDto(
    val date: String,
    val temperature: Double? = null,
    val weatherAggregated: WeatherAggregatedDto = WeatherAggregatedDto(),
    val isNight: Boolean? = null,
    val hasWarnings: Boolean? = null,
)

@Serializable
data class WeatherAggregatedDto(
    val state: Int? = null,
    val text: String? = null,
    val iconUrl: String? = null,
)

/** `types/nearcast.ts` – precipitation radar teaser data. */
@Serializable
data class NearcastDto(
    val hasPrecipitationNearby: Boolean = false,
    val valueRange: ValueRangeDto? = null,
    val title: String? = null,
    val items: List<NearcastItemDto> = emptyList(),
    val tempNoData: Boolean? = null,
) {
    @Serializable
    data class ValueRangeDto(
        val start: Double? = null,
        val end: Double? = null,
        val values: ValuesDto = ValuesDto(),
    )

    @Serializable
    data class ValuesDto(
        val rain: List<LegendValueDto> = emptyList(),
        val snow: List<LegendValueDto> = emptyList(),
    )

    @Serializable
    data class LegendValueDto(
        val value: Double? = null,
        val text: String? = null,
        val color: ColorDto = ColorDto(),
    )

    @Serializable
    data class NearcastItemDto(
        val date: String,
        val value: Double? = null,
        val precType: String? = null,
        val text: String? = null,
        val color: ColorDto = ColorDto(),
    )

    /** RGB(A) components 0..255 for light and dark mode. */
    @Serializable
    data class ColorDto(
        val lightMode: List<Int> = emptyList(),
        val darkMode: List<Int> = emptyList(),
    )
}

/** `types/forecast.ts` `DailyForecast` */
@Serializable
data class DailyForecastDto(
    /** ISO date-time of the day start, e.g. `2025-01-10T00:00:00+01:00` */
    val date: String,
    val astronomy: AstronomyDto = AstronomyDto(),
    val summary: ForecastSummaryDto? = null,
    val spaces: List<ForecastSpaceDto> = emptyList(),
    val hourly: List<ForecastHourlyDto> = emptyList(),
)

/** `types/forecastAstronomy.ts` */
@Serializable
data class AstronomyDto(
    val dawn: String? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val moonrise: String? = null,
    val moonset: String? = null,
    val moonphase: ValueTextDto = ValueTextDto(),
    val moonzodiac: ValueTextDto = ValueTextDto(),
)

@Serializable
data class ValueTextDto(val value: Double? = null, val text: String? = null)

@Serializable
data class MinMaxDto(val min: Double? = null, val max: Double? = null)

@Serializable
data class MinMaxAvgDto(val min: Double? = null, val max: Double? = null, val avg: Double? = null)

@Serializable
data class PrecDto(
    /** l/m² */
    val sum: Double? = null,
    val rain: Double? = null,
    /** mm (the web divides by 100 for cm) */
    val snow: Double? = null,
    /** percent */
    val probability: Double? = null,
    @kotlinx.serialization.SerialName("class") val precClass: Int? = null,
)

@Serializable
data class GustsDto(val value: Double? = null, val text: String? = null)

@Serializable
data class SnowLineDto(val min: Double? = null, val max: Double? = null, val unit: String? = null)

/** `types/forecastSummary.ts` – whole-day aggregate. */
@Serializable
data class ForecastSummaryDto(
    val from: String,
    val to: String,
    val temperature: MinMaxDto = MinMaxDto(),
    val weatherAggregated: WeatherAggregatedDto = WeatherAggregatedDto(),
    val prec: PrecDto = PrecDto(),
    val wind: SummaryWindDto = SummaryWindDto(),
    val windchill: MinMaxDto = MinMaxDto(),
    val pressure: MinMaxAvgDto = MinMaxAvgDto(),
    val relativeHumidity: MinMaxAvgDto = MinMaxAvgDto(),
    val clouds: MinMaxAvgDto = MinMaxAvgDto(),
    val snowLine: SnowLineDto = SnowLineDto(),
    val uvIndex: MinMaxDto = MinMaxDto(),
    val freshSnow: Double? = null,
    val sunHours: Double? = null,
    val rainHours: Double? = null,
)

@Serializable
data class SummaryWindDto(
    val unit: String? = null,
    val direction: String? = null,
    val text: String? = null,
    val avg: Double? = null,
    val min: Double? = null,
    val max: Double? = null,
    val degree: Double? = null,
    val gusts: GustsDto = GustsDto(),
    val significantWind: Boolean? = null,
)

/** `types/forecastSpace.ts` – day part (morning/afternoon/evening/night). */
@Serializable
data class ForecastSpaceDto(
    val type: String,
    val typeLabel: String? = null,
    val from: String,
    val to: String,
    val temperature: MinMaxDto = MinMaxDto(),
    val weatherAggregated: WeatherAggregatedDto = WeatherAggregatedDto(),
    val prec: PrecDto = PrecDto(),
    val wind: SummaryWindDto = SummaryWindDto(),
    val windchill: MinMaxDto = MinMaxDto(),
    val pressure: MinMaxAvgDto = MinMaxAvgDto(),
    val relativeHumidity: MinMaxAvgDto = MinMaxAvgDto(),
    val clouds: MinMaxAvgDto = MinMaxAvgDto(),
    val snowLine: SnowLineDto = SnowLineDto(),
    val uvIndex: MinMaxDto = MinMaxDto(),
    val freshSnow: Double? = null,
    val sunHours: Double? = null,
    val rainHours: Double? = null,
    val isNight: Boolean? = null,
)

/** `types/forecastHourly.ts` */
@Serializable
data class ForecastHourlyDto(
    /** The hour the values are for (end of the [from]–[to] period), e.g. `2025-04-02T00:00:00+02:00` */
    val date: String? = null,
    val from: String,
    val to: String,
    val period: Int? = null,
    val weatherAggregated: WeatherAggregatedDto = WeatherAggregatedDto(),
    val prec: PrecDto = PrecDto(),
    val temperature: HourlyTemperatureDto = HourlyTemperatureDto(),
    val relativeHumidity: Double? = null,
    val pressure: Double? = null,
    val clouds: HourlyCloudsDto = HourlyCloudsDto(),
    val wind: HourlyWindDto = HourlyWindDto(),
    val uvIndex: Double? = null,
    val windchill: Double? = null,
    val isNight: Boolean = false,
    val hasWarnings: Boolean = false,
) {
    @Serializable
    data class HourlyTemperatureDto(val avg: Double? = null)

    @Serializable
    data class HourlyCloudsDto(
        val high: Double? = null,
        val low: Double? = null,
        val middle: Double? = null,
        val eights: Double? = null,
    )

    @Serializable
    data class HourlyWindDto(
        val unit: String? = null,
        val direction: String? = null,
        val text: String? = null,
        val speed: Double? = null,
        val degree: Double? = null,
        val gusts: GustsDto = GustsDto(),
        val significationWind: Boolean? = null,
    )
}
