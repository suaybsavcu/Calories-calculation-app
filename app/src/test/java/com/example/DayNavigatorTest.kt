package com.example

import com.example.util.DayNavigator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DayNavigatorTest {

    private val today = "2026-12-23"

    @Test
    fun stepsBackAcrossMonthAndYearBoundaries() {
        assertEquals("2026-11-30", DayNavigator.step("2026-12-01", -1, today))
        assertEquals("2025-12-31", DayNavigator.step("2026-01-01", -1, today))
    }

    @Test
    fun handlesLeapDay() {
        assertEquals("2024-02-29", DayNavigator.step("2024-03-01", -1, today))
        assertEquals("2024-03-01", DayNavigator.step("2024-02-29", 1, today))
        assertEquals("2023-03-01", DayNavigator.step("2023-02-28", 1, today))
    }

    @Test
    fun clampsFutureDatesToToday() {
        assertEquals(today, DayNavigator.step(today, 1, today))
        assertEquals(today, DayNavigator.step("2026-12-20", 7, today))
        assertEquals("2026-12-22", DayNavigator.step("2026-12-21", 1, today))
    }

    @Test
    fun invalidInputFallsBackToToday() {
        assertEquals(today, DayNavigator.step("", -1, today))
        assertEquals(today, DayNavigator.step("23.12.2026", -1, today))
        assertEquals(today, DayNavigator.step("2026-02-30", -1, today))
        assertNull(DayNavigator.parse("2026-13-01"))
    }

    @Test
    fun canStepForwardOnlyBeforeToday() {
        assertTrue(DayNavigator.canStepForward("2026-12-22", today))
        assertFalse(DayNavigator.canStepForward(today, today))
    }
}
