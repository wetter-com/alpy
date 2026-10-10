package com.wetter.ski.feature.list

import com.wetter.ski.feature.list.SkiPagination.Item.Dots
import com.wetter.ski.feature.list.SkiPagination.Item.Page
import org.junit.Assert.assertEquals
import org.junit.Test

/** Port of `components/Pagination/helpers.test.ts`; the web `range()` is inclusive of `end`. */
class SkiPaginationTest {
    private fun p(vararg n: Int) = n.map { Page(it) }

    private fun range(current: Int, total: Int, siblings: Int) =
        SkiPagination.range(totalCount = total, pageSize = 1, siblingCount = siblings, currentPage = current)

    @Test fun `only 1 page`() = assertEquals(p(1), range(1, 1, 2))

    @Test fun `3 pages`() = assertEquals(p(1, 2, 3), range(1, 3, 2))

    @Test fun `10 pages current 5`() = assertEquals(
        listOf(Page(1), Dots) + p(4, 5, 6) + listOf(Dots, Page(10)),
        range(5, 10, 1)
    )

    @Test fun `10 pages current 1`() = assertEquals(p(1, 2, 3, 4) + Dots + Page(10), range(1, 10, 1))

    @Test fun `10 pages current 10`() = assertEquals(listOf(Page(1), Dots) + p(7, 8, 9, 10), range(10, 10, 1))

    @Test fun `8 pages current 1`() = assertEquals(p(1, 2, 3, 4) + Dots + Page(8), range(1, 8, 1))

    @Test fun `8 pages current 8`() = assertEquals(listOf(Page(1), Dots) + p(5, 6, 7, 8), range(8, 8, 1))

    @Test fun `6 pages current 1`() = assertEquals(p(1, 2, 3, 4, 5, 6), range(1, 6, 1))

    @Test fun `6 pages current 4`() = assertEquals(p(1, 2, 3, 4, 5, 6), range(4, 6, 1))
}
