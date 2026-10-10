package com.wetter.ski.demo

import com.wetter.ski.core.host.SubscriptionProvider
import com.wetter.ski.demo.billing.StoreSubscriptionProvider
import org.koin.dsl.module

/** `live` flavor talks to the real API; Premium comes from Google Play once the product exists. */
val flavorModule = module {
    single<SubscriptionProvider> { StoreSubscriptionProvider(BuildConfig.BILLING_PREMIUM_PRODUCT_ID) }
}
