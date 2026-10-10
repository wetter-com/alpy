package com.wetter.ski.core.common

import java.math.BigDecimal
import java.math.RoundingMode

/** Port of the `helpers/formatters` helpers. Output matches the web app byte for byte where it matters. */
object SkiFormatters {
    const val NOT_AVAILABLE = "k.A."
    private const val THOUSAND = 1000
    private const val DIGITS_PER_GROUP = 3
    private const val METERS_PER_KM = 1000.0
    private const val CM_PER_METER = 100

    /** JavaScript `Number.toString()`: no trailing `.0`, e.g. `3.0 -> "3"`, `3.5 -> "3.5"`. */
    fun jsNumber(value: Double): String =
        if (value == Math.rint(value) && !value.isInfinite()) value.toLong().toString() else value.toString()

    /** `formatTemperature`: `"3°"`, `"-2°"`, `"k.A."` when null. */
    fun temperature(value: Double?, noDegree: Boolean = false): String {
        if (value == null) return NOT_AVAILABLE
        val number = jsNumber(value)
        return if (noDegree) number else "$number°"
    }

    /** `formatNumber`: German decimal comma, `.` thousands separator for values >= 1000. */
    fun number(value: Double, precision: Int): String {
        val rounded = BigDecimal(value).setScale(precision, RoundingMode.HALF_UP)
        var formatted = rounded.toPlainString().replace('.', ',')
        if (value >= THOUSAND) {
            val (intPart, fraction) = formatted.split(',').let { it[0] to it.getOrNull(1) }
            val grouped = intPart.reversed().chunked(DIGITS_PER_GROUP).joinToString(".").reversed()
            formatted = if (fraction != null) "$grouped,$fraction" else grouped
        }
        return formatted
    }

    enum class DistanceUnit { KM, M, M_OR_KM, CM }

    /** `formatDistance`: [meters] to a string in the requested unit. */
    fun distance(
        meters: Double?,
        unit: DistanceUnit,
        precision: Int = 0,
        showUnit: Boolean = true,
        fallback: String = NOT_AVAILABLE,
    ): String {
        if (meters == null) return fallback
        fun withUnit(value: String, u: String) = if (showUnit) "$value $u" else value
        return when (unit) {
            DistanceUnit.KM -> withUnit(number(meters / METERS_PER_KM, precision), "km")
            DistanceUnit.M -> withUnit(number(meters, precision), "m")
            DistanceUnit.M_OR_KM ->
                if (meters < METERS_PER_KM) {
                    withUnit(
                        number(meters, precision),
                        "m"
                    )
                } else {
                    withUnit(number(meters / METERS_PER_KM, precision), "km")
                }
            DistanceUnit.CM -> withUnit(number(meters * CM_PER_METER, precision), "cm")
        }
    }
}
