package com.wetter.ski.feature.planner.conditions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MapLivecamItem
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface ConditionsUiState {
    data object Loading : ConditionsUiState

    data class Ready(val resort: Resort, val conditions: ResortConditions, val today: LocalDate) : ConditionsUiState
}

/** The best ski day among the favourites and the resort it is at. */
data class BestDayUiState(val resort: Resort, val day: BestDay)

/**
 * Mountain conditions for the screens: a resort's conditions, the best ski day among the favourites and the nearest
 * livecam of a resort. Each is loaded once per screen.
 */
class ConditionsViewModel(
    private val planner: PlannerRepository,
    private val store: PlannerStore,
    private val repository: ConditionsRepository,
    private val livecams: LivecamRepository,
) : ViewModel() {
    private val conditions = mutableMapOf<String, StateFlow<ConditionsUiState>>()
    private val cams = mutableMapOf<String, StateFlow<MapLivecamItem?>>()
    private var best: StateFlow<BestDayUiState?>? = null

    fun conditions(resortId: String): StateFlow<ConditionsUiState> = conditions.getOrPut(resortId) {
        val state = MutableStateFlow<ConditionsUiState>(ConditionsUiState.Loading)
        planner.resort(resortId)?.let { resort ->
            viewModelScope.launch {
                val today = LocalDate.now()
                state.value = ConditionsUiState.Ready(resort, repository.conditions(resort, today), today)
            }
        }
        state.asStateFlow()
    }

    /** The livecam closest to the resort, for a look before leaving. */
    fun livecam(resortId: String): StateFlow<MapLivecamItem?> = cams.getOrPut(resortId) {
        val state = MutableStateFlow<MapLivecamItem?>(null)
        planner.resort(resortId)?.let { resort ->
            viewModelScope.launch {
                state.value = livecams.nearby(resort.latitude, resort.longitude, distanceKm = LIVECAM_KM).firstOrNull()
            }
        }
        state.asStateFlow()
    }

    fun bestDay(): StateFlow<BestDayUiState?> = best ?: MutableStateFlow<BestDayUiState?>(null).also { state ->
        best = state
        viewModelScope.launch {
            val settings = store.settings.value
            val resorts = (settings.favourites + listOfNotNull(settings.trip?.resortId))
                .mapNotNull(planner::resort)
                .take(MAX_BEST_DAY_RESORTS)
            val forecasts = resorts.map { resort -> async { resort to repository.forecast(resort) } }.awaitAll()
                .mapNotNull { (resort, forecast) -> forecast?.let { resort.id to it } }
                .toMap()
            state.value = bestDay(forecasts, LocalDate.now())?.let { day ->
                resorts.firstOrNull { it.id == day.resortId }?.let { BestDayUiState(it, day) }
            }
        }
    }

    private companion object {
        /** The forecasts of a handful of resorts are enough to compare and keep the start light. */
        const val MAX_BEST_DAY_RESORTS = 6
        const val LIVECAM_KM = 15
    }
}
