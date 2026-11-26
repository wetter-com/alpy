package com.wetter.ski.feature.alpy.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.alpy.area.Avalanche
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.BriefSnapshot
import com.wetter.ski.feature.alpy.data.Place
import com.wetter.ski.feature.alpy.data.briefChange
import com.wetter.ski.feature.alpy.data.toStay
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.conditions.ConditionsRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Home and the brief (parts 4 to 6, part-8 `offseason-home`): the day scores of every area for the chosen day, the
 * official warnings of the area that leads the page, and last evening's brief to compare the morning with.
 */
class HomeViewModel(
    private val repository: AlpyAreaRepository,
    private val conditions: ConditionsRepository,
    private val store: PlannerStore,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(HomeUiState(day = startDay(LocalTime.now())).with(store.settings.value))
    val ui: StateFlow<HomeUiState> = state.asStateFlow()
    private var loading: Job? = null

    init {
        viewModelScope.launch {
            store.settings.collect { s ->
                val known = state.value.favourites
                state.update { it.with(s) }
                // a new favourite (a heart on the map or the Ski areas tab) needs its day
                if (s.favourites != known) load(state.value.day)
            }
        }
        load(state.value.day)
    }

    fun setDay(day: MapDay) {
        if (day == state.value.day) return
        analytics.trackEvent(PlannerEvents.homeDay(day.name.lowercase()))
        load(day)
    }

    /** The screen came back after a while: the modules by time of day follow the clock, the data loads again. */
    fun refreshIfStale() {
        if (Duration.between(state.value.now, LocalDateTime.now()) >= STALE) load(state.value.day)
    }

    /** The place picked in the place switcher (part-4 `place`); the brief, when on, follows the new stay. */
    fun setStay(place: Place) {
        analytics.trackEvent(PlannerEvents.stayChanged())
        store.update { s ->
            s.copy(alpyStay = place.toStay(), alpyBriefStay = s.alpyBriefStay?.let { place.name })
        }
    }

    /** The areas the place switcher looks around: where the brief was started, else the top pick. */
    fun stayArea(): Resort? = state.value.let { s ->
        s.areas.firstOrNull { it.resort.id == s.briefAreaId }?.resort
            ?: s.topPick?.resort
            ?: s.areas.firstOrNull()?.resort
    }

    fun briefShared() = analytics.trackEvent(PlannerEvents.briefShared())

    private fun load(day: MapDay) {
        loading?.cancel()
        state.update { it.copy(day = day, loading = true, now = LocalDateTime.now(), avalanche = null) }
        loading = viewModelScope.launch {
            val favourites = store.settings.value.favourites
            val resorts = (repository.areas() + favourites.mapNotNull(repository::area)).distinctBy { it.id }
            val days = repository.days(resorts, state.value.date)
            state.update { it.copy(areas = days, loading = false, now = LocalDateTime.now()) }
            compareWithBrief()
            loadWarnings()
        }
    }

    /** Evening: keeps tomorrow's brief; morning: what changed since ("Changed since last night's brief"). */
    private fun compareWithBrief() {
        val s = state.value
        val scores = s.areas.filter { it.resort.id in s.favourites }
            .mapNotNull { day -> day.score?.let { day.resort.id to it.value } }.toMap()
        if (s.day == MapDay.TOMORROW && s.briefReady && scores.isNotEmpty()) {
            val day = s.date.toEpochDay()
            if (store.settings.value.briefSnapshot?.day != day) {
                store.update { it.copy(briefSnapshot = BriefSnapshot(day, scores, s.topPick?.resort?.id)) }
            }
        }
        val snapshot = store.settings.value.briefSnapshot
        state.update { it.copy(change = if (s.day == MapDay.TODAY) briefChange(snapshot, s.date, scores) else null) }
    }

    private suspend fun loadWarnings() {
        val resort = state.value.warningArea
        if (resort == null) {
            state.update { it.copy(avalanche = Avalanche.None, warnings = emptyList()) }
            return
        }
        val warnings = viewModelScope.async { conditions.warnings(resort) }
        val avalanche = conditions.avalanche(resort).fold(
            onSuccess = { level -> level?.let(Avalanche::Level) ?: Avalanche.None },
            onFailure = { Avalanche.Broken },
        )
        // only what holds on the shown day
        val date = state.value.date
        val onDay = warnings.await().filter { w ->
            val from = w.from?.toLocalDate()
            val until = w.until?.toLocalDate()
            (from == null || !from.isAfter(date)) && (until == null || !until.isBefore(date))
        }
        state.update { it.copy(avalanche = avalanche, warnings = onDay) }
    }

    private fun HomeUiState.with(s: PlannerSettings) = copy(
        favourites = s.favourites,
        stay = s.alpyStay?.name ?: s.alpyBriefStay,
        briefOn = s.alpyBriefStay != null,
        briefAreaId = s.alpyBriefAreaId,
    )

    private companion object {
        val MORNING: LocalTime = LocalTime.parse("05:00")
        val AFTERNOON: LocalTime = LocalTime.parse("16:00")
        val STALE: Duration = Duration.ofMinutes(10)

        /** Today while the ski day runs (from the 06:30 note), tomorrow from the afternoon on (the brief). */
        fun startDay(time: LocalTime): MapDay =
            if (!time.isBefore(MORNING) && time.isBefore(AFTERNOON)) MapDay.TODAY else MapDay.TOMORROW
    }
}
