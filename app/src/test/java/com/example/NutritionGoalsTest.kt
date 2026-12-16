package com.example

import com.example.util.NutritionGoals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NutritionGoalsTest {

    @Test
    fun macroGoalCalories_usesAtwaterFactors() {
        // 130*4 + 220*4 + 65*9 = 1985
        assertEquals(1985L, NutritionGoals.macroGoalCalories(130L, 220L, 65L))
    }

    @Test
    fun defaultGoals_areConsistent() {
        assertNull(NutritionGoals.macroMismatchPercent(2000L, 130L, 220L, 65L))
    }

    @Test
    fun macrosAboveGoal_reportPositivePercent() {
        // 150*4 + 300*4 + 80*9 = 2520 kcal vs 1500 goal -> +68%
        assertEquals(68, NutritionGoals.macroMismatchPercent(1500L, 150L, 300L, 80L))
    }

    @Test
    fun macrosBelowGoal_reportNegativePercent() {
        // 50*4 + 100*4 + 20*9 = 780 kcal vs 2000 goal -> -61%
        assertEquals(-61, NutritionGoals.macroMismatchPercent(2000L, 50L, 100L, 20L))
    }

    @Test
    fun nonPositiveCalorieGoal_isIgnored() {
        assertNull(NutritionGoals.macroMismatchPercent(0L, 100L, 100L, 100L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeTolerance_isRejected() {
        NutritionGoals.macroMismatchPercent(2000L, 130L, 220L, 65L, tolerance = -0.1)
    }
}
