package com.wetter.ski.feature.list

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** Port of `components/Pagination/helpers.ts` (`getPagination`). */
object SkiPagination {
    sealed interface Item {
        data class Page(val number: Int) : Item
        data object Dots : Item
    }

    fun range(totalCount: Int, pageSize: Int, siblingCount: Int, currentPage: Int): List<Item> {
        val totalPageCount = ceil(totalCount / pageSize.toDouble()).toInt()
        val totalPageNumbers = siblingCount + 5
        if (totalPageNumbers >= totalPageCount) return pages(1, totalPageCount)

        val leftSiblingIndex = max(currentPage - siblingCount, 1)
        val rightSiblingIndex = min(currentPage + siblingCount - 1, totalPageCount)
        val shouldShowLeftDots = leftSiblingIndex > 2
        val shouldShowRightDots = rightSiblingIndex < totalPageCount - 2

        if (!shouldShowLeftDots && shouldShowRightDots) {
            val leftItemCount = 3 + 2 * siblingCount
            val leftRange = pages(1, leftItemCount - 1)
            val shouldAddDots = totalPageCount - leftRange.size - 1 > 1
            return leftRange + (if (shouldAddDots) Item.Dots else Item.Page(leftItemCount)) + Item.Page(totalPageCount)
        }
        if (shouldShowLeftDots && !shouldShowRightDots) {
            val rightItemCount = 3 + 2 * siblingCount
            val startIndex = totalPageCount - rightItemCount + 2
            val rightRange = pages(startIndex, totalPageCount)
            val shouldAddDots = startIndex - 1 - 1 > 1
            return listOf(Item.Page(1), if (shouldAddDots) Item.Dots else Item.Page(startIndex - 1)) + rightRange
        }
        return listOf(Item.Page(1), Item.Dots) + pages(leftSiblingIndex, rightSiblingIndex + 1) + listOf(Item.Dots, Item.Page(totalPageCount))
    }

    /** `range(start, end)` on the web is exclusive of `end`… except it is used inclusively for `range(1, totalPageCount)`. */
    private fun pages(start: Int, endInclusive: Int): List<Item> =
        if (endInclusive < start) emptyList() else (start..endInclusive).map { Item.Page(it) }
}
