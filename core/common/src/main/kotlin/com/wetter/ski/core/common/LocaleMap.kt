package com.wetter.ski.core.common

/**
 * Port of `helpers/availableCountries.ts`, `helpers/localeMap.ts` and `app/common/getTimezone.ts`.
 * The "country" is wetter.com's two-letter product key, which is a mix of country and language codes.
 */
object LocaleMap {
    private val acceptLanguage: Map<String, String> = mapOf(
        "at" to "de-AT",
        "ch" to "de-CH",
        "cs" to "cs-CZ",
        "da" to "da-DK",
        "de" to "de-DE",
        "es" to "es-ES",
        "fr" to "fr-FR",
        "it" to "it-IT",
        "nl" to "nl-NL",
        "pl" to "pl-PL",
        "ro" to "ro-RO",
        "sk" to "sk-SK",
        "sv" to "sv-SE",
        "uk" to "en-GB",
        "us" to "en-US",
    )

    private val fallbackTimezones: Map<String, String> = mapOf(
        "de" to "Europe/Berlin",
        "at" to "Europe/Vienna",
        "ch" to "Europe/Zurich",
        "pl" to "Europe/Warsaw",
        "cs" to "Europe/Prague",
        "da" to "Europe/Copenhagen",
        "es" to "Europe/Madrid",
        "fr" to "Europe/Paris",
        "it" to "Europe/Rome",
        "nl" to "Europe/Amsterdam",
        "ro" to "Europe/Bucharest",
        "sk" to "Europe/Bratislava",
        "sv" to "Europe/Stockholm",
        "uk" to "Europe/London",
        "us" to "America/New_York",
    )

    val availableCountries: Set<String> get() = acceptLanguage.keys

    const val DEFAULT_COUNTRY = "de"

    fun isAvailableCountry(country: String?): Boolean = country != null && country in acceptLanguage

    /** DACH products share the German UI but differ in `Accept-Language` and content. */
    fun isDach(country: String): Boolean = country == "de" || country == "at" || country == "ch"

    fun acceptLanguageFor(country: String): String =
        acceptLanguage[country] ?: acceptLanguage.getValue(DEFAULT_COUNTRY)

    /** `getTimezone(timezone, country)`: API value first, then a per-country fallback. */
    fun timezoneFor(country: String, apiTimezone: String? = null): String =
        apiTimezone ?: fallbackTimezones[country] ?: fallbackTimezones.getValue(DEFAULT_COUNTRY)
}
