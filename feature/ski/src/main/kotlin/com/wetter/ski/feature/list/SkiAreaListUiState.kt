package com.wetter.ski.feature.list

import com.wetter.ski.core.network.model.SkiAreaReviewType

sealed interface SkiAreaListUiState {
    data object Loading : SkiAreaListUiState
    data class Error(val cause: Throwable) : SkiAreaListUiState
    data class Content(
        val items: List<SkiAreaCardUi>,
        val page: Int,
        val totalPages: Int,
        val totalResults: Int,
        val weather: Map<String, CardWeatherState>,
    ) : SkiAreaListUiState
}

/** One list card, pre-formatted (`components/SkiAreaList/item.tsx`). */
data class SkiAreaCardUi(
    val id: String,
    val name: String,
    val region: String?,
    val imageUrl: String,
    val isSponsored: Boolean,
    val isOpen: Boolean?,
    /** Only set when >= 2, the web's `minimumShowLevel`. */
    val avalancheLevel: Int?,
    val distanceLabel: String?,
    val seasonStart: String?,
    val seasonEnd: String?,
    val elevationLabel: String,
    val slopes: SlopeShareUi?,
    val reviews: List<SkiAreaReviewType>,
    val latitude: Double?,
    val longitude: Double?,
)

/** Proportional slope bar; fractions of the overall slope length. */
data class SlopeShareUi(
    val blue: Float,
    val red: Float,
    val black: Float,
    val totalLabel: String,
    val showBar: Boolean,
)

sealed interface CardWeatherState {
    data object Loading : CardWeatherState
    data object Unavailable : CardWeatherState
    data class Loaded(val iconUrl: String?, val description: String?, val max: String, val min: String) : CardWeatherState
}
