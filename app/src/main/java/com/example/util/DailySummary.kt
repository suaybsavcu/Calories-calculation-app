package com.example.util

import com.example.data.model.MealLog
import com.example.data.model.UserProfile

/** Totals for one day of meals compared against the user's daily targets. */
data class DailyNutritionSummary(
    val totalCalories: Long = 0L,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val calorieGoal: Long = DailySummary.DEFAULT_CALORIE_GOAL,
    val proteinGoal: Long = DailySummary.DEFAULT_PROTEIN_GOAL,
    val carbsGoal: Long = DailySummary.DEFAULT_CARBS_GOAL,
    val fatGoal: Long = DailySummary.DEFAULT_FAT_GOAL,
    /** Calories left until the goal, clamped at 0. */
    val remainingCalories: Long = DailySummary.DEFAULT_CALORIE_GOAL,
    /** Calories eaten above the goal, clamped at 0 (remainingCalories hides this). */
    val overCalories: Long = 0L
)

/**
 * Builds the daily summary shown on the dashboard. Pure Kotlin (no Android types),
 * so it is covered by JVM tests instead of living inside the ViewModel.
 */
object DailySummary {
    const val DEFAULT_CALORIE_GOAL = 2000L
    const val DEFAULT_PROTEIN_GOAL = 130L
    const val DEFAULT_CARBS_GOAL = 220L
    const val DEFAULT_FAT_GOAL = 65L

    /** Returns [goal] when it is positive, otherwise [fallback] (unset or corrupted profile values). */
    fun goalOrDefault(goal: Long, fallback: Long): Long = if (goal > 0L) goal else fallback

    /** Sums [meals] and compares the calorie total with the goals in [profile]. */
    fun summarizeDay(meals: List<MealLog>, profile: UserProfile): DailyNutritionSummary {
        val totalCalories = meals.sumOf { it.calories }
        val calorieGoal = goalOrDefault(profile.dailyCalorieGoal, DEFAULT_CALORIE_GOAL)
        return DailyNutritionSummary(
            totalCalories = totalCalories,
            totalProtein = meals.sumOf { it.proteinGrams },
            totalCarbs = meals.sumOf { it.carbsGrams },
            totalFat = meals.sumOf { it.fatGrams },
            calorieGoal = calorieGoal,
            proteinGoal = goalOrDefault(profile.dailyProteinGoal, DEFAULT_PROTEIN_GOAL),
            carbsGoal = goalOrDefault(profile.dailyCarbsGoal, DEFAULT_CARBS_GOAL),
            fatGoal = goalOrDefault(profile.dailyFatGoal, DEFAULT_FAT_GOAL),
            remainingCalories = (calorieGoal - totalCalories).coerceAtLeast(0L),
            overCalories = (totalCalories - calorieGoal).coerceAtLeast(0L)
        )
    }
}
