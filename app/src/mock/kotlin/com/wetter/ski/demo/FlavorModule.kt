package com.wetter.ski.demo

import com.wetter.ski.core.host.SubscriptionProvider
import com.wetter.ski.core.network.MATLOCQ_EXTRA_INTERCEPTORS
import okhttp3.Interceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * `mock` flavor: serves the JSON fixtures copied from the web app's `testing/mockedResponses`
 * instead of calling the API, and a demo Premium without payment.
 */
val flavorModule = module {
    single<List<Interceptor>>(MATLOCQ_EXTRA_INTERCEPTORS) { listOf(FixtureInterceptor(androidContext())) }
    single { DemoSubscriptionProvider(androidContext()) } bind SubscriptionProvider::class
}
