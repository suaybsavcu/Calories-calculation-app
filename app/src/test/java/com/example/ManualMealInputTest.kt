package com.example

import com.example.ai.FoodAnalysisValidator
import com.example.util.ManualMealInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ManualMealInputTest {

    @Test
    fun parseGrams_acceptsDotAndCommaDecimals() {
        assertEquals(12.5, ManualMealInput.parseGrams("12.5")!!, 0.0)
        assertEquals(12.5, ManualMealInput.parseGrams(" 12,5 ")!!, 0.0)
        assertEquals(0.5, ManualMealInput.parseGrams(".5")!!, 0.0)
        assertEquals(0.0, ManualMealInput.parseGrams("")!!, 0.0)
    }

    @Test
    fun parseGrams_rejectsInvalidNegativeAndOutOfRange() {
        listOf("-5", "abc", "1.2.3", "1e3", "NaN", "Infinity", "501").forEach {
            assertNull("expected null for '$it'", ManualMealInput.parseGrams(it))
        }
        assertEquals(FoodAnalysisValidator.MAX_MACRO_GRAMS, ManualMealInput.parseGrams("500")!!, 0.0)
    }

    @Test
    fun parseCalories_rejectsOverflowAndTooLarge() {
        assertEquals(0L, ManualMealInput.parseCalories(" "))
        assertEquals(450L, ManualMealInput.parseCalories("450"))
        assertNull(ManualMealInput.parseCalories("5001"))
        assertNull(ManualMealInput.parseCalories("99999999999999999999"))
        assertNull(ManualMealInput.parseCalories("-10"))
    }

    @Test
    fun parse_derivesCaloriesFromMacrosWhenEmpty() {
        val values = ManualMealInput.parse("", "10", "10", "10")!!
        assertEquals(170L, values.calories)
        assertEquals(450L, ManualMealInput.parse("450", "", "", "")!!.calories)
    }

    @Test
    fun parse_returnsNullForEmptyOrInvalidEntry() {
        assertNull(ManualMealInput.parse("", "", "", ""))
        assertNull(ManualMealInput.parse("0", "0", "0", "0"))
        assertNull(ManualMealInput.parse("300", "-1", "", ""))
    }
}
