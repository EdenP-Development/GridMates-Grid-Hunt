package com.playereden.gridhunt.core

import org.junit.Assert.*
import org.junit.Test

class MapFeedbackPolicyTest {
    private val a = GridReference.parse("2437")
    private val b = GridReference.parse("2538")
    private val c = GridReference.parse("2639")

    @Test fun selectionRequiresChangedNonNullCellAndActiveControls() {
        assertTrue(MapFeedbackPolicy.selectionChanged(null, a, true, true))
        assertTrue(MapFeedbackPolicy.selectionChanged(a, b, true, true))
        assertFalse(MapFeedbackPolicy.selectionChanged(a, a, true, true))
        assertFalse(MapFeedbackPolicy.selectionChanged(a, null, true, true))
        assertFalse(MapFeedbackPolicy.selectionChanged(a, b, false, true))
        assertFalse(MapFeedbackPolicy.selectionChanged(a, b, true, false))
    }

    @Test fun onlyOneMonotonicEarnedAdditionCelebrates() {
        assertEquals(a, MapFeedbackPolicy.newlyEarned(emptySet(), setOf(a), true))
        assertEquals(b, MapFeedbackPolicy.newlyEarned(setOf(a), setOf(a,b), true))
        assertNull(MapFeedbackPolicy.newlyEarned(null, setOf(a), true))
        assertNull(MapFeedbackPolicy.newlyEarned(setOf(a), setOf(a), true))
        assertNull(MapFeedbackPolicy.newlyEarned(setOf(a), emptySet(), true))
        assertNull(MapFeedbackPolicy.newlyEarned(setOf(a), setOf(b), true))
        assertNull(MapFeedbackPolicy.newlyEarned(setOf(a), setOf(a,b,c), true))
        assertNull(MapFeedbackPolicy.newlyEarned(setOf(a), setOf(a,b), false))
    }

    @Test fun foregroundReturnDoesNotReplayPreviouslyObservedProgress() {
        val old = setOf(a)
        val current = setOf(a,b)
        assertNull(MapFeedbackPolicy.newlyEarned(old, current, false))
        assertNull(MapFeedbackPolicy.newlyEarned(current, current, true))
        assertEquals(c, MapFeedbackPolicy.newlyEarned(current, current + c, true))
    }
}
