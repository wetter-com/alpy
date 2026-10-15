package com.wetter.ski.feature.planner

import com.wetter.ski.feature.planner.data.MapStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class MapStyleTest {
    @Test fun `a stored style is kept`() {
        val style = MapStyle.stored("relief", legacyWinterLook = true)

        assertEquals(MapStyle.RELIEF, style)
    }

    @Test fun `without a stored style the old winter look decides`() {
        assertEquals(MapStyle.WINTER, MapStyle.stored(null, legacyWinterLook = true))
        assertEquals(MapStyle.NATURAL, MapStyle.stored(null, legacyWinterLook = false))
    }

    @Test fun `an unknown style falls back like a missing one`() {
        val style = MapStyle.stored("night", legacyWinterLook = true)

        assertEquals(MapStyle.WINTER, style)
    }
}
