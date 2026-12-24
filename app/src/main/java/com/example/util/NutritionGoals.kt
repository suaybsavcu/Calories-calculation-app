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

    /*
     * Allowed ranges, kept identical to the `dailyCalorieGoal` / `daily*Goal` checks in
     * firestore.rules. Values outside them would be rejected by Firestore with a generic
     * permission error, so the goals dialog validates them before saving.
     */
    const val MIN_CALORIE_GOAL = 500L
    const val MAX_CALORIE_GOAL = 10_000L
    const val MAX_PROTEIN_GOAL = 1_000L
    const val MAX_CARBS_GOAL = 2_000L
    const val MAX_FAT_GOAL = 1_000L

    data class Goals(val calories: Long, val proteinGrams: Long, val carbsGrams: Long, val fatGrams: Long)

    /**
     * Error message for the first invalid field, or null when all four targets are whole
     * numbers inside the ranges accepted by firestore.rules. Blank fields are invalid
     * (previously they were silently replaced with the default goals on save).
     */
    fun validationError(calorieText: String, proteinText: String, carbsText: String, fatText: String): String? {
        val fields = listOf(
            Triple("Calorie target", calorieText, MIN_CALORIE_GOAL..MAX_CALORIE_GOAL),
            Triple("Protein target", proteinText, 0L..MAX_PROTEIN_GOAL),
            Triple("Carbs target", carbsText, 0L..MAX_CARBS_GOAL),
            Triple("Fat target", fatText, 0L..MAX_FAT_GOAL)
        )
        for ((name, text, range) in fields) {
            val value = parseWhole(text)
            if (value == null || value !in range) {
                return "$name must be between ${range.first} and ${range.last}."
            }
        }
        return null
    }

    /** Parsed targets, or null when [validationError] reports a problem. */
    fun parseGoals(calorieText: String, proteinText: String, carbsText: String, fatText: String): Goals? {
        if (validationError(calorieText, proteinText, carbsText, fatText) != null) return null
        return Goals(
            parseWhole(calorieText)!!,
            parseWhole(proteinText)!!,
            parseWhole(carbsText)!!,
            parseWhole(fatText)!!
        )
    }

    private fun parseWhole(text: String): Long? {
        val t = text.trim()
        if (t.isEmpty() || !t.all { it.isDigit() }) return null
        return t.toLongOrNull()
    }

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
