package com.wetter.ski.core.consent

import android.app.Activity
import android.content.Context
import com.usercentrics.sdk.BannerSettings
import com.usercentrics.sdk.GeneralStyleSettings
import com.usercentrics.sdk.SecondLayerStyleSettings
import com.usercentrics.sdk.UserDecision
import com.usercentrics.sdk.Usercentrics
import com.usercentrics.sdk.UsercentricsAnalyticsEventType
import com.usercentrics.sdk.UsercentricsBanner
import com.usercentrics.sdk.UsercentricsImage
import com.usercentrics.sdk.UsercentricsOptions
import com.usercentrics.sdk.UsercentricsServiceConsent
import com.usercentrics.sdk.UsercentricsUserInteraction
import com.usercentrics.sdk.models.common.UsercentricsLoggerLevel
import com.usercentrics.sdk.models.settings.UsercentricsConsentType
import com.usercentrics.sdk.services.tcf.TCFDecisionUILayer
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentPurpose
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Usercentrics, set up like the wetter.com app (`privacy/UsercentricsConsentService`): settings ID per country,
 * explicit consent, TCF calls when the configuration has TCF 2.2 enabled, the SDK's own second layer with the
 * app logo. The first layer is the app's own screen (as in the wetter.com app's `CMPScreen`).
 */
class UsercentricsConsentEngine(
    private val context: Context,
    private val config: ConsentConfig,
    private val mapping: ServiceMapping,
    private val logoRes: Int? = null,
) : ConsentEngine {

    override val hasSettingsScreen = true
    private var tcf = false
    private var settingsId: String? = null

    override suspend fun start(premium: Boolean): EngineStatus {
        val id = config.settingsIdFor(premium)
        // another configuration (became premium): end the old session first, as
        // `ConsentRepository.checkForUpdatedParameters`
        if (settingsId != null && settingsId != id) {
            runCatching {
                suspendCancellableCoroutine { c ->
                    Usercentrics.instance.clearUserSession(
                        { c.resume(Unit) },
                        { c.resume(Unit) }
                    )
                }
            }
        }
        settingsId = id
        // initialize() again after a failure is how the wetter.com app retries (reinitializeIfNot)
        Usercentrics.initialize(
            context,
            UsercentricsOptions(
                settingsId = id,
                defaultLanguage = config.language,
                loggerLevel = if (config.debug) UsercentricsLoggerLevel.DEBUG else UsercentricsLoggerLevel.NONE,
            ),
        )
        val ready = suspendCancellableCoroutine { c ->
            Usercentrics.isReady({ if (c.isActive) c.resume(it) }, { if (c.isActive) c.resumeWithException(it) })
        }
        val cmp = Usercentrics.instance.getCMPData()
        tcf = cmp.settings.tcf2Enabled
        // wetter.com counts the TCF vendors; without TCF the services of the configuration
        val partners = if (tcf) {
            suspendCancellableCoroutine { c ->
                Usercentrics.instance.getTCFData {
                    c.resume(it.vendors.size)
                }
            }
        } else {
            cmp.services.size
        }
        return EngineStatus(ready.shouldCollectConsent, decision(ready.consents), partners)
    }

    override fun track(event: ConsentFirstLayerEvent) {
        runCatching {
            Usercentrics.instance.track(
                when (event) {
                    ConsentFirstLayerEvent.SHOWN -> UsercentricsAnalyticsEventType.CMP_SHOWN
                    ConsentFirstLayerEvent.ACCEPT_ALL -> UsercentricsAnalyticsEventType.ACCEPT_ALL_FIRST_LAYER
                    ConsentFirstLayerEvent.PRIVACY_POLICY_LINK -> UsercentricsAnalyticsEventType.PRIVACY_POLICY_LINK
                    ConsentFirstLayerEvent.IMPRINT_LINK -> UsercentricsAnalyticsEventType.IMPRINT_LINK
                },
            )
        }
    }

    override fun acceptAll(): ConsentDecision = decision(
        if (tcf) {
            Usercentrics.instance.acceptAllForTCF(TCFDecisionUILayer.FIRST_LAYER, UsercentricsConsentType.EXPLICIT)
        } else {
            Usercentrics.instance.acceptAll(UsercentricsConsentType.EXPLICIT)
        },
    )

    override fun denyAll(): ConsentDecision = decision(
        if (tcf) {
            Usercentrics.instance.denyAllForTCF(TCFDecisionUILayer.FIRST_LAYER, UsercentricsConsentType.EXPLICIT)
        } else {
            Usercentrics.instance.denyAll(UsercentricsConsentType.EXPLICIT)
        },
    )

    override fun save(granted: Set<ConsentPurpose>): ConsentDecision {
        val services = Usercentrics.instance.getConsents().map { it.toCmpService() }
        val decisions = ConsentPurpose.entries.flatMap { p ->
            mapping.servicesFor(p, services).map { UserDecision(it.templateId, p in granted) }
        }
        return decision(Usercentrics.instance.saveDecisions(decisions, UsercentricsConsentType.EXPLICIT))
    }

    override suspend fun openSettings(activity: Activity): SettingsResult? = suspendCancellableCoroutine { c ->
        val settings = BannerSettings(
            generalStyleSettings = GeneralStyleSettings(logo = logoRes?.let { UsercentricsImage.ImageDrawableId(it) }),
            // opened from the app's settings: closing without a choice must be possible
            secondLayerStyleSettings = SecondLayerStyleSettings(showCloseButton = true),
        )
        UsercentricsBanner(activity, settings).showSecondLayer { response ->
            val interaction = when (response?.userInteraction) {
                UsercentricsUserInteraction.ACCEPT_ALL -> SettingsInteraction.ACCEPT_ALL
                UsercentricsUserInteraction.DENY_ALL -> SettingsInteraction.DENY_ALL
                UsercentricsUserInteraction.GRANULAR -> SettingsInteraction.GRANULAR
                else -> null
            }
            val result = if (response != null && interaction != null) {
                SettingsResult(
                    interaction,
                    decision(response.consents)
                )
            } else {
                null
            }
            if (c.isActive) c.resume(result)
        }
    }

    private fun decision(consents: List<UsercentricsServiceConsent>) = mapping.decision(
        consents.map { it.toCmpService() }
    )

    private fun UsercentricsServiceConsent.toCmpService() =
        CmpService(templateId, dataProcessor, status, history.maxOfOrNull { it.timestampInMillis })
}
