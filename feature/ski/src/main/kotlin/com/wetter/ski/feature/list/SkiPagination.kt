package com.wetter.ski.feature.list

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Port of `components/Pagination/helpers.ts` (`getPagination`). */
object SkiPagination {
    /** First page, last page, current page and the two dots are always shown. */
    private const val FIXED_ITEMS = 5

    /** Pages at the edge without dots: first, current and one more, plus the siblings on both sides. */
    private const val EDGE_PAGES = 3

    sealed interface Item {
        data class Page(val number: Int) : Item
        data object Dots : Item
    }

    fun range(totalCount: Int, pageSize: Int, siblingCount: Int, currentPage: Int): List<Item> {
        val totalPageCount = ceil(totalCount / pageSize.toDouble()).toInt()
        val leftSiblingIndex = max(currentPage - siblingCount, 1)
        val rightSiblingIndex = min(currentPage + siblingCount - 1, totalPageCount)
        val shouldShowLeftDots = leftSiblingIndex > 2
        val shouldShowRightDots = rightSiblingIndex < totalPageCount - 2
        return when {
            siblingCount + FIXED_ITEMS >= totalPageCount -> pages(1, totalPageCount)
            !shouldShowLeftDots && shouldShowRightDots -> leftEdge(totalPageCount, siblingCount)
            shouldShowLeftDots && !shouldShowRightDots -> rightEdge(totalPageCount, siblingCount)
            else -> listOf(Item.Page(1), Item.Dots) +
                pages(leftSiblingIndex, rightSiblingIndex + 1) +
                listOf(Item.Dots, Item.Page(totalPageCount))
        }
    }

    private fun leftEdge(totalPageCount: Int, siblingCount: Int): List<Item> {
        val leftItemCount = EDGE_PAGES + 2 * siblingCount
        val leftRange = pages(1, leftItemCount - 1)
        val shouldAddDots = totalPageCount - leftRange.size - 1 > 1
        return leftRange + (if (shouldAddDots) Item.Dots else Item.Page(leftItemCount)) + Item.Page(totalPageCount)
    }

    private fun rightEdge(totalPageCount: Int, siblingCount: Int): List<Item> {
        val rightItemCount = EDGE_PAGES + 2 * siblingCount
        val startIndex = totalPageCount - rightItemCount + 2
        val shouldAddDots = startIndex - 1 - 1 > 1
        return listOf(Item.Page(1), if (shouldAddDots) Item.Dots else Item.Page(startIndex - 1)) +
            pages(startIndex, totalPageCount)
    }

    /** Inclusive page range, as the web's `range(1, totalPageCount)` is used. */
    private fun pages(start: Int, endInclusive: Int): List<Item> =
        if (endInclusive < start) emptyList() else (start..endInclusive).map { Item.Page(it) }
}
