package com.wetter.ski.core.network.model

import kotlinx.serialization.Serializable

/** `GET /playlists/{id}/?country=` (`types/playlists.ts`). Sponsor / Austrian video teasers (deferred feature). */
@Serializable
data class PlaylistDto(
    val id: String,
    val name: String? = null,
    val isAdvert: Boolean = false,
    val items: List<PlaylistItemDto> = emptyList(),
)

@Serializable
data class PlaylistItemDto(
    val type: String,
    val id: String,
    val content: ContentDto? = null,
) {
    @Serializable
    data class ContentDto(
        val id: String? = null,
        val title: String? = null,
        val isAdvert: Boolean = false,
        val description: DescriptionDto = DescriptionDto(),
        val thumbnails: LivecamDto.ThumbnailsDto? = null,
        val duration: Double? = null,
        val seo: LivecamDto.SeoDto = LivecamDto.SeoDto(),
    )

    @Serializable
    data class DescriptionDto(val short: String? = null)
}
