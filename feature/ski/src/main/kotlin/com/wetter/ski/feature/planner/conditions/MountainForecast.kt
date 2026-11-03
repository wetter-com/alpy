package com.wetter.ski.feature.planner.conditions

import com.wetter.ski.core.network.model.DailyForecastDto
import com.wetter.ski.core.network.model.FcastNearbyDto
import com.wetter.ski.core.network.model.ForecastHourlyDto
import com.wetter.ski.core.network.model.NcastNearbyDto
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import kotlin.math.roundToInt

/** One forecast day at a resort, in the resort's local time. Wind in km/h, temperatures in °C. */
data class MountainDay(
    val date: LocalDate,
    /** New snow of the day in cm (wetter.com's `freshSnow`). */
    val freshSnowCm: Int = 0,
    val sunHours: Double = 0.0,
    /** Average cloud cover in eighths. */
    val cloudsEighths: Int? = null,
    val gustsKmh: Int? = null,
    val windKmh: Int? = null,
    val tempMin: Int? = null,
    val tempMax: Int? = null,
    /** Altitude in metres above which precipitation falls as snow. */
    val snowLineM: Int? = null,
    val uvMax: Int? = null,
    val windchillMin: Int? = null,
    val precProbability: Int? = null,
    val rainMm: Double = 0.0,
    val weatherText: String? = null,
    val iconCode: String? = null,
)

/** One forecast hour at a resort, in the resort's local time. */
data class MountainHour(
    /** End of the hour (wetter.com's `date`), as the wind holds count it. */
    val time: LocalDateTime,
    val temperature: Int? = null,
    val gustsKmh: Int? = null,
    val windKmh: Int? = null,
    val precProbability: Int? = null,
    val cloudsEighths: Int? = null,
    val windchill: Int? = null,
    /** l/m² in the hour; [snowCm] the part that falls as snow. */
    val precMm: Double = 0.0,
    val snowCm: Double = 0.0,
    /** Direction the wind comes from, in degrees (0 = north). */
    val windDegree: Int? = null,
    /** wetter.com icon code ("d_110"), see AlpyWeatherIcons. */
    val iconCode: String? = null,
) {
    /** Start of the hour: the hour the forecast is for (07 = 07:00 to 08:00). */
    val start: LocalDateTime get() = time.minusHours(1)
}

/** The forecast of a resort: the short-term days (`ncast`) followed by the long-term ones (`fcast`). */
data class MountainForecast(val days: List<MountainDay>, val hours: List<MountainHour>) {
    fun day(date: LocalDate): MountainDay? = days.firstOrNull { it.date == date }

    companion object {
        /** As the web's `combinedWeatherNearby`: the fcast days after the last ncast day are appended. */
        fun from(ncast: NcastNearbyDto?, fcast: FcastNearbyDto?): MountainForecast? {
            val short = ncast?.forecast?.dailyForecasts.orEmpty()
            val lastShort = short.mapNotNull { localDate(it.date) }.maxOrNull()
            val long = fcast?.forecast?.dailyForecasts.orEmpty()
                .filter { day -> lastShort == null || localDate(day.date)?.isAfter(lastShort) == true }
            val all = short + long
            if (all.isEmpty()) return null
            return MountainForecast(
                days = all.mapNotNull(::mountainDay),
                hours = all.flatMap { it.hourly }.mapNotNull(
                    ::mountainHour
                ).distinctBy { it.time }.sortedBy { it.time },
            )
        }
    }
}

private fun localDate(iso: String?): LocalDate? = localDateTime(iso)?.toLocalDate()

private fun localDateTime(iso: String?): LocalDateTime? =
    iso?.let { runCatching { OffsetDateTime.parse(it).toLocalDateTime() }.getOrNull() }

private fun Double?.rounded(): Int? = this?.roundToInt()

private fun mountainDay(day: DailyForecastDto): MountainDay? {
    val date = localDate(day.date) ?: return null
    val summary = day.summary
    return if (summary == null) {
        MountainDay(date)
    } else {
        MountainDay(
            date = date,
            freshSnowCm = summary.freshSnow.rounded() ?: 0,
            sunHours = summary.sunHours ?: 0.0,
            cloudsEighths = summary.clouds.avg.rounded(),
            gustsKmh = summary.wind.gusts.value.rounded(),
            windKmh = summary.wind.max.rounded(),
            tempMin = summary.temperature.min.rounded(),
            tempMax = summary.temperature.max.rounded(),
            snowLineM = (summary.snowLine.max ?: summary.snowLine.min).rounded(),
            uvMax = summary.uvIndex.max.rounded(),
            windchillMin = summary.windchill.min.rounded(),
            precProbability = summary.prec.probability.rounded(),
            rainMm = summary.prec.rain ?: 0.0,
            weatherText = summary.weatherAggregated.text,
            iconCode = iconCode(summary.weatherAggregated.iconUrl),
        )
    }
}

private fun mountainHour(hour: ForecastHourlyDto): MountainHour? {
    val time = localDateTime(hour.date ?: hour.to) ?: return null
    return MountainHour(
        time = time,
        temperature = hour.temperature.avg.rounded(),
        gustsKmh = hour.wind.gusts.value.rounded(),
        windKmh = hour.wind.speed.rounded(),
        precProbability = hour.prec.probability.rounded(),
        cloudsEighths = hour.clouds.eights.rounded(),
        windchill = hour.windchill.rounded(),
        precMm = hour.prec.sum ?: 0.0,
        snowCm = (hour.prec.snow ?: 0.0) / SNOW_MM_PER_CM,
        windDegree = hour.wind.degree.rounded(),
        iconCode = iconCode(hour.weatherAggregated.iconUrl),
    )
}

/** The web shows `prec.snow` divided by 10 as centimetres of new snow. */
private const val SNOW_MM_PER_CM = 10.0

/** ".../iconsv2/d110/icon.svg" or ".../n_60.svg" → "d_110" / "n_60". */
internal fun iconCode(url: String?): String? =
    url?.let {
        Regex(
            """/([dn])_?(\d+)(?:/icon)?\.svg"""
        ).find(it)
    }?.let { "${it.groupValues[1]}_${it.groupValues[2]}" }
