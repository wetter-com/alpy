package com.wetter.ski.core.consent

import android.app.Activity
import com.wetter.ski.core.host.ConsentDisplayReason
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentPurpose.ANALYTICS
import com.wetter.ski.core.host.ConsentPurpose.MAP_SERVICES
import com.wetter.ski.core.host.ConsentState.Status
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** The wetter.com PUR rules, one test each (see SkiConsentManager). */
@OptIn(ExperimentalCoroutinesApi::class)
class SkiConsentManagerTest {
    private var now = ZonedDateTime.of(2026, 10, 10, 12, 0, 0, 0, ZoneOffset.UTC)
    private val all = ConsentPurpose.entries.toSet()

    private class MemoryPersistence : ConsentPersistence {
        override var userMadeConsentDecision = false
        override var consentRequested = false
        override var purDisplayedButUnprocessed = false
        override var lastConsentActionMillis: Long? = null
        override var resurfaceRequired = false
        override var lastDisplayReason: ConsentDisplayReason? = null
    }

    private class FakeEngine(var status: EngineStatus? = null, var fail: Boolean = false) : ConsentEngine {
        override val hasSettingsScreen = true
        var startedPremium: Boolean? = null
        var settingsResult: SettingsResult? = null
        var saved: Set<ConsentPurpose>? = null
        override suspend fun start(premium: Boolean): EngineStatus {
            startedPremium = premium
            return if (fail) error("offline") else status!!
        }
        override fun acceptAll() = ConsentDecision(ConsentPurpose.entries.toSet(), 1L, allAccepted = true)
        override fun denyAll() = ConsentDecision(emptySet(), 1L, allAccepted = false)
        override fun save(granted: Set<ConsentPurpose>) =
            ConsentDecision(
                granted,
                1L,
                allAccepted = granted == ConsentPurpose.entries.toSet()
            ).also { saved = granted }
        override suspend fun openSettings(activity: Activity): SettingsResult? = settingsResult
    }

    private val premium = MutableStateFlow(false)
    private val persistence = MemoryPersistence()

    private fun manager(
        engine: ConsentEngine,
        resurfaceAt: Long? = null,
        scope: CoroutineScope = CoroutineScope(UnconfinedTestDispatcher())
    ) =
        SkiConsentManager(engine, scope, premium, persistence, resurfaceAt, now = { millis(now) }).also { it.start() }

    private fun millis(t: ZonedDateTime) = t.toInstant().toEpochMilli()

    private fun fresh() = EngineStatus(shouldCollect = true, ConsentDecision(emptySet(), null), partners = 4)
    private fun accepted() = EngineStatus(
        shouldCollect = false,
        ConsentDecision(all, 1L, allAccepted = true),
        partners = 4
    )

    /** A user who accepted everything at [at]. */
    private fun decidedAt(at: ZonedDateTime) {
        persistence.userMadeConsentDecision = true
        persistence.lastConsentActionMillis = millis(at)
    }

    @Test fun `first start after install shows the PUR screen`() {
        val m = manager(FakeEngine(fresh()))
        assertEquals(Status.REQUIRED, m.state.value.status)
        assertEquals(ConsentDisplayReason.APP_INSTALL, m.state.value.reason)
        assertEquals(4, m.state.value.partners)
        assertFalse(m.state.value.allows(MAP_SERVICES))
    }

    @Test fun `accept and continue lets the user in and is remembered`() {
        val m = manager(FakeEngine(fresh()))
        m.onScreenShown()
        m.acceptAll()
        assertEquals(Status.DECIDED, m.state.value.status)
        assertTrue(m.state.value.allows(MAP_SERVICES) && m.state.value.allows(ANALYTICS))
        assertTrue(persistence.userMadeConsentDecision)
        assertFalse(persistence.purDisplayedButUnprocessed)
        assertEquals(Status.DECIDED, manager(FakeEngine(accepted())).state.value.status) // next start
    }

    @Test fun `app closed on the PUR screen shows it again on the next start`() {
        decidedAt(now.minusMonths(1))
        persistence.purDisplayedButUnprocessed = true
        assertEquals(ConsentDisplayReason.UNFINISHED_PUR, manager(FakeEngine(accepted())).state.value.reason)
    }

    @Test fun `a resurface date after the last decision asks again`() {
        decidedAt(now.minusDays(10))
        val m = manager(FakeEngine(accepted()), resurfaceAt = millis(now.minusDays(1)))
        assertEquals(ConsentDisplayReason.FORCED_RESURFACE, m.state.value.reason)
        m.acceptAll()
        assertEquals(
            Status.DECIDED,
            manager(FakeEngine(accepted()), resurfaceAt = millis(now.minusDays(1))).state.value.status
        )
    }

    @Test fun `a decision 13 months old asks again`() {
        decidedAt(now.minusMonths(12))
        assertEquals(Status.DECIDED, manager(FakeEngine(accepted())).state.value.status)
        decidedAt(now.minusMonths(13))
        assertEquals(ConsentDisplayReason.TC_STRING_EXPIRED, manager(FakeEngine(accepted())).state.value.reason)
    }

    @Test fun `a new CMP configuration asks again`() {
        decidedAt(now.minusMonths(1))
        assertEquals(
            ConsentDisplayReason.POLICY_UPDATE,
            manager(FakeEngine(accepted().copy(shouldCollect = true))).state.value.reason
        )
    }

    @Test fun `deny all in the privacy settings brings PUR back now and on the next start`() = runTest {
        decidedAt(now.minusMonths(1))
        val engine = FakeEngine(accepted())
        val m = manager(engine)
        engine.settingsResult = SettingsResult(
            SettingsInteraction.DENY_ALL,
            ConsentDecision(emptySet(), 2L, allAccepted = false),
        )
        m.openSettings(mockk())
        assertEquals(Status.REQUIRED, m.state.value.status)
        assertTrue(persistence.consentRequested)
        assertEquals(
            ConsentDisplayReason.UNFINISHED_PUR.takeIf { persistence.purDisplayedButUnprocessed }
                ?: ConsentDisplayReason.REQUESTED,
            manager(FakeEngine(accepted())).state.value.reason
        )
    }

    @Test fun `a partial choice brings PUR back, closing the settings changes nothing`() = runTest {
        decidedAt(now.minusMonths(1))
        val engine = FakeEngine(accepted())
        val m = manager(engine)
        engine.settingsResult = null
        m.openSettings(mockk())
        assertEquals(Status.DECIDED, m.state.value.status)
        engine.settingsResult = SettingsResult(
            SettingsInteraction.GRANULAR,
            ConsentDecision(setOf(MAP_SERVICES), 2L, allAccepted = false),
        )
        m.openSettings(mockk())
        assertEquals(ConsentDisplayReason.PUR_REQUIRED, m.state.value.reason)
    }

    @Test fun `back in the foreground only a forced resurface interrupts, other reasons wait for the next start`() {
        decidedAt(now.minusMonths(1))
        val engine = FakeEngine(accepted())
        val m = manager(engine)
        engine.status = accepted().copy(shouldCollect = true) // new configuration while the app runs
        m.refresh()
        assertEquals(Status.DECIDED, m.state.value.status)
        assertTrue(persistence.consentRequested)

        persistence.consentRequested = false
        val forced = manager(FakeEngine(accepted()))
        assertEquals(Status.DECIDED, forced.state.value.status)
        persistence.resurfaceRequired = true // a forced resurface came due while the app was in the background
        forced.refresh()
        assertEquals(ConsentDisplayReason.FORCED_RESURFACE, forced.state.value.reason)
    }

    @Test fun `buying premium loads the premium configuration, declines all, then asks for the opt-in`() {
        val engine = FakeEngine(fresh())
        val m = manager(engine)
        premium.value = true
        assertEquals(true, engine.startedPremium)
        assertEquals(Status.PREMIUM_OPT_IN, m.state.value.status)
        m.completePremiumOptIn(analytics = true)
        assertEquals(setOf(ANALYTICS, ConsentPurpose.CRASH_REPORTS), engine.saved)
        assertEquals(Status.DECIDED, m.state.value.status)
        assertFalse(m.state.value.allows(MAP_SERVICES))
    }

    @Test fun `premium users never get the PUR screen and may decline`() {
        premium.value = true
        decidedAt(now.minusMonths(1))
        val m = manager(FakeEngine(EngineStatus(false, ConsentDecision(emptySet(), 1L, allAccepted = false))))
        assertEquals(Status.DECIDED, m.state.value.status)
        m.denyAll()
        assertEquals(Status.DECIDED, m.state.value.status)
        assertFalse(persistence.consentRequested)
    }

    @Test fun `offline first start shows the error until a retry or the connection works`() = runTest {
        val engine = FakeEngine(fail = true)
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val m = manager(engine, scope = scope)
        scope.advanceUntilIdle()
        assertEquals(Status.UNAVAILABLE, m.state.value.status)
        engine.fail = false
        engine.status = fresh()
        m.onNetworkAvailable()
        scope.advanceUntilIdle()
        assertEquals(Status.REQUIRED, m.state.value.status)
    }
}
