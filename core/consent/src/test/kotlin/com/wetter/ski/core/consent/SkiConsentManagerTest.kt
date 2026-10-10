package com.wetter.ski.core.consent

import android.app.Activity
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentPurpose.ANALYTICS
import com.wetter.ski.core.host.ConsentPurpose.MAP_SERVICES
import com.wetter.ski.core.host.ConsentState.Status
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SkiConsentManagerTest {
    private val now = ZonedDateTime.of(2026, 10, 10, 12, 0, 0, 0, ZoneOffset.UTC)
    private fun millis(t: ZonedDateTime) = t.toInstant().toEpochMilli()
    private val all = ConsentPurpose.entries.toSet()

    private class FakeEngine(var status: EngineStatus? = null, var fail: Boolean = false) : ConsentEngine {
        override val hasSettingsScreen = true
        var startedPremium: Boolean? = null
        var settingsResult: ConsentDecision? = null
        override suspend fun start(premium: Boolean): EngineStatus { startedPremium = premium; return if (fail) error("offline") else status!! }
        override fun acceptAll() = ConsentDecision(ConsentPurpose.entries.toSet(), 1L, allAccepted = true)
        override fun denyAll() = ConsentDecision(emptySet(), 1L, allAccepted = false)
        override fun save(granted: Set<ConsentPurpose>) = ConsentDecision(granted, 1L, allAccepted = granted == ConsentPurpose.entries.toSet())
        override suspend fun openSettings(activity: Activity): ConsentDecision? = settingsResult
    }

    private val premium = MutableStateFlow(false)
    private fun manager(engine: ConsentEngine) =
        SkiConsentManager(engine, CoroutineScope(UnconfinedTestDispatcher()), premium, now = { millis(now) }).also { it.start() }

    private fun never() = EngineStatus(shouldCollect = true, ConsentDecision(emptySet(), null), partners = 4)

    @Test fun `first start asks for consent and allows nothing`() {
        val m = manager(FakeEngine(never()))
        assertEquals(Status.REQUIRED, m.state.value.status)
        assertEquals(4, m.state.value.partners)
        assertFalse(m.state.value.allows(MAP_SERVICES))
    }

    @Test fun `accept and continue lets a free user in`() {
        val m = manager(FakeEngine(never()))
        m.acceptAll()
        assertEquals(Status.DECIDED, m.state.value.status)
        assertTrue(m.state.value.allows(MAP_SERVICES) && m.state.value.allows(ANALYTICS))
    }

    @Test fun `pay or okay - declining or a partial choice brings a free user back to the screen`() {
        val m = manager(FakeEngine(never()))
        m.denyAll(); assertEquals(Status.REQUIRED, m.state.value.status)
        m.save(setOf(MAP_SERVICES)); assertEquals(Status.REQUIRED, m.state.value.status)
        m.save(all); assertEquals(Status.DECIDED, m.state.value.status)
    }

    @Test fun `a stored partial decision of a free user is asked again on start`() {
        val m = manager(FakeEngine(EngineStatus(false, ConsentDecision(setOf(MAP_SERVICES), millis(now.minusMonths(1)), allAccepted = false))))
        assertEquals(Status.REQUIRED, m.state.value.status)
    }

    @Test fun `premium users skip the screen with everything declined, and may opt in`() {
        premium.value = true
        val engine = FakeEngine(never())
        val m = manager(engine)
        assertEquals(true, engine.startedPremium)
        assertEquals(Status.DECIDED, m.state.value.status)
        assertFalse(m.state.value.allows(MAP_SERVICES))
        m.save(setOf(MAP_SERVICES)); assertEquals(Status.DECIDED, m.state.value.status); assertTrue(m.state.value.allows(MAP_SERVICES))
    }

    @Test fun `buying premium restarts with the premium configuration`() {
        val engine = FakeEngine(never())
        val m = manager(engine)
        assertEquals(Status.REQUIRED, m.state.value.status)
        premium.value = true
        assertEquals(true, engine.startedPremium)
        assertEquals(Status.DECIDED, m.state.value.status)
    }

    @Test fun `a decision 13 months old is asked again`() {
        val recent = manager(FakeEngine(EngineStatus(false, ConsentDecision(all, millis(now.minusMonths(12)), allAccepted = true))))
        assertEquals(Status.DECIDED, recent.state.value.status)
        val old = manager(FakeEngine(EngineStatus(false, ConsentDecision(all, millis(now.minusMonths(13)), allAccepted = true))))
        assertEquals(Status.REQUIRED, old.state.value.status)
    }

    @Test fun `declining in the privacy center leads back to the screen`() = kotlinx.coroutines.test.runTest {
        val engine = FakeEngine(never())
        val m = manager(engine)
        m.acceptAll()
        engine.settingsResult = ConsentDecision(emptySet(), 2L, allAccepted = false)
        m.openSettings(io.mockk.mockk())
        assertEquals(Status.REQUIRED, m.state.value.status)
    }

    @Test fun `offline on first start is unavailable until a retry works`() {
        val engine = FakeEngine(fail = true)
        val m = manager(engine)
        assertEquals(Status.UNAVAILABLE, m.state.value.status)
        engine.fail = false; engine.status = never()
        m.retry()
        assertEquals(Status.REQUIRED, m.state.value.status)
    }
}
