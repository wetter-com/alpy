package com.wetter.ski.core.host

import java.util.Locale
import kotlinx.coroutines.flow.StateFlow

/**
 * Replacement for the WebView bridge's `getInitialConfig()`.
 *
 * @property locale UI locale, e.g. `de-AT`. Drives translations and date formatting.
 * @property country Two-letter wetter.com country code in lower case (`de`, `at`, `ch`, `pl`, ...).
 *   Drives the `Accept-Language` header and country-specific behaviour (e.g. Austrian playlist).
 * @property use24HourFormat `false` mirrors `i18n.use12HourFormat = true` in the bridge.
 * @property isPay Premium/ad-free user. Only used for analytics parity (no ads are rendered natively).
 * @property mobileWebType Value reported in analytics; the WebView used `web-app-react/android`.
 */
data class SkiHostConfig(
    val locale: Locale,
    val country: String,
    val use24HourFormat: Boolean = true,
    val isPay: Boolean = false,
    val mobileWebType: String = "native-android",
)

interface SkiHostConfigProvider {
    val config: StateFlow<SkiHostConfig>
}
