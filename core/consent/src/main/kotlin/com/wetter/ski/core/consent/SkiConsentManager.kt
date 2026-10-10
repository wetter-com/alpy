package com.wetter.ski.core.consent

import android.app.Activity
import android.util.Log
import com.wetter.ski.core.host.ConsentDisplayReason
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.ConsentState.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset

/**
 * The ski app's consent with the wetter.com app's PUR logic (`ConsentManager`, `ConsentResurfaceManager`,
 * `PURManager`, `ConsentLifecycleObserver`, `ShopScreenViewModel.finalizePurchase`).
 *
 * When the PUR screen is shown, checked in this order at every start:
 * 1. no decision yet ([ConsentDisplayReason.APP_INSTALL]);
 * 2. the screen was shown and the app closed without a choice ([ConsentDisplayReason.UNFINISHED_PUR]);
 * 3. forced resurface: a configured resurface date after the last decision, or a decision 13 months old;
 * 4. the CMP asks for it (new configuration or services, [ConsentDisplayReason.POLICY_UPDATE]);
 * 5. requested earlier, e.g. "Deny all" in the privacy settings ([ConsentDisplayReason.REQUESTED]);
 * 6. pay or okay: a free user without every (non-ignored) service accepted.
 * Back in the foreground ([refresh]) only a forced resurface interrupts at once; other reasons wait for the next start.
 *
 * Decisions: "Accept & continue" lets the user in. In the privacy settings, "Deny all" or a partial choice by a free
 * user brings the PUR screen back at once (and on the next start if the app is closed). Premium users never see it:
 * after buying, the premium configuration is loaded, everything is declined, and one opt-in screen asks about
 * pseudonymous analytics.
 */
@Suppress("TooManyFunctions")
class SkiConsentManager(
    private val engine: ConsentEngine,
    private val scope: CoroutineScope,
    private val isPremium: StateFlow<Boolean>,
    private val persistence: ConsentPersistence,
    private val resurfaceAtMillis: Long? = null,
    private val now: () -> Long = System::currentTimeMillis,
) : ConsentProvider {

    private val _state = MutableStateFlow(ConsentState.Loading)
    override val state: StateFlow<ConsentState> = _state.asStateFlow()
    override val hasSettingsScreen: Boolean get() = engine.hasSettingsScreen

    private var job: Job? = null
    private var partners: Int? = null

    init {
        // bought (or ended) Premium: other configuration, then the opt-in (wetter.com finalizePurchase)
        scope.launch {
            isPremium.drop(1).collect { premium -> load(Mode.PREMIUM_CHANGED.takeIf { premium } ?: Mode.COLD_START) }
        }
    }

    /** Called once from Application.onCreate. */
    fun start() = load(Mode.COLD_START)

    override fun retry() = load(Mode.RETRY)

    override fun refresh() {
        if (_state.value.status == Status.DECIDED) load(Mode.WARM_RESUME)
    }

    /** A validated connection is back: start the CMP again if it failed (AA-5640). */
    fun onNetworkAvailable() {
        if (_state.value.status == Status.UNAVAILABLE) load(Mode.RETRY)
    }

    private enum class Mode { COLD_START, WARM_RESUME, RETRY, PREMIUM_CHANGED }

    private fun load(mode: Mode) {
        if (job?.isActive == true) return
        if (mode != Mode.WARM_RESUME) _state.value = ConsentState.Loading
        job = scope.launch {
            val premium = isPremium.value
            val status = runCatching {
                engine.start(premium)
            }.onFailure { Log.w(TAG, "Consent platform unavailable", it) }.getOrNull()
            if (status == null) {
                // the retry should feel like work, not an instant error
                if (mode == Mode.RETRY) delay(RETRY_FEEDBACK_MILLIS)
                if (mode != Mode.WARM_RESUME) _state.value = ConsentState(Status.UNAVAILABLE)
                return@launch
            }
            partners = status.partners
            if (mode == Mode.PREMIUM_CHANGED) {
                decide(premium) { engine.denyAll() }
                _state.value = ConsentState(Status.PREMIUM_OPT_IN, partners = partners)
                return@launch
            }
            val reason = displayReason(status, premium)
            _state.value = when {
                reason == null -> ConsentState(Status.DECIDED, status.decision.granted, partners)
                // Premium users get no PUR: everything declined unless they opt in (wetter.com: premium + requested =
                // no screen)
                premium -> premiumNeedsDecision(status)
                mode == Mode.WARM_RESUME && reason !in IMMEDIATE_REASONS -> {
                    persistence.consentRequested = true
                    persistence.lastDisplayReason = reason
                    _state.value // keep using the app; the screen comes on the next start
                }
                else -> required(reason)
            }
        }
    }

    internal fun displayReason(status: EngineStatus, premium: Boolean): ConsentDisplayReason? = when {
        !persistence.userMadeConsentDecision -> ConsentDisplayReason.APP_INSTALL
        persistence.purDisplayedButUnprocessed && !premium -> ConsentDisplayReason.UNFINISHED_PUR
        else -> forcedResurface() ?: when {
            status.shouldCollect -> ConsentDisplayReason.POLICY_UPDATE
            persistence.consentRequested && !premium -> ConsentDisplayReason.REQUESTED
            !premium && !status.decision.allAccepted -> ConsentDisplayReason.PUR_REQUIRED
            else -> null
        }
    }

    /** Decisions at or before this moment are 13 months old: the TC string has expired. */
    private fun expiryThreshold(): Instant =
        Instant.ofEpochMilli(now()).atZone(ZoneOffset.UTC).minusMonths(MAX_AGE_MONTHS).toInstant()

    /** wetter.com `ConsentResurfaceManager.shouldForceConsentResurface`. */
    private fun forcedResurface(): ConsentDisplayReason? {
        val last = persistence.lastConsentActionMillis
        val expired = last != null &&
            !Instant.ofEpochMilli(last).isAfter(expiryThreshold())
        val forced = last == null || (resurfaceAtMillis != null && resurfaceAtMillis > last) || expired
        if (forced) persistence.resurfaceRequired = true
        if (!forced && !persistence.resurfaceRequired) return null
        return if (expired) ConsentDisplayReason.TC_STRING_EXPIRED else ConsentDisplayReason.FORCED_RESURFACE
    }

    private fun premiumNeedsDecision(status: EngineStatus): ConsentState {
        if (!status.shouldCollect && persistence.userMadeConsentDecision) {
            return ConsentState(
                Status.DECIDED,
                status.decision.granted,
                partners
            )
        }
        decide(premium = true) { engine.denyAll() }
        return ConsentState(Status.PREMIUM_OPT_IN, partners = partners)
    }

    private fun required(reason: ConsentDisplayReason): ConsentState {
        persistence.lastDisplayReason = reason
        return ConsentState(Status.REQUIRED, partners = partners, reason = reason)
    }

    override fun onScreenShown() {
        persistence.purDisplayedButUnprocessed = true // wetter.com setConsentDisplayed
        engine.track(ConsentFirstLayerEvent.SHOWN)
    }

    override fun acceptAll() {
        decide(isPremium.value) {
            engine.acceptAll()
        }?.let { _state.value = ConsentState(Status.DECIDED, it.granted, partners) }
    }

    /** From the in-app Privacy Center: a free user who declines gets the PUR screen again (and on the next start). */
    override fun denyAll() {
        val premium = isPremium.value
        decide(premium) { engine.denyAll() }?.let {
            if (!premium) persistence.consentRequested = true
            _state.value = afterChoice(it, premium)
        }
    }

    override fun save(granted: Set<ConsentPurpose>) {
        val premium = isPremium.value
        decide(premium) { engine.save(granted) }?.let { _state.value = afterChoice(it, premium) }
    }

    override suspend fun openSettings(activity: Activity) {
        val premium = isPremium.value
        val result = engine.openSettings(activity) ?: return // closed without a choice: nothing changes
        recordDecision()
        if (result.interaction == SettingsInteraction.DENY_ALL && !premium) persistence.consentRequested = true
        _state.value = when (result.interaction) {
            SettingsInteraction.ACCEPT_ALL -> ConsentState(Status.DECIDED, result.decision.granted, partners)
            else -> afterChoice(result.decision, premium)
        }
    }

    override fun completePremiumOptIn(analytics: Boolean) {
        // wetter.com: the opt-in switches on the tracking consents (analytics and crash reports)
        val decision = if (analytics) {
            decide(true) { engine.save(setOf(ConsentPurpose.ANALYTICS, ConsentPurpose.CRASH_REPORTS)) }
        } else {
            decide(true) { engine.denyAll() }
        }
        _state.value = ConsentState(Status.DECIDED, decision?.granted.orEmpty(), partners)
    }

    override fun track(event: ConsentFirstLayerEvent) = engine.track(event)

    /** Pay or okay after a choice: a free user without everything accepted sees the PUR screen again. */
    private fun afterChoice(decision: ConsentDecision, premium: Boolean): ConsentState =
        if (!premium && !decision.allAccepted) {
            required(ConsentDisplayReason.PUR_REQUIRED)
        } else {
            ConsentState(Status.DECIDED, decision.granted, partners)
        }

    private inline fun decide(premium: Boolean, action: () -> ConsentDecision): ConsentDecision? =
        runCatching(action)
            .onSuccess { recordDecision() }
            .onFailure { Log.w(TAG, "Could not save the consent decision (premium=$premium)", it) }
            .getOrNull()

    /** wetter.com `recordConsentAction` + `recordUserInteraction`. */
    private fun recordDecision() {
        val at = now()
        persistence.lastConsentActionMillis = resurfaceAtMillis?.takeIf { it > at } ?: at
        persistence.resurfaceRequired = false
        persistence.userMadeConsentDecision = true
        persistence.consentRequested = false
        persistence.purDisplayedButUnprocessed = false
    }

    companion object {
        const val MAX_AGE_MONTHS = 13L
        private const val RETRY_FEEDBACK_MILLIS = 1_000L
        private const val TAG = "SkiConsent"

        /** Reasons that interrupt a running session (wetter.com IMMEDIATE_RESURFACE_REASONS). */
        val IMMEDIATE_REASONS = setOf(ConsentDisplayReason.FORCED_RESURFACE)
    }
}
