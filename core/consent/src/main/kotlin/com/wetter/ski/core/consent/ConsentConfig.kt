package com.wetter.ski.core.consent

import com.wetter.ski.core.host.ConsentPurpose

/**
 * Consent set-up of the ski app. As in the wetter.com app (`UsercentricsSettingsId`) the Usercentrics settings ID
 * depends on premium status and country: premium, German, non-German. These are the ski app's own IDs, never the
 * wetter.com app's. Blank IDs = no Usercentrics: the decision stays on the device ([LocalConsentEngine]), for
 * development and the mock flavour only.
 */
data class ConsentConfig(
    val settingsId: String,
    val nonGermanSettingsId: String = "",
    val premiumSettingsId: String = "",
    /** Two-letter language for the CMP texts, e.g. "de". */
    val language: String,
    /** Country of the user's locale, e.g. "DE". */
    val country: String,
    /** Usercentrics template IDs per purpose, from the CMP configuration. Empty = match by service name. */
    val templateIds: Map<ConsentPurpose, Set<String>> = emptyMap(),
    val debug: Boolean = false,
) {
    fun settingsIdFor(premium: Boolean): String = when {
        premium && premiumSettingsId.isNotBlank() -> premiumSettingsId
        country.equals("DE", ignoreCase = true) || nonGermanSettingsId.isBlank() -> settingsId
        else -> nonGermanSettingsId
    }

    val usesUsercentrics: Boolean get() = settingsId.isNotBlank()
}
