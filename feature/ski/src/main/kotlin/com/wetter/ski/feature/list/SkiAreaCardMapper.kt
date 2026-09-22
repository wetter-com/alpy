package com.wetter.ski.feature.list

import com.wetter.ski.core.common.LocaleMap
import com.wetter.ski.core.common.SkiFormatters
import com.wetter.ski.core.network.model.SkiAreaDto
import com.wetter.ski.feature.data.CombinedWeather
import com.wetter.ski.feature.data.SkiAssets
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class SkiAreaCardMapper {

    private val seasonFormat = DateTimeFormatter.ofPattern("dd.MM.")

    fun map(dto: SkiAreaDto, country: String): SkiAreaCardUi {
        val timezone = ZoneId.of(LocaleMap.timezoneFor(country))
        val overall = dto.slopeMeters.overall
        return SkiAreaCardUi(
            id = dto.id,
            name = dto.name,
            region = dto.locationInformation.region?.name,
            imageUrl = dto.sponsoring.headerImageUrl?.takeIf { dto.sponsoring.isSponsored } ?: SkiAssets.listThumbnail(dto.id),
            isSponsored = dto.sponsoring.isSponsored,
            isOpen = dto.season.open,
            avalancheLevel = dto.avalancheInformation.warningLevel?.takeIf { it >= MIN_AVALANCHE_LEVEL },
            distanceLabel = dto.meta?.distance?.let { SkiFormatters.distance(it * 1000, SkiFormatters.DistanceUnit.KM) },
            seasonStart = dto.season.start?.let { formatSeasonDate(it, timezone) },
            seasonEnd = dto.season.end?.let { formatSeasonDate(it, timezone) },
            elevationLabel = "${dto.coordinates.mountain.elevation?.let(SkiFormatters::jsNumber) ?: ""} m",
            slopes = overall?.let {
                SlopeShareUi(
                    blue = share(dto.slopeMeters.blue, it),
                    red = share(dto.slopeMeters.red, it),
                    black = share(dto.slopeMeters.black, it),
                    totalLabel = "${SkiFormatters.jsNumber(it / 1000)} km",
                    showBar = it > 0,
                )
            },
            reviews = dto.reviews.filter { it.tags != null && it.type != null }.map { it.type!! }.sortedBy { it.ordinal },
            latitude = dto.coordinates.mountain.latitude,
            longitude = dto.coordinates.mountain.longitude,
        )
    }

    fun mapWeather(weather: CombinedWeather): CardWeatherState {
        val summary = weather.forecast.firstOrNull()?.summary ?: return CardWeatherState.Unavailable
        return CardWeatherState.Loaded(
            iconUrl = summary.weatherAggregated.iconUrl,
            description = summary.weatherAggregated.text,
            max = SkiFormatters.temperature(summary.temperature.max),
            min = SkiFormatters.temperature(summary.temperature.min),
        )
    }

    private fun share(part: Double?, overall: Double): Float =
        if (part == null || overall <= 0) 0f else (part / overall).toFloat().coerceIn(0f, 1f)

    private fun formatSeasonDate(iso: String, zone: ZoneId): String? =
        runCatching { OffsetDateTime.parse(iso).atZoneSameInstant(zone).format(seasonFormat) }.getOrNull()

    private companion object {
        const val MIN_AVALANCHE_LEVEL = 2
    }
}
