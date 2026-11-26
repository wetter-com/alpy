package com.wetter.ski.feature.alpy.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.game.GameRun
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PickedSkiArea
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.SkiAreaHit
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One row of "What's your favourite ski area?": an area of the app or a wetter.com search hit. */
data class AreaChoice(val id: String, val name: String, val meta: String, val hit: SkiAreaHit? = null)

data class AreasUiState(
    val popular: List<Resort> = emptyList(),
    val query: String = "",
    val results: List<AreaChoice>? = null,
    val picked: Set<String> = emptySet(),
)

/** The Alpy onboarding: the privacy choice and the favourite ski areas; finishing stores both. */
class AlpyOnboardingViewModel(
    private val planner: PlannerRepository,
    private val store: PlannerStore,
    private val search: SkiAreaSearchRepository,
    private val consent: ConsentProvider,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(
        AreasUiState(
            // popular in the region first: the areas the app knows with live data
            popular = planner.resorts().sortedByDescending { it.isLive }.take(POPULAR),
            picked = store.settings.value.favourites,
        ),
    )
    val areas: StateFlow<AreasUiState> = state.asStateFlow()
    private var searching: Job? = null
    private val hits = mutableMapOf<String, SkiAreaHit>()

    fun accept() {
        analytics.trackEvent(PlannerEvents.privacyChoice(accepted = true))
        consent.acceptAll()
    }

    fun deny() {
        analytics.trackEvent(PlannerEvents.privacyChoice(accepted = false))
        consent.denyAll()
    }

    fun screen(name: String) = analytics.trackScreen(name)

    fun gameOpened() = analytics.trackEvent(PlannerEvents.gameOpened("onboarding"))

    fun gameRunEnded(run: GameRun) {
        store.gamePlayed(run.score, run.flakes)
        analytics.trackEvent(PlannerEvents.gameRunEnded(run.score, run.distance, run.animal))
    }

    fun query(text: String) {
        state.update { it.copy(query = text, results = if (text.isBlank()) null else it.results) }
        searching?.cancel()
        if (text.length < MIN_QUERY) return
        searching = viewModelScope.launch {
            delay(TYPING_MILLIS)
            val local = planner.resorts().filter { it.name.contains(text, ignoreCase = true) }
                .map { AreaChoice(it.id, it.name, "") }
            val remote = search.search(text)
                .filter { hit -> local.none { it.name.equals(hit.name, ignoreCase = true) } }
                .onEach { hits[it.id] = it }
                .map { AreaChoice(it.id, it.name, it.country, it) }
            state.update { it.copy(results = local + remote) }
        }
    }

    fun toggle(id: String) = state.update { s ->
        s.copy(picked = if (id in s.picked) s.picked - id else s.picked + id)
    }

    /** Stores the favourites (search hits with their details) and ends the onboarding. */
    fun finish(onDone: () -> Unit) = viewModelScope.launch {
        val picked = state.value.picked
        analytics.trackEvent(PlannerEvents.alpyOnboardingCompleted(picked.size, skipped = picked.isEmpty()))
        val details: List<PickedSkiArea> = picked.mapNotNull { id -> hits[id]?.let { search.details(it, null, null) } }
        store.update { s ->
            s.copy(
                favourites = picked,
                pickedSkiAreas = s.pickedSkiAreas + details.associateBy { it.id },
                alpyOnboardingDone = true,
            )
        }
        onDone()
    }

    private companion object {
        const val POPULAR = 4
        const val MIN_QUERY = 2
        const val TYPING_MILLIS = 300L
    }
}
