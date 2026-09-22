package com.wetter.ski.core.common

import com.wetter.ski.core.common.SkiFormatters.DistanceUnit
import org.junit.Assert.assertEquals
import org.junit.Test

/** Expectations taken from the web app formatter tests (`helpers/formatters`). */
class SkiFormattersTest {
    @Test
    fun temperature() {
        assertEquals("3°", SkiFormatters.temperature(3.0))
        assertEquals("-2°", SkiFormatters.temperature(-2.0))
        assertEquals("3.5°", SkiFormatters.temperature(3.5))
        assertEquals("3", SkiFormatters.temperature(3.0, noDegree = true))
        assertEquals("k.A.", SkiFormatters.temperature(null))
    }

    @Test
    fun number() {
        assertEquals("1", SkiFormatters.number(1.0, 0))
        assertEquals("1,5", SkiFormatters.number(1.5, 1))
        assertEquals("1.234", SkiFormatters.number(1234.0, 0))
        assertEquals("1.234,57", SkiFormatters.number(1234.567, 2))
        assertEquals("0,1", SkiFormatters.number(0.05, 1))
    }

    @Test
    fun distance() {
        assertEquals("12 km", SkiFormatters.distance(12_345.0, DistanceUnit.KM))
        assertEquals("12,3 km", SkiFormatters.distance(12_345.0, DistanceUnit.KM, precision = 1))
        assertEquals("850 m", SkiFormatters.distance(850.0, DistanceUnit.M_OR_KM))
        assertEquals("2 km", SkiFormatters.distance(1_800.0, DistanceUnit.M_OR_KM))
        assertEquals("35 cm", SkiFormatters.distance(0.35, DistanceUnit.CM))
        assertEquals("k.A.", SkiFormatters.distance(null, DistanceUnit.KM))
        assertEquals("12", SkiFormatters.distance(12_000.0, DistanceUnit.KM, showUnit = false))
    }
}
