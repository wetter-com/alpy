package com.wetter.ski.core.host

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * The paid alternative of the pay-or-okay consent (wetter.com: Premium via `PremiumRepository` and the shop).
 * Premium users skip the consent screen and get the CMP's premium configuration, with everything off.
 */
interface SubscriptionProvider {
    val isPremium: StateFlow<Boolean>

    /** Localised price per month, e.g. "€0.99"; null while unknown. */
    val monthlyPrice: StateFlow<String?>

    /** False until the store product is set up for this app. */
    val canPurchase: Boolean

    /** True for a demo implementation that does not charge anything. */
    val isDemo: Boolean get() = false

    /** Runs the store purchase; true when the user is premium afterwards. */
    suspend fun purchase(activity: Activity): Boolean

    /** Where a premium user manages or cancels the subscription (the store; the demo simply ends it). */
    fun manage(activity: Activity)
}
