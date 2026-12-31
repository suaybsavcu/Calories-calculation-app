package com.example

import com.example.data.model.MealLog
import com.example.data.model.UserProfile
import com.example.util.DailySummary
import com.example.util.WeeklySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklySummaryTest {

    private fun meal(calories: Long, protein: Double = 0.0, carbs: Double = 0.0, fat: Double = 0.0) =
        MealLog(calories = calories, proteinGrams = protein, carbsGrams = carbs, fatGrams = fat)

    @Test
    fun windowDays_coversSevenDaysAcrossMonthBoundary() {
        assertEquals(
            listOf("2026-02-25", "2026-02-26", "2026-02-27", "2026-02-28", "2026-03-01", "2026-03-02", "2026-03-03"),
            WeeklySummary.windowDays("2026-03-03")
        )
        assertTrue(WeeklySummary.windowDays("2026-02-30").isEmpty())
    }

    @Test
    fun emptyWeek_hasNoAveragesAndSevenUnloggedDays() {
        val s = WeeklySummary.summarizeWeek(emptyMap(), UserProfile(), "2026-12-31")
        assertEquals(0, s.loggedDays)
        assertEquals(7, s.unloggedDays)
        assertNull(s.averageCalories)
        assertNull(s.averageProtein)
        assertEquals(0, s.daysWithinGoal + s.daysOverGoal + s.daysUnderGoal)
    }

    @Test
    fun partiallyLoggedWeek_averagesOnlyLoggedDays() {
        val meals = mapOf(
            "2026-12-30" to listOf(meal(1000L, protein = 50.0), meal(800L, protein = 30.0)),
            "2026-12-31" to listOf(meal(2200L, protein = 100.0)),
            "2026-12-29" to emptyList(), // an empty list is not a logged day
            "2026-12-01" to listOf(meal(5000L)) // outside the window
        )
        val s = WeeklySummary.summarizeWeek(meals, UserProfile(dailyCalorieGoal = 2000L), "2026-12-31")
        assertEquals(2, s.loggedDays)
        assertEquals(5, s.unloggedDays)
        assertEquals(2000.0, s.averageCalories!!, 1e-9)
        assertEquals(90.0, s.averageProtein!!, 1e-9)
    }

    @Test
    fun goalBands_countWithinOverAndUnderDays() {
        val meals = mapOf(
            "2026-12-25" to listOf(meal(2200L)), // +10%: within (inclusive)
            "2026-12-26" to listOf(meal(1800L)), // -10%: within (inclusive)
            "2026-12-27" to listOf(meal(2201L)), // over
            "2026-12-28" to listOf(meal(1500L)) // under
        )
        val s = WeeklySummary.summarizeWeek(meals, UserProfile(dailyCalorieGoal = 2000L), "2026-12-31")
        assertEquals(2, s.daysWithinGoal)
        assertEquals(1, s.daysOverGoal)
        assertEquals(1, s.daysUnderGoal)
    }

    @Test
    fun corruptedGoal_fallsBackToDefault() {
        val meals = mapOf("2026-12-31" to listOf(meal(DailySummary.DEFAULT_CALORIE_GOAL)))
        val s = WeeklySummary.summarizeWeek(meals, UserProfile(dailyCalorieGoal = 0L), "2026-12-31")
        assertEquals(DailySummary.DEFAULT_CALORIE_GOAL, s.calorieGoal)
        assertEquals(1, s.daysWithinGoal)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidEndDay_isRejected() {
        WeeklySummary.summarizeWeek(emptyMap(), UserProfile(), "31.12.2026")
    }
}
