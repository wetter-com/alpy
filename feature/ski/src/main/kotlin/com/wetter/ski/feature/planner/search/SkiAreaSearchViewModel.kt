package com.wetter.ski.feature.planner.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.LocateResult
import com.wetter.ski.core.host.LocationProvider
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PickedSkiArea
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.SkiAreaHit
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NearbyState { WAITING_FOR_PERMISSION, LOCATING, FOUND, DENIED, UNAVAILABLE }

data class SkiAreaSearchUiState(
    val query: String = "",
    val results: List<SkiAreaHit> = emptyList(),
    val searching: Boolean = false,
    val nearby: List<SkiAreaHit> = emptyList(),
    val nearbyState: NearbyState = NearbyState.WAITING_FOR_PERMISSION,
    val pickingId: String? = null,
)

/**
 * Ski-area search with the wetter.com API (`search/autosuggest`, `ski-areas/nearby`): the planner's own resorts that
 * match come first, then the wetter.com results; with the location permission, ski areas near the user.
 */
@OptIn(FlowPreview::class)
class SkiAreaSearchViewModel(
    private val search: SkiAreaSearchRepository,
    private val planner: PlannerRepository,
    private val location: LocationProvider,
    private val analytics: SkiAnalytics,
) : ViewModel() {

    private val _state = MutableStateFlow(SkiAreaSearchUiState())
    val state: StateFlow<SkiAreaSearchUiState> = _state.asStateFlow()

    private var userLatitude: Double? = null
    private var userLongitude: Double? = null

    init {
        viewModelScope.launch {
            _state.map { it.query.trim() }.distinctUntilChanged().debounce(TYPING_PAUSE_MILLIS).collect { term ->
                if (term.length < MIN_QUERY) {
                    _state.update { it.copy(results = emptyList(), searching = false) }
                } else {
                    _state.update { it.copy(searching = true) }
                    val own = planner.resorts().filter { it.name.contains(term, ignoreCase = true) }
                        .map { SkiAreaHit(it.id, it.name, it.countryName, it.distanceKm, live = true) }
                    val remote = search.search(
                        term
                    ).filter { hit -> own.none { it.name.equals(hit.name, ignoreCase = true) } }
                    _state.update { it.copy(results = own + remote, searching = false) }
                }
            }
        }
    }

    fun onQueryChange(query: String) = _state.update { it.copy(query = query) }

    /** Result of the location permission request made by the screen when the search opens. */
    fun onLocationPermission(granted: Boolean) {
        analytics.trackEvent(PlannerEvents.locationPermission(granted))
        if (!granted) {
            _state.update { it.copy(nearbyState = NearbyState.DENIED) }
            return
        }
        _state.update { it.copy(nearbyState = NearbyState.LOCATING) }
        viewModelScope.launch {
            when (val result = location.locate()) {
                is LocateResult.Success -> {
                    userLatitude = result.lat
                    userLongitude = result.lng
                    val nearby = search.nearby(result.lat, result.lng)
                    _state.update {
                        it.copy(
                            nearby = nearby,
                            nearbyState = if (nearby.isEmpty()) NearbyState.UNAVAILABLE else NearbyState.FOUND
                        )
                    }
                }
                LocateResult.PermissionDenied -> _state.update { it.copy(nearbyState = NearbyState.DENIED) }
                is LocateResult.Error -> _state.update { it.copy(nearbyState = NearbyState.UNAVAILABLE) }
            }
        }
    }

    /** The planner's own resorts are used as they are; wetter.com ski areas are loaded first ([onPicked] gets them). */
    fun pick(hit: SkiAreaHit, onPicked: (resortId: String, area: PickedSkiArea?) -> Unit) {
        val fromNearby = _state.value.query.trim().length < MIN_QUERY
        analytics.trackEvent(PlannerEvents.skiAreaPicked(hit.id, hit.live, fromNearby))
        if (hit.live) {
            onPicked(hit.id, null)
            return
        }
        _state.update { it.copy(pickingId = hit.id) }
        viewModelScope.launch {
            val area = search.details(hit, userLatitude, userLongitude)
                ?: PickedSkiArea(id = hit.id, name = hit.name, countryName = hit.country, distanceKm = hit.distanceKm)
            _state.update { it.copy(pickingId = null) }
            onPicked(area.id, area)
        }
    }

    private companion object {
        const val TYPING_PAUSE_MILLIS = 300L
        const val MIN_QUERY = 2
    }
}
