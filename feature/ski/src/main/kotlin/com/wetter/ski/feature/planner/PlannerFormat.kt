package com.wetter.ski.feature.planner

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

const val MINUTES_PER_HOUR = 60
const val METRES_PER_KM = 1000

// Dates in the app's language (English, German, French or Italian); read on every use, so a language switch applies.

/** "Saturday", "Samstag" */
val DayNameFormat: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())

/** "Sat 10 Oct", "Sa. 10 Okt." */
val ShortDateFormat: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())

/** When saved data is from: "09:12" today, else "14 Oct, 09:12" ("14 Okt., 09:12"). */
fun formatSavedAt(millis: Long, zone: ZoneId = ZoneId.systemDefault(), today: LocalDate = LocalDate.now(zone)): String {
    val at = Instant.ofEpochMilli(millis).atZone(zone)
    val time = at.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    if (at.toLocalDate() == today) return time
    return "${at.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))}, $time"
}

/** "Saturday, 10 Oct", "Samstag, 10 Okt." */
val LongDateFormat: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault())

/** "42 min", "1 h 35" */
/** Drive time, or null when it is unknown (ski areas found through the search far away or without a location). */
fun formatDriveOrNull(minutes: Int): String? = minutes.takeIf { it > 0 }?.let(::formatDrive)

/** "AT · Zillertal · 42 min": the parts that are known, separated by dots. */
fun dotted(vararg parts: String?): String = parts.filterNot { it.isNullOrBlank() }.joinToString(" · ")

fun formatDrive(minutes: Int): String = if (minutes < MINUTES_PER_HOUR) {
    "$minutes min"
} else {
    "${minutes / MINUTES_PER_HOUR} h ${"%02d".format(minutes % MINUTES_PER_HOUR)}"
}

/** "2 500 m" with a space as thousands separator, in every locale. */
fun formatMetres(metres: Int): String =
    if (metres >= METRES_PER_KM) "${metres / METRES_PER_KM} ${"%03d".format(metres % METRES_PER_KM)} m" else "$metres m"
