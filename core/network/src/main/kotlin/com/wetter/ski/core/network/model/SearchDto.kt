package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET search/autosuggest/{term}/` (web app: `network/matlocq/types/search.ts`); only the ski areas are used. */
@Serializable
data class SearchResultDto(
    val skiAreas: List<SearchSkiAreaDto> = emptyList(),
    val locations: List<SearchLocationDto> = emptyList(),
)

/** A place in the search (village, town). */
@Serializable
data class SearchLocationDto(
    val title: String,
    val code: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class SearchSkiAreaDto(
    val id: String,
    val title: String,
    val normalized: SearchNormalizedDto? = null,
)

/** Slugs, e.g. name `saas-fee`, country `schweiz`. */
@Serializable
data class SearchNormalizedDto(val name: String? = null, val country: String? = null)
