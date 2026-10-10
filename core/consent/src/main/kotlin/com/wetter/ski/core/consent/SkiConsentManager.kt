package com.wetter.ski.core.consent

import android.app.Activity
import android.util.Log
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.ConsentState.Status
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * The ski app's consent, with the wetter.com app's rules (`ConsentManager`, `ConsentResurfaceManager`, `PURManager`):
 * - pay or okay: a non-premium user who has not accepted every service sees the consent screen again
 *   ("Accept & continue" or "Subscribe to Premium"); declining in the Privacy Center leads back to it;
 * - premium users get the premium configuration with everything declined and never see the screen;
 *   they can switch services on in the privacy settings;
 * - ask again when the CMP says so (first start, new configuration version or services) or when the last
 *   decision is [MAX_AGE_MONTHS] months old (the TCF string's 13 months);
 * - re-checked when the app returns to the foreground (`ConsentLifecycleObserver`);
 * - nothing that needs consent runs before a decision.
 */
class SkiConsentManager(
    private val engine: ConsentEngine,
    private val scope: CoroutineScope,
    private val isPremium: StateFlow<Boolean>,
    private val now: () -> Long = System::currentTimeMillis,
) : ConsentProvider {

    private val _state = MutableStateFlow(ConsentState.Loading)
    override val state: StateFlow<ConsentState> = _state.asStateFlow()
    override val hasSettingsScreen: Boolean get() = engine.hasSettingsScreen

    private var job: Job? = null
    private var partners: Int? = null

    init {
        // buying Premium (or ending it) switches to the other configuration, as `ShopScreenViewModel.finalizePurchase`
        scope.launch { isPremium.drop(1).collect { load(showLoading = true) } }
    }

    /** Called once from Application.onCreate. */
    fun start() = load(showLoading = true)

    override fun retry() = load(showLoading = true)

    override fun refresh() {
        if (_state.value.status == Status.DECIDED) load(showLoading = false)
    }

    private fun load(showLoading: Boolean) {
        if (job?.isActive == true) return
        if (showLoading) _state.value = ConsentState.Loading
        job = scope.launch {
            val premium = isPremium.value
            runCatching { engine.start(premium) }
                .onFailure { Log.w(TAG, "Consent platform unavailable", it) }
                .onSuccess { status ->
                    partners = status.partners
                    when {
                        needsDecision(status) && premium -> apply(premium) { engine.denyAll() }
                        else -> _state.value = evaluate(status, premium)
                    }
                }
                .onFailure { if (showLoading) _state.value = ConsentState(Status.UNAVAILABLE) }
        }
    }

    override fun acceptAll() = apply(isPremium.value) { engine.acceptAll() }
    override fun denyAll() = apply(isPremium.value) { engine.denyAll() }
    override fun save(granted: Set<ConsentPurpose>) = apply(isPremium.value) { engine.save(granted) }

    override suspend fun openSettings(activity: Activity) {
        engine.openSettings(activity)?.let { _state.value = afterDecision(it, isPremium.value) }
    }

    override fun track(event: ConsentFirstLayerEvent) = engine.track(event)

    internal fun evaluate(status: EngineStatus, premium: Boolean): ConsentState =
        if (needsDecision(status)) ConsentState(Status.REQUIRED, partners = partners) else afterDecision(status.decision, premium)

    /** Pay or okay: without Premium only "everything accepted" lets the user in. */
    private fun afterDecision(decision: ConsentDecision, premium: Boolean): ConsentState =
        if (!premium && !decision.allAccepted) ConsentState(Status.REQUIRED, partners = partners)
        else ConsentState(Status.DECIDED, decision.granted, partners)

    private fun needsDecision(status: EngineStatus) = status.shouldCollect || isExpired(status.decision.decidedAtMillis)

    private fun isExpired(decidedAt: Long?): Boolean {
        decidedAt ?: return false // a decision without a date: trust the CMP's shouldCollect
        val expiry = Instant.ofEpochMilli(decidedAt).atZone(ZoneOffset.UTC).plusMonths(MAX_AGE_MONTHS).toInstant()
        return !Instant.ofEpochMilli(now()).isBefore(expiry)
    }

    private inline fun apply(premium: Boolean, action: () -> ConsentDecision) {
        runCatching(action)
            .onSuccess { _state.value = afterDecision(it, premium) }
            .onFailure { Log.w(TAG, "Could not save the consent decision", it) }
    }

    companion object {
        const val MAX_AGE_MONTHS = 13L
        private const val TAG = "SkiConsent"
    }
}
