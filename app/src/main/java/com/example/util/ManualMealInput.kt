package com.example.util

import com.example.ai.FoodAnalysisValidator

/**
 * Parses and validates the text fields of the manual meal dialog.
 *
 * Previously the dialog used `toDoubleOrNull() ?: 0.0`, so "12,5" (comma decimal, the
 * default on Turkish keyboards), "-5" or a typo was silently saved as 0 g, and a very long
 * calorie number overflowed to 0 kcal. Pure Kotlin (no Android types), covered by JVM tests.
 * Uses the same upper bounds as the Gemini output validation.
 */
object ManualMealInput {

    data class Values(
        val calories: Long,
        val proteinGrams: Double,
        val carbsGrams: Double,
        val fatGrams: Double
    )

    /**
     * Calories in kcal: blank means 0; otherwise whole digits in 0..[FoodAnalysisValidator.MAX_CALORIES].
     * Returns null for anything else.
     */
    fun parseCalories(text: String): Long? {
        val t = text.trim()
        if (t.isEmpty()) return 0L
        if (!t.all { it.isDigit() }) return null
        val value = t.toLongOrNull() ?: return null
        return value.takeIf { it <= FoodAnalysisValidator.MAX_CALORIES }
    }

    /**
     * Grams: blank means 0; accepts "." or "," as decimal separator. Returns null for
     * negative, non-numeric, non-finite or values above [FoodAnalysisValidator.MAX_MACRO_GRAMS].
     */
    fun parseGrams(text: String): Double? {
        val t = text.trim().replace(',', '.')
        if (t.isEmpty()) return 0.0
        // Plain decimal only: rejects "1e3", "NaN", "Infinity", "-5", "1.2.3".
        if (!Regex("""\d+(\.\d*)?|\.\d+""").matches(t)) return null
        val value = t.toDoubleOrNull() ?: return null
        return value.takeIf { it.isFinite() && it <= FoodAnalysisValidator.MAX_MACRO_GRAMS }
    }

    /**
     * Parses all four fields. Returns null if any field is invalid or the entry is empty
     * (0 kcal and no macros). When calories are left at 0 but macros are given, calories are
     * derived from the macros (4·P + 4·C + 9·F), like for Gemini results.
     */
    fun parse(caloriesText: String, proteinText: String, carbsText: String, fatText: String): Values? {
        val protein = parseGrams(proteinText) ?: return null
        val carbs = parseGrams(carbsText) ?: return null
        val fat = parseGrams(fatText) ?: return null
        var calories = parseCalories(caloriesText) ?: return null
        if (calories == 0L) {
            calories = Math.round(FoodAnalysisValidator.macroCalories(protein, carbs, fat))
                .coerceAtMost(FoodAnalysisValidator.MAX_CALORIES)
        }
        if (calories == 0L) return null
        return Values(calories, protein, carbs, fat)
    }
}
