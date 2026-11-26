package com.wetter.ski.feature.alpy.areas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.StayPlace
import com.wetter.ski.feature.alpy.data.distanceKm
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PlannerStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** The two sorts of the Ski areas tab (single select, one always on): nearest to the stay, or most snow first. */
enum class AreaSort { NEAREST, SNOW }

/** The Ski areas tab: every area with tomorrow's day, the search term and the sort. */
data class SkiAreasUiState(
    val loading: Boolean = true,
    val areas: List<AreaDay> = emptyList(),
    val favourites: Set<String> = emptySet(),
    val stay: StayPlace? = null,
    val query: String = "",
    val sort: AreaSort = AreaSort.NEAREST,
    val tomorrow: LocalDate = LocalDate.now().plusDays(1),
) {
    /** Every area the search finds (name, region or country), in the page's sort. */
    val shown: List<AreaDay>
        get() = sorted(
            areas.filter { day ->
                val term = query.trim()
                term.isEmpty() || listOf(day.resort.name, day.resort.region, day.resort.countryName)
                    .any { it.contains(term, ignoreCase = true) }
            },
        )

    /** The user's favourites among them, in the same sort. */
    val yours: List<AreaDay> get() = shown.filter { it.resort.id in favourites }

    private fun sorted(days: List<AreaDay>): List<AreaDay> = when (sort) {
        AreaSort.SNOW -> days.sortedByDescending { it.resort.snowSummitCm }
        AreaSort.NEAREST -> days.sortedBy { day ->
            stay?.let { distanceKm(it.latitude, it.longitude, day.resort.latitude, day.resort.longitude) }
                ?: day.resort.distanceKm
        }
    }
}

class SkiAreasViewModel(
    private val repository: AlpyAreaRepository,
    private val store: PlannerStore,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(
        SkiAreasUiState(favourites = store.settings.value.favourites, stay = store.settings.value.alpyStay),
    )
    val ui: StateFlow<SkiAreasUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            store.settings.collect { s -> state.update { it.copy(favourites = s.favourites, stay = s.alpyStay) } }
        }
        load()
    }

    fun query(text: String) = state.update { it.copy(query = text) }

    fun sort(sort: AreaSort) = state.update { it.copy(sort = sort) }

    /** The heart on a card: adds the area to the favourites or removes it. */
    fun toggleFavourite(areaId: String) {
        analytics.trackEvent(PlannerEvents.favouriteChanged(areaId, favourite = areaId !in state.value.favourites))
        store.toggleFavourite(areaId)
    }

    private fun load() {
        viewModelScope.launch {
            val picked = store.settings.value.favourites.mapNotNull(repository::area)
            val resorts = (repository.areas() + picked).distinctBy { it.id }
            val days = repository.days(resorts, state.value.tomorrow)
            state.update { it.copy(areas = days, loading = false) }
        }
    }
}
