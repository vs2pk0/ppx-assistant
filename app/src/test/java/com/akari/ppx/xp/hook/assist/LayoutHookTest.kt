package com.akari.ppx.xp.hook.assist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutHookTest {
    @Test fun openingVideoDoesNotCarryTheGridIntoThePlayer() {
        assertEquals(2, feedLayoutStyle(2, immersive = false))
        assertEquals(1, feedLayoutStyle(2, immersive = true))
        assertEquals(1, feedLayoutStyle(1, immersive = false))
        assertEquals(1, feedLayoutStyle(1, immersive = true))
        assertEquals(3, feedLayoutStyle(3, immersive = true))
    }

    @Test fun unevenColumnsCoverBothVisibleEdgesInAdapterOrder() {
        assertEquals(4..11, visibleFeedRange(intArrayOf(6, 4), intArrayOf(11, 10), 24))
        assertEquals(4..11, visibleFeedRange(intArrayOf(4, 6), intArrayOf(10, 11), 24))
    }

    @Test fun emptyColumnDoesNotHideTheOtherColumn() {
        assertEquals(0..0, visibleFeedRange(intArrayOf(-1, 0), intArrayOf(-1, 0), 1))
        assertEquals(2..4, visibleFeedRange(intArrayOf(2, -1), intArrayOf(4, -1), 6))
    }

    @Test fun loadingAndDetachedListsHaveNoVisibleItems() {
        assertTrue(visibleFeedRange(intArrayOf(), intArrayOf(), 0).isEmpty())
        assertTrue(visibleFeedRange(intArrayOf(-1, -1), intArrayOf(-1, -1), 5).isEmpty())
        assertTrue(visibleFeedRange(intArrayOf(1, 2), intArrayOf(-1, -1), 5).isEmpty())
    }

    @Test fun refreshCannotReadPastTheNewItemCount() {
        val first = intArrayOf(3, 4)
        val last = intArrayOf(7, 8)
        assertEquals(3..4, visibleFeedRange(first, last, 5))
        assertTrue(visibleFeedRange(first, last, 2).isEmpty())
        assertTrue(visibleFeedRange(first, last, 0).isEmpty())
    }
}
