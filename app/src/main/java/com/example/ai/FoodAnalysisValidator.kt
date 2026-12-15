package com.example.ai

import com.example.data.model.FoodAnalysisResult

/**
 * Cleans up the values Gemini returns before they reach the UI or Firestore.
 *
 * The JSON schema guarantees the field types, not that the numbers are sensible: a model
 * can return negative grams, an unknown meal type or a calorie total that has nothing to
 * do with its own macros. This object is pure Kotlin (no Android types), so it is covered
 * by plain JVM unit tests.
 */
object FoodAnalysisValidator {

    val MEAL_TYPES = setOf("BREAKFAST", "LUNCH", "DINNER", "SNACK", "DRINK")
    const val DEFAULT_MEAL_TYPE = "LUNCH"

    /** Upper bounds for a single photographed portion; anything above is treated as a model error. */
    const val MAX_CALORIES = 5_000L
    const val MAX_MACRO_GRAMS = 500.0

    /** Atwater factors: kcal per gram of protein, carbohydrate and fat. */
    private const val KCAL_PER_G_PROTEIN = 4.0
    private const val KCAL_PER_G_CARBS = 4.0
    private const val KCAL_PER_G_FAT = 9.0

    /** Calories implied by the macros (protein*4 + carbs*4 + fat*9). */
    fun macroCalories(proteinGrams: Double, carbsGrams: Double, fatGrams: Double): Double =
        proteinGrams * KCAL_PER_G_PROTEIN + carbsGrams * KCAL_PER_G_CARBS + fatGrams * KCAL_PER_G_FAT

    /**
     * True when the reported calories are within [tolerance] (relative) of the macro-based
     * estimate. Small meals (under 50 kcal either way) are always treated as consistent,
     * because rounding dominates there.
     */
    fun isCalorieMacroConsistent(result: FoodAnalysisResult, tolerance: Double = 0.25): Boolean {
        require(tolerance >= 0.0) { "tolerance must be >= 0, was $tolerance" }
        val fromMacros = macroCalories(result.proteinGrams, result.carbsGrams, result.fatGrams)
        val reported = result.calories.toDouble()
        if (reported < 50.0 && fromMacros < 50.0) return true
        val reference = maxOf(reported, fromMacros)
        return kotlin.math.abs(reported - fromMacros) <= tolerance * reference
    }

    /**
     * Returns a copy with values forced into valid ranges:
     * negative or non-finite macros become 0, values are capped at [MAX_CALORIES] /
     * [MAX_MACRO_GRAMS], the health score is kept in 1..100, an unknown meal type falls
     * back to [DEFAULT_MEAL_TYPE], and blank names / ingredients are cleaned up.
     * If the model reports 0 kcal but non-zero macros, calories are derived from the macros.
     */
    fun sanitize(result: FoodAnalysisResult): FoodAnalysisResult {
        val protein = cleanGrams(result.proteinGrams)
        val carbs = cleanGrams(result.carbsGrams)
        val fat = cleanGrams(result.fatGrams)
        var calories = result.calories.coerceIn(0L, MAX_CALORIES)
        if (calories == 0L) {
            calories = Math.round(macroCalories(protein, carbs, fat)).coerceIn(0L, MAX_CALORIES)
        }
        val mealType = result.mealType.trim().uppercase().takeIf { it in MEAL_TYPES } ?: DEFAULT_MEAL_TYPE
        return result.copy(
            foodName = result.foodName.trim().ifEmpty { "Unknown Meal" },
            mealType = mealType,
            calories = calories,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            healthScore = result.healthScore.coerceIn(1L, 100L),
            ingredients = result.ingredients.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        )
    }

    private fun cleanGrams(value: Double): Double =
        if (value.isNaN() || value < 0.0) 0.0 else value.coerceAtMost(MAX_MACRO_GRAMS)
}
