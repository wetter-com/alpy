package com.wetter.ski.feature.planner.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlpyLinkTest {
    @Test
    fun `tabs and the game`() {
        assertEquals(AlpyLink.Home, AlpyLink.parse("alpy://home"))
        assertEquals(AlpyLink.Brief, AlpyLink.parse("alpy://brief"))
        assertEquals(AlpyLink.Map, AlpyLink.parse("alpy://map/"))
        assertEquals(AlpyLink.Game, AlpyLink.parse("alpy://game?source=push"))
    }

    @Test
    fun `area with and without tab`() {
        assertEquals(AlpyLink.Area("hochzillertal"), AlpyLink.parse("alpy://area/hochzillertal"))
        assertEquals(AlpyLink.Area("hochzillertal", "lifts"), AlpyLink.parse("alpy://area/hochzillertal/lifts"))
        assertEquals(AlpyLink.Area("hochzillertal"), AlpyLink.parse("alpy://area/hochzillertal/unknown"))
    }

    @Test
    fun `unknown links`() {
        assertNull(AlpyLink.parse("https://www.wetter.com/"))
        assertNull(AlpyLink.parse("alpy://area"))
        assertNull(AlpyLink.parse("alpy://nowhere"))
        assertNull(AlpyLink.parse("evening_brief"))
    }
}
