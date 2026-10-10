package com.wetter.ski.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.common.SkiResult
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.LocateResult
import com.wetter.ski.core.host.LocationProvider
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiHostConfigProvider
import com.wetter.ski.core.host.SkiOverlayType
import com.wetter.ski.core.host.SkiPageTrack
import com.wetter.ski.core.network.model.SkiAreaReviewType
import com.wetter.ski.feature.data.SkiAreaListParams
import com.wetter.ski.feature.data.SkiAreaListParams.SortDirection
import com.wetter.ski.feature.data.SkiAreaListParams.SortType
import com.wetter.ski.feature.data.SkiAreaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

@Suppress("TooManyFunctions")
class SkiAreaListViewModel(
    private val repository: SkiAreaRepository,
    private val mapper: SkiAreaCardMapper,
    private val hostConfig: SkiHostConfigProvider,
    private val analytics: SkiAnalytics,
    private val consent: ConsentProvider,
    private val locationProvider: LocationProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SkiAreaListUiState>(SkiAreaListUiState.Loading)
    val uiState: StateFlow<SkiAreaListUiState> = _uiState.asStateFlow()

    private val _params = MutableStateFlow(SkiAreaListParams())
    val params: StateFlow<SkiAreaListParams> = _params.asStateFlow()

    private val _location = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val location: StateFlow<LocationUiState> = _location.asStateFlow()

    private val _filterOptions = MutableStateFlow(FilterOptions())
    val filterOptions: StateFlow<FilterOptions> = _filterOptions.asStateFlow()

    private var loadJob: Job? = null
    private var tracked = false

    init {
        load()
    }

    fun retry() = load()

    fun goToPage(page: Int) {
        val content = _uiState.value as? SkiAreaListUiState.Content
        val clamped = page.coerceIn(1, maxOf(1, content?.totalPages ?: page))
        if (clamped == _params.value.page) return
        update { it.copy(page = clamped) }
    }

    /** "Jetzt geöffnet" toggle (`filterAndSortBar.tsx` `onFilter`). */
    fun toggleOnlyOpen() = update { it.copy(onlyOpen = !it.onlyOpen) }

    /** `sort.tsx` `selectSorting("slopes", …)`: drops any coordinates. */
    fun sortBySlopes(direction: SortDirection) {
        _location.value = LocationUiState.Idle
        update {
            it.copy(
                sortType = SortType.SLOPES,
                sortDirection = direction,
                latitude = null,
                longitude = null,
                page = 1
            )
        }
    }

    /** `sort.tsx` `selectSorting("distance", …)`: needs the user's position first. */
    fun sortByDistance(direction: SortDirection) {
        if (_location.value is LocationUiState.Loading) return
        _location.value = LocationUiState.Loading(direction)
        viewModelScope.launch {
            when (val result = locationProvider.locate()) {
                is LocateResult.Success -> {
                    _location.value = LocationUiState.Idle
                    update {
                        it.copy(
                            sortType = SortType.DISTANCE,
                            sortDirection = direction,
                            latitude = result.lat,
                            longitude = result.lng,
                            page = 1
                        )
                    }
                }
                LocateResult.PermissionDenied -> _location.value = LocationUiState.PermissionDenied
                is LocateResult.Error -> _location.value = LocationUiState.Error
            }
        }
    }

    fun applyFilters(reviews: List<SkiAreaReviewType>, seasonMonths: List<Int>, country: String?) =
        update { it.copy(reviews = reviews, seasonMonths = seasonMonths, country = country, page = 1) }

    /** `clearFilters` link: back to the default list. */
    fun clearFilters() {
        _location.value = LocationUiState.Idle
        _params.value = SkiAreaListParams()
        load()
    }

    fun onFilterOverlay(open: Boolean) {
        analytics.trackOverlay(SkiOverlayType.FILTER, open)
        if (open && _filterOptions.value.countries.isEmpty()) loadCountries()
    }

    /** Replaces the web's IntersectionObserver: weather is fetched once a card scrolls into view. */
    fun onCardVisible(card: SkiAreaCardUi) {
        val content = _uiState.value as? SkiAreaListUiState.Content ?: return
        val lat = card.latitude
        val lng = card.longitude
        when {
            content.weather.containsKey(card.id) -> Unit
            lat == null || lng == null -> setWeather(card.id, CardWeatherState.Unavailable)
            else -> {
                setWeather(card.id, CardWeatherState.Loading)
                viewModelScope.launch {
                    val weather = repository.getCombinedWeather(lat, lng, hostConfig.config.value.country)
                    setWeather(card.id, mapper.mapWeather(weather))
                }
            }
        }
    }

    private fun update(transform: (SkiAreaListParams) -> SkiAreaListParams) {
        val next = transform(_params.value)
        // any filter/sort change starts on page 1, like the web resets `page`
        _params.value = if (next.copy(page = _params.value.page) != _params.value) next.copy(page = 1) else next
        load()
    }

    private fun setWeather(id: String, state: CardWeatherState) {
        _uiState.update { current ->
            if (current is SkiAreaListUiState.Content) {
                current.copy(weather = current.weather + (id to state))
            } else {
                current
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        _uiState.value = SkiAreaListUiState.Loading
        loadJob = viewModelScope.launch {
            val country = hostConfig.config.value.country
            val params = _params.value
            _uiState.value = when (val result = repository.getSkiAreas(params)) {
                is SkiResult.Success -> SkiAreaListUiState.Content(
                    items = result.value.items.map { mapper.map(it, country) },
                    page = params.page,
                    totalPages = ceil(result.value.meta.total / SkiAreaListParams.ITEMS_PER_PAGE.toDouble())
                        .toInt()
                        .coerceAtLeast(1),
                    totalResults = result.value.meta.total,
                    weather = emptyMap(),
                )
                is SkiResult.Empty -> SkiAreaListUiState.Content(emptyList(), params.page, 1, 0, emptyMap())
                is SkiResult.Error -> SkiAreaListUiState.Error(result.cause)
            }
            trackPageOnce()
        }
    }

    private fun loadCountries() {
        viewModelScope.launch {
            repository.getSkiAreaCountries().let { result ->
                if (result is SkiResult.Success) _filterOptions.update { it.copy(countries = result.value.items) }
            }
        }
    }

    private fun trackPageOnce() {
        if (tracked || !consent.state.value.allows(ConsentPurpose.ANALYTICS)) return
        tracked = true
        analytics.trackPage(SkiPageTrack(pageTypeDetail = SkiPageTrack.PageTypeDetail.LIST, pageName = "skiAreas"))
    }
}
