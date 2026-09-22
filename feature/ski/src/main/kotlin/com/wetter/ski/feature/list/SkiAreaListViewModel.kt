package com.wetter.ski.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.common.SkiResult
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiHostConfigProvider
import com.wetter.ski.core.host.SkiPageTrack
import com.wetter.ski.feature.data.SkiAreaListParams
import com.wetter.ski.feature.data.SkiAreaRepository
import kotlin.math.ceil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SkiAreaListViewModel(
    private val repository: SkiAreaRepository,
    private val mapper: SkiAreaCardMapper,
    private val hostConfig: SkiHostConfigProvider,
    private val analytics: SkiAnalytics,
    private val consent: ConsentProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SkiAreaListUiState>(SkiAreaListUiState.Loading)
    val uiState: StateFlow<SkiAreaListUiState> = _uiState.asStateFlow()

    private val _params = MutableStateFlow(SkiAreaListParams())
    val params: StateFlow<SkiAreaListParams> = _params.asStateFlow()

    private var tracked = false

    init {
        load()
    }

    fun retry() = load()

    fun nextPage() = goToPage(_params.value.page + 1)

    fun previousPage() = goToPage(_params.value.page - 1)

    fun goToPage(page: Int) {
        val content = _uiState.value as? SkiAreaListUiState.Content
        val clamped = page.coerceIn(1, maxOf(1, content?.totalPages ?: page))
        if (clamped == _params.value.page) return
        _params.update { it.copy(page = clamped) }
        load()
    }

    /** Replaces the web's IntersectionObserver: weather is fetched once a card scrolls into view. */
    fun onCardVisible(card: SkiAreaCardUi) {
        val content = _uiState.value as? SkiAreaListUiState.Content ?: return
        if (content.weather.containsKey(card.id)) return
        val lat = card.latitude
        val lng = card.longitude
        if (lat == null || lng == null) {
            setWeather(card.id, CardWeatherState.Unavailable)
            return
        }
        setWeather(card.id, CardWeatherState.Loading)
        viewModelScope.launch {
            val weather = repository.getCombinedWeather(lat, lng, hostConfig.config.value.country)
            setWeather(card.id, mapper.mapWeather(weather))
        }
    }

    private fun setWeather(id: String, state: CardWeatherState) {
        _uiState.update { current ->
            if (current is SkiAreaListUiState.Content) current.copy(weather = current.weather + (id to state)) else current
        }
    }

    private fun load() {
        _uiState.value = SkiAreaListUiState.Loading
        viewModelScope.launch {
            val country = hostConfig.config.value.country
            val params = _params.value
            _uiState.value = when (val result = repository.getSkiAreas(params)) {
                is SkiResult.Success -> SkiAreaListUiState.Content(
                    items = result.value.items.map { mapper.map(it, country) },
                    page = params.page,
                    totalPages = ceil(result.value.meta.total / SkiAreaListParams.ITEMS_PER_PAGE.toDouble()).toInt().coerceAtLeast(1),
                    totalResults = result.value.meta.total,
                    weather = emptyMap(),
                )
                is SkiResult.Empty -> SkiAreaListUiState.Content(emptyList(), params.page, 1, 0, emptyMap())
                is SkiResult.Error -> SkiAreaListUiState.Error(result.cause)
            }
            trackPageOnce()
        }
    }

    private fun trackPageOnce() {
        if (tracked || !consent.hasFullConsent.value) return
        tracked = true
        analytics.trackPage(SkiPageTrack(pageTypeDetail = SkiPageTrack.PageTypeDetail.LIST, pageName = "skiAreas"))
    }
}
