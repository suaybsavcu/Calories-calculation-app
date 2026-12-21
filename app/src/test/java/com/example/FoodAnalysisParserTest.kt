package com.example

import com.example.ai.FoodAnalysisParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// org.json is an Android framework class (stubbed in plain JVM tests), so this runs on Robolectric.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FoodAnalysisParserTest {

    @Test
    fun parse_readsAllFieldsOfAValidResponse() {
        val result = FoodAnalysisParser.parse(
            """
            {"foodName":"Mercimek çorbası","mealType":"LUNCH","calories":180,
             "proteinGrams":9.5,"carbsGrams":26.0,"fatGrams":4.0,"healthScore":82,
             "analysisSummary":"Bir kase.","ingredients":["kırmızı mercimek","soğan"]}
            """.trimIndent()
        )
        assertEquals("Mercimek çorbası", result.foodName)
        assertEquals("LUNCH", result.mealType)
        assertEquals(180L, result.calories)
        assertEquals(9.5, result.proteinGrams, 1e-9)
        assertEquals(26.0, result.carbsGrams, 1e-9)
        assertEquals(4.0, result.fatGrams, 1e-9)
        assertEquals(82L, result.healthScore)
        assertEquals("Bir kase.", result.analysisSummary)
        assertEquals(listOf("kırmızı mercimek", "soğan"), result.ingredients)
    }

    @Test
    fun parse_rejectsEmptyAndNonJsonResponses() {
        for (raw in listOf(null, "", "   ")) {
            val e = assertThrows(IllegalStateException::class.java) { FoodAnalysisParser.parse(raw) }
            assertEquals("Gemini returned an empty response.", e.message)
        }
        for (raw in listOf("Sorry, I can't see any food.", "[1, 2]", "{\"foodName\":")) {
            val e = assertThrows(IllegalStateException::class.java) { FoodAnalysisParser.parse(raw) }
            assertEquals("Gemini returned a response that is not valid JSON.", e.message)
        }
    }

    @Test
    fun parse_acceptsJsonWrappedInACodeFence() {
        val result = FoodAnalysisParser.parse("```json\n{\"foodName\":\"Ayran\",\"mealType\":\"DRINK\",\"calories\":70}\n```")
        assertEquals("Ayran", result.foodName)
        assertEquals("DRINK", result.mealType)
        assertEquals(70L, result.calories)
    }

    @Test
    fun parse_usesDefaultsForMissingOrNullFieldsInsteadOfTheStringNull() {
        val result = FoodAnalysisParser.parse(
            """{"foodName":null,"mealType":null,"analysisSummary":null,"ingredients":["peynir",null,"  "]}"""
        )
        assertEquals(FoodAnalysisParser.DEFAULT_FOOD_NAME, result.foodName)
        assertEquals("LUNCH", result.mealType)
        assertEquals(FoodAnalysisParser.DEFAULT_SUMMARY, result.analysisSummary)
        assertEquals(FoodAnalysisParser.DEFAULT_HEALTH_SCORE, result.healthScore)
        assertEquals(listOf("peynir"), result.ingredients)
        assertEquals(0L, result.calories)
    }

    @Test
    fun parse_roundsFractionalNumbersAndAcceptsNumericStrings() {
        val result = FoodAnalysisParser.parse("""{"calories":412.6,"healthScore":"64.5","proteinGrams":"12"}""")
        assertEquals(413L, result.calories)
        assertEquals(65L, result.healthScore)
        assertEquals(12.0, result.proteinGrams, 1e-9)
    }

    @Test
    fun parse_sanitizesOutOfRangeValues() {
        val result = FoodAnalysisParser.parse(
            """{"mealType":"dinner","calories":-50,"proteinGrams":-3,"carbsGrams":40,"fatGrams":10,"healthScore":250}"""
        )
        assertEquals("DINNER", result.mealType)
        assertEquals(0.0, result.proteinGrams, 1e-9)
        // Negative calories are clamped to 0 and then derived from macros: 40*4 + 10*9.
        assertEquals(250L, result.calories)
        assertEquals(100L, result.healthScore)
        assertTrue(result.ingredients.isEmpty())
    }
}
