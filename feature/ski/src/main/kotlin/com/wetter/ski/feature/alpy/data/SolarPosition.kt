package com.wetter.ski.feature.alpy.data

import java.time.ZonedDateTime
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Where the sun is: azimuth from north, clockwise, and altitude above the horizon, both in degrees. */
data class SunPosition(val azimuth: Double, val altitude: Double)

/** The sun's position for a place and time (NOAA's approximation, good to a fraction of a degree). */
object SolarPosition {
    @Suppress("MagicNumber") // the NOAA equations
    fun at(latitude: Double, longitude: Double, time: ZonedDateTime): SunPosition {
        val utc = time.withZoneSameInstant(java.time.ZoneOffset.UTC)
        val dayOfYear = utc.dayOfYear
        val hour = utc.hour + utc.minute / 60.0
        val gamma = 2 * Math.PI / 365 * (dayOfYear - 1 + (hour - 12) / 24)
        val equationOfTime = 229.18 * (
            0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma)
            )
        val declination = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val trueSolarMinutes = hour * 60 + equationOfTime + 4 * longitude
        val hourAngle = Math.toRadians(trueSolarMinutes / 4 - 180)
        val lat = Math.toRadians(latitude)
        val cosZenith = (sin(lat) * sin(declination) + cos(lat) * cos(declination) * cos(hourAngle)).coerceIn(-1.0, 1.0)
        val zenith = acos(cosZenith)
        val azimuth = Math.toDegrees(
            atan2(sin(hourAngle), cos(hourAngle) * sin(lat) - tan(declination) * cos(lat)),
        ) + 180
        return SunPosition(azimuth = azimuth % 360, altitude = 90 - Math.toDegrees(zenith))
    }
}
