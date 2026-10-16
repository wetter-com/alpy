package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET /warnings/nearby/{lat}/{lng}/` (`types/warningsNearby.ts`): official weather warnings of the region. */
@Serializable
data class WarningsNearbyDto(
    val regionId: String? = null,
    val regionName: String? = null,
    val highestWarnGroup: String? = null,
    val highestWarnGroupText: String? = null,
    val highestWarnGroupCode: Int? = null,
    val activeWarnings: List<ActiveWarningDto> = emptyList(),
)

@Serializable
data class ActiveWarningDto(
    val id: String? = null,
    val groupCodes: List<Int>? = null,
    val groups: List<String>? = null,
    val headline: String? = null,
    /** 1 (minor) to 4 (extreme), as the warning services grade them. */
    val severity: Int? = null,
    val severityLabel: String? = null,
    val onset: String? = null,
    val effective: String? = null,
    val expires: String? = null,
)

/** `GET /weather/forecast/{lat}/{lng}/texts/` (`types/forecastTexts.ts`): wetter.com's written forecast per day. */
@Serializable
data class ForecastTextsDto(val items: List<ForecastTextDto?> = emptyList())

@Serializable
data class ForecastTextDto(
    val date: String? = null,
    val long: List<String> = emptyList(),
    val short: List<String> = emptyList(),
)

/** `GET /climate/by-coordinates/{lat}/{lng}/` (`types/climate.ts`): long-term monthly averages of nearby stations. */
@Serializable
data class ClimateNearbyDto(val items: List<ClimateDto> = emptyList())

@Serializable
data class ClimateDto(
    val id: Int? = null,
    val periodStart: String? = null,
    val periodEnd: String? = null,
    val location: ClimateLocationDto = ClimateLocationDto(),
    val climateData: List<ClimateMonthDto> = emptyList(),
)

@Serializable
data class ClimateLocationDto(
    val locationCode: String? = null,
    val countryName: String? = null,
    val label: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class ClimateMonthDto(
    /** 1 = January */
    val month: Int? = null,
    val tempMaxAverage: Double? = null,
    val tempMinAverage: Double? = null,
    val tempMaxAbsolute: Double? = null,
    val tempMinAbsolute: Double? = null,
    val rainDays: Double? = null,
    val rainMillisAverage: Double? = null,
    val relativeHumidityAverage: Double? = null,
    val sunshineHoursAverage: Double? = null,
)
