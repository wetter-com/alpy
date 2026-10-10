package com.wetter.ski.demo.billing

import android.app.Activity
import android.content.Intent
import androidx.core.net.toUri
import com.wetter.ski.core.host.SubscriptionProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Premium through Google Play, the paid side of pay or okay. Placeholder until the ski app has its own
 * subscription product: with [productId] empty (local.properties `snowthority.billing.premiumProductId`)
 * nobody is premium and "Subscribe" is shown as not available yet.
 *
 * To do with the product: add Play Billing (`com.android.billingclient:billing-ktx`), query [productId]
 * for [monthlyPrice], launch the purchase flow, acknowledge it, and restore [isPremium] from the
 * user's purchases on every start.
 */
class StoreSubscriptionProvider(private val productId: String) : SubscriptionProvider {
    override val isPremium: StateFlow<Boolean> = MutableStateFlow(false)
    override val monthlyPrice: StateFlow<String?> = MutableStateFlow(null)
    override val canPurchase: Boolean = false

    override suspend fun purchase(activity: Activity): Boolean = false

    override fun manage(activity: Activity) {
        val url = "https://play.google.com/store/account/subscriptions?package=${activity.packageName}" +
            (if (productId.isNotEmpty()) "&sku=$productId" else "")
        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    }
}
