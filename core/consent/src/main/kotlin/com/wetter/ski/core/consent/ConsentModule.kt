package com.wetter.ski.core.consent

import android.content.Context
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.SubscriptionProvider
import kotlinx.coroutines.MainScope
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Koin: the consent manager for [config]; needs a [SubscriptionProvider] (pay or okay).
 * Call `get<SkiConsentManager>().start()` in Application.onCreate.
 */
fun consentModule(config: ConsentConfig, logoRes: Int? = null) = module {
    single {
        val context: Context = get()
        val engine = if (config.usesUsercentrics) {
            val mapping = ServiceMapping(config.templateIds, purIgnore = config.purIgnoreTemplateIds)
            UsercentricsConsentEngine(context, config, mapping, logoRes)
        } else {
            LocalConsentEngine(context.getSharedPreferences("ski_consent", Context.MODE_PRIVATE))
        }
        SkiConsentManager(
            engine, MainScope(), get<SubscriptionProvider>().isPremium,
            PrefsConsentPersistence(context.getSharedPreferences("ski_consent_flags", Context.MODE_PRIVATE)),
            resurfaceAtMillis = config.resurfaceAtMillis,
        ).also { NetworkReconnect.register(context, it) }
    } bind ConsentProvider::class
}
