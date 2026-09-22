package com.wetter.ski.feature.data

import com.wetter.ski.core.network.model.SkiAreaReviewType

/** Port of `components/SkiAreaList/{config,types,helpers}.ts`. */
data class SkiAreaListParams(
    val page: Int = 1,
    val sortType: SortType = SortType.SLOPES,
    val sortDirection: SortDirection = SortDirection.DESCENDING,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val reviews: List<SkiAreaReviewType> = emptyList(),
    val onlyOpen: Boolean = false,
    val seasonMonths: List<Int> = emptyList(),
    /** ISO country code from `/ski-areas/countries`, e.g. `AT` */
    val country: String? = null,
) {
    enum class SortType(val apiValue: String) { SLOPES("slopes"), DISTANCE("distance") }
    enum class SortDirection(val apiValue: String) { ASCENDING("ascending"), DESCENDING("descending") }

    val offset: Int get() = ITEMS_PER_PAGE * page - ITEMS_PER_PAGE

    companion object {
        const val ITEMS_PER_PAGE = 14
    }
}
