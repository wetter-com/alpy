package com.wetter.ski.demo

import android.app.Activity
import android.content.Context
import androidx.core.content.edit
import com.wetter.ski.core.host.SubscriptionProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * `mock` flavour only: "Subscribe" turns Premium on without any payment, so the pay-or-okay flow can be tried.
 * The live flavour uses [com.wetter.ski.demo.billing.StoreSubscriptionProvider].
 */
class DemoSubscriptionProvider(context: Context) : SubscriptionProvider {
    private val prefs = context.getSharedPreferences("demo_premium", Context.MODE_PRIVATE)
    private val premium = MutableStateFlow(prefs.getBoolean(KEY, false))

    override val isPremium: StateFlow<Boolean> = premium.asStateFlow()
    override val monthlyPrice: StateFlow<String?> = MutableStateFlow(null)
    override val canPurchase = true
    override val isDemo = true

    override suspend fun purchase(activity: Activity): Boolean {
        set(true)
        return true
    }

    override fun manage(activity: Activity) = set(false)

    private fun set(value: Boolean) {
        prefs.edit { putBoolean(KEY, value) }
        premium.value = value
    }

    private companion object { const val KEY = "premium" }
}
