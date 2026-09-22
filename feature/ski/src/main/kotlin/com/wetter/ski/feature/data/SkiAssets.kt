package com.wetter.ski.feature.data

/** Asset URLs from `helpers/urls/url.ts` and `getUrl.ts`. */
object SkiAssets {
    private const val THUMBNAILS = "https://cs3.wettercomassets.com/thumbnails/variants/"

    /** List card image, 400x100. Sponsored areas use `sponsoring.headerImageUrl` instead. */
    fun listThumbnail(skiAreaId: String) = "${THUMBNAILS}skiarea_$skiAreaId/400_100.webp"

    /** Detail header image, 400x240. */
    fun detailThumbnail(skiAreaId: String) = "${THUMBNAILS}skiarea_$skiAreaId/400_240.webp"
}
