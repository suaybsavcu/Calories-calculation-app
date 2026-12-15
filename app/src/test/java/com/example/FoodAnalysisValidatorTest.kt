package com.example

import com.example.ai.FoodAnalysisValidator
import com.example.data.model.FoodAnalysisResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodAnalysisValidatorTest {

    private fun result(
        name: String = "Lahmacun",
        mealType: String = "LUNCH",
        calories: Long = 400L,
        protein: Double = 20.0,
        carbs: Double = 50.0,
        fat: Double = 13.0,
        healthScore: Long = 70L,
        ingredients: List<String> = listOf("hamur", "kıyma")
    ) = FoodAnalysisResult(name, mealType, calories, protein, carbs, fat, healthScore, "", ingredients)

    @Test
    fun macroCalories_usesAtwaterFactors() {
        assertEquals(4.0 * 20 + 4.0 * 50 + 9.0 * 13, FoodAnalysisValidator.macroCalories(20.0, 50.0, 13.0), 1e-9)
    }

    @Test
    fun sanitize_clampsInvalidNumbers() {
        val clean = FoodAnalysisValidator.sanitize(
            result(calories = 99_999L, protein = -5.0, carbs = Double.NaN, fat = 900.0, healthScore = 0L)
        )
        assertEquals(FoodAnalysisValidator.MAX_CALORIES, clean.calories)
        assertEquals(0.0, clean.proteinGrams, 0.0)
        assertEquals(0.0, clean.carbsGrams, 0.0)
        assertEquals(FoodAnalysisValidator.MAX_MACRO_GRAMS, clean.fatGrams, 0.0)
        assertEquals(1L, clean.healthScore)
    }

    @Test
    fun sanitize_normalizesMealTypeNameAndIngredients() {
        val clean = FoodAnalysisValidator.sanitize(
            result(name = "  ", mealType = " dinner ", ingredients = listOf(" domates ", "", "domates", "biber"))
        )
        assertEquals("DINNER", clean.mealType)
        assertEquals("Unknown Meal", clean.foodName)
        assertEquals(listOf("domates", "biber"), clean.ingredients)
        assertEquals("LUNCH", FoodAnalysisValidator.sanitize(result(mealType = "BRUNCH")).mealType)
    }

    @Test
    fun sanitize_derivesCaloriesFromMacrosWhenMissing() {
        val clean = FoodAnalysisValidator.sanitize(result(calories = 0L, protein = 10.0, carbs = 10.0, fat = 10.0))
        assertEquals(170L, clean.calories)
    }

    @Test
    fun consistency_flagsCaloriesFarFromMacros() {
        assertTrue(FoodAnalysisValidator.isCalorieMacroConsistent(result(calories = 397L)))
        assertFalse(FoodAnalysisValidator.isCalorieMacroConsistent(result(calories = 1200L)))
        assertTrue(FoodAnalysisValidator.isCalorieMacroConsistent(result(calories = 5L, protein = 0.0, carbs = 2.0, fat = 0.0)))
    }
}
