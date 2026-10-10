package com.wetter.ski.feature.planner

import java.time.format.DateTimeFormatter
import java.util.Locale

// The UI copy is English for now, so dates are English too: no "tomorrow, Samstag" on a German phone.
// Switch to the device locale together with the move of the texts to strings.xml.
private val UiLocale: Locale = Locale.ENGLISH

const val MINUTES_PER_HOUR = 60
const val METRES_PER_KM = 1000

/** "Saturday" */
val DayNameFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE", UiLocale)

/** "Sat 10 Oct" */
val ShortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", UiLocale)

/** "Saturday, 10 Oct" */
val LongDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM", UiLocale)

/** "42 min", "1 h 35" */
fun formatDrive(minutes: Int): String = if (minutes < MINUTES_PER_HOUR) {
    "$minutes min"
} else {
    "${minutes / MINUTES_PER_HOUR} h ${"%02d".format(minutes % MINUTES_PER_HOUR)}"
}

/** "2 500 m" with a space as thousands separator, in every locale. */
fun formatMetres(metres: Int): String =
    if (metres >= METRES_PER_KM) "${metres / METRES_PER_KM} ${"%03d".format(metres % METRES_PER_KM)} m" else "$metres m"
