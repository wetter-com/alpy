package com.wetter.ski.feature.alpy.area

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MapLivecamItem
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.notify.BriefScheduler
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** A ski area for its page and tabs: tomorrow (the answer), today, live cams and the user's choices. */
data class AreaUiState(
    val resort: Resort? = null,
    val loading: Boolean = true,
    val tomorrow: AreaDay? = null,
    val today: AreaDay? = null,
    val livecams: List<MapLivecamItem> = emptyList(),
    val favourite: Boolean = false,
    val briefStay: String? = null,
    val briefAreaId: String? = null,
)

class AreaViewModel(
    private val areaId: String,
    private val repository: AlpyAreaRepository,
    private val livecams: LivecamRepository,
    private val store: PlannerStore,
    private val scheduler: BriefScheduler,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(AreaUiState(resort = repository.area(areaId)))
    val ui: StateFlow<AreaUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            store.settings.collect { s ->
                state.update {
                    it.copy(
                        favourite = areaId in s.favourites,
                        briefStay = s.alpyBriefStay,
                        briefAreaId = s.alpyBriefAreaId
                    )
                }
            }
        }
        load()
    }

    /** Loads the forecast days and live cams; again after "Try again" on the broken state. */
    fun load() {
        val resort = repository.area(areaId) ?: return
        state.update { it.copy(loading = true) }
        viewModelScope.launch {
            val cams = async { livecams.nearby(resort.latitude, resort.longitude, distanceKm = LIVECAM_KM) }
            val today = LocalDate.now()
            val tomorrow = repository.day(resort, today.plusDays(1))
            val now = repository.day(resort, today)
            state.update { it.copy(tomorrow = tomorrow, today = now, loading = false) }
            state.update { it.copy(livecams = cams.await().take(MAX_CAMS)) }
        }
    }

    fun toggleFavourite() {
        analytics.trackEvent(PlannerEvents.favouriteChanged(areaId, favourite = !state.value.favourite))
        store.toggleFavourite(areaId)
    }

    fun shared() = analytics.trackEvent(PlannerEvents.areaShared(areaId))

    /** The brief is on for [stay], started from this area (row 3). */
    fun turnOnBrief(stay: String) {
        store.update {
            it.copy(alpyBriefStay = stay, alpyBriefAreaId = areaId, eveningBrief = true, morningUpdate = true)
        }
        // until the new brief exists, the planner's 19:00 brief and 06:30 update carry it
        scheduler.apply(evening = true, morning = true)
        analytics.trackEvent(PlannerEvents.briefActivated(areaId))
    }

    private companion object {
        const val LIVECAM_KM = 15
        const val MAX_CAMS = 6
    }
}
