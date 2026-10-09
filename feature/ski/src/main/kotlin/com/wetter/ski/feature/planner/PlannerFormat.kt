package com.wetter.ski.feature.planner

import java.time.format.DateTimeFormatter
import java.util.Locale

// The UI copy is English for now, so dates are English too: no "tomorrow, Samstag" on a German phone.
// Switch to the device locale together with the move of the texts to strings.xml.
private val UiLocale: Locale = Locale.ENGLISH

/** "Saturday" */
val DayNameFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE", UiLocale)

/** "Sat 10 Oct" */
val ShortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", UiLocale)

/** "Saturday, 10 Oct" */
val LongDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM", UiLocale)

/** "42 min", "1 h 35" */
fun formatDrive(minutes: Int): String = if (minutes < 60) "$minutes min" else "${minutes / 60} h ${"%02d".format(minutes % 60)}"

/** "2 500 m" with a space as thousands separator, in every locale. */
fun formatMetres(metres: Int): String =
    if (metres >= 1000) "${metres / 1000} ${"%03d".format(metres % 1000)} m" else "$metres m"
