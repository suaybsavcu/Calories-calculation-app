package com.example.util

import com.example.ai.FoodAnalysisValidator
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Consistency checks for the daily targets edited in the goals dialog.
 *
 * The four targets are entered independently, so it is easy to save e.g. a 1500 kcal goal
 * with macros that add up to 2600 kcal. Pure Kotlin (no Android types), covered by JVM tests.
 */
object NutritionGoals {

    /** Relative difference above which the macro targets are reported as inconsistent. */
    const val DEFAULT_TOLERANCE = 0.10

    /** Calories implied by the macro targets, using the same Atwater factors as meal validation. */
    fun macroGoalCalories(proteinGrams: Long, carbsGrams: Long, fatGrams: Long): Long =
        Math.round(
            FoodAnalysisValidator.macroCalories(proteinGrams.toDouble(), carbsGrams.toDouble(), fatGrams.toDouble())
        )

    /**
     * Signed difference in percent between the macro-implied calories and [calorieGoal]
     * (positive = macros exceed the goal), or null when they agree within [tolerance]
     * or the calorie goal is not positive.
     */
    fun macroMismatchPercent(
        calorieGoal: Long,
        proteinGrams: Long,
        carbsGrams: Long,
        fatGrams: Long,
        tolerance: Double = DEFAULT_TOLERANCE
    ): Int? {
        require(tolerance >= 0.0) { "tolerance must be >= 0, was $tolerance" }
        if (calorieGoal <= 0L) return null
        val diff = (macroGoalCalories(proteinGrams, carbsGrams, fatGrams) - calorieGoal).toDouble()
        if (abs(diff) <= tolerance * calorieGoal) return null
        return (diff / calorieGoal * 100).roundToInt()
    }
}
