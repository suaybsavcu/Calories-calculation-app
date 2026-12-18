package com.example

import com.example.data.model.MealLog
import com.example.data.model.UserProfile
import com.example.util.DailySummary
import org.junit.Assert.assertEquals
import org.junit.Test

class DailySummaryTest {

    private fun meal(calories: Long, protein: Double = 0.0, carbs: Double = 0.0, fat: Double = 0.0) =
        MealLog(calories = calories, proteinGrams = protein, carbsGrams = carbs, fatGrams = fat)

    @Test
    fun emptyDay_hasZeroTotalsAndFullRemaining() {
        val s = DailySummary.summarizeDay(emptyList(), UserProfile(dailyCalorieGoal = 1800L))
        assertEquals(0L, s.totalCalories)
        assertEquals(0.0, s.totalProtein, 0.0)
        assertEquals(1800L, s.remainingCalories)
        assertEquals(0L, s.overCalories)
    }

    @Test
    fun nonPositiveGoals_fallBackToDefaults() {
        val profile = UserProfile(dailyCalorieGoal = 0L, dailyProteinGoal = -5L, dailyCarbsGoal = 0L, dailyFatGoal = -1L)
        val s = DailySummary.summarizeDay(emptyList(), profile)
        assertEquals(DailySummary.DEFAULT_CALORIE_GOAL, s.calorieGoal)
        assertEquals(DailySummary.DEFAULT_PROTEIN_GOAL, s.proteinGoal)
        assertEquals(DailySummary.DEFAULT_CARBS_GOAL, s.carbsGoal)
        assertEquals(DailySummary.DEFAULT_FAT_GOAL, s.fatGoal)
    }

    @Test
    fun macroTotals_areSummedAsDoubles() {
        val s = DailySummary.summarizeDay(
            listOf(meal(300L, 10.5, 40.25, 5.1), meal(450L, 20.25, 30.5, 12.4)),
            UserProfile()
        )
        assertEquals(750L, s.totalCalories)
        assertEquals(30.75, s.totalProtein, 1e-9)
        assertEquals(70.75, s.totalCarbs, 1e-9)
        assertEquals(17.5, s.totalFat, 1e-9)
        assertEquals(1250L, s.remainingCalories)
    }

    @Test
    fun overGoal_clampsRemainingAndReportsOverCalories() {
        val s = DailySummary.summarizeDay(listOf(meal(1200L), meal(1100L)), UserProfile(dailyCalorieGoal = 2000L))
        assertEquals(0L, s.remainingCalories)
        assertEquals(300L, s.overCalories)
    }
}
