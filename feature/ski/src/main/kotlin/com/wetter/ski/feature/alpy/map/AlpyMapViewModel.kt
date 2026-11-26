package com.wetter.ski.feature.alpy.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PlannerStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

enum class MapDay { TODAY, TOMORROW }

/** The score map: every area with its day for [day], the top pick and the area the user tapped. */
data class MapUiState(
    val day: MapDay = MapDay.TOMORROW,
    val loading: Boolean = true,
    val areas: List<AreaDay> = emptyList(),
    val favourites: Set<String> = emptySet(),
    val selectedId: String? = null,
    val coachSeen: Boolean = true,
    /** The day the scores are for: an area closed for the season on it shows when it opens instead. */
    val date: LocalDate = LocalDate.now().plusDays(1),
) {
    /** The best day score of the day, the dark marker. */
    val topPick: AreaDay? get() = areas.filter { it.score != null }.maxByOrNull { it.score!!.value }

    /** What the sheet shows: the tapped area, else the top pick. */
    val shown: AreaDay? get() = areas.firstOrNull { it.resort.id == selectedId } ?: topPick

    /** The time of the oldest forecast shown (the Freshness line). */
    val forecastAt: LocalTime? get() = areas.mapNotNull { it.fetchedAt }.minOrNull()
}

class AlpyMapViewModel(
    private val repository: AlpyAreaRepository,
    private val store: PlannerStore,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(
        MapUiState(
            favourites = store.settings.value.favourites,
            coachSeen = store.settings.value.alpyCoachSeen,
        ),
    )
    val ui: StateFlow<MapUiState> = state.asStateFlow()

    init {
        load(MapDay.TOMORROW)
        viewModelScope.launch {
            store.settings.collect { s ->
                state.update {
                    it.copy(
                        favourites = s.favourites,
                        coachSeen = s.alpyCoachSeen
                    )
                }
            }
        }
    }

    fun setDay(day: MapDay) {
        if (day == state.value.day) return
        analytics.trackEvent(PlannerEvents.mapDay(day.name.lowercase()))
        load(day)
    }

    fun select(areaId: String?) {
        if (areaId != null) {
            analytics.trackEvent(
                PlannerEvents.mapMarker(areaId, top = areaId == state.value.topPick?.resort?.id)
            )
        }
        state.update { it.copy(selectedId = areaId) }
    }

    fun dismissCoach() = store.update { it.copy(alpyCoachSeen = true) }

    /** The sheet's heart: adds or removes the area from the favourites. */
    fun toggleFavourite(areaId: String) {
        analytics.trackEvent(PlannerEvents.favouriteChanged(areaId, favourite = areaId !in state.value.favourites))
        store.toggleFavourite(areaId)
    }

    private fun load(day: MapDay) {
        state.update { it.copy(day = day, loading = true) }
        viewModelScope.launch {
            val date = LocalDate.now().plusDays(if (day == MapDay.TOMORROW) 1 else 0)
            val days = repository.days(repository.areas(), date)
            state.update { if (it.day == day) it.copy(areas = days, loading = false, date = date) else it }
        }
    }
}
