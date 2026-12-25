package com.example

import com.example.util.NutritionGoals
import com.example.util.ProfileFields
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ProfileFieldsTest {

    private val goalKeys = setOf("dailyCalorieGoal", "dailyProteinGoal", "dailyCarbsGoal", "dailyFatGoal")

    @Test
    fun updateWithoutGoals_doesNotTouchSavedTargets() {
        val fields = ProfileFields.forUpdate("a@b.com", "Ada")
        assertEquals(mapOf("email" to "a@b.com", "displayName" to "Ada"), fields)
        assertFalse(fields.keys.any { it in goalKeys })
    }

    @Test
    fun updateWithGoals_writesAllFourTargets() {
        val fields = ProfileFields.forUpdate(null, null, NutritionGoals.Goals(1800L, 120L, 200L, 60L))
        assertEquals(
            mapOf(
                "dailyCalorieGoal" to 1800L,
                "dailyProteinGoal" to 120L,
                "dailyCarbsGoal" to 200L,
                "dailyFatGoal" to 60L
            ),
            fields
        )
    }

    @Test
    fun create_usesDefaultGoalsAndOmitsNullIdentity() {
        val fields = ProfileFields.forCreate("uid1", email = null, displayName = null)
        assertEquals(
            mapOf(
                "userId" to "uid1",
                "dailyCalorieGoal" to 2000L,
                "dailyProteinGoal" to 130L,
                "dailyCarbsGoal" to 220L,
                "dailyFatGoal" to 65L
            ),
            fields
        )
    }

    @Test
    fun create_withGoals_usesGivenTargets() {
        val fields = ProfileFields.forCreate("uid1", "a@b.com", "Ada", NutritionGoals.Goals(2500L, 150L, 300L, 80L))
        assertEquals(2500L, fields["dailyCalorieGoal"])
        assertEquals(80L, fields["dailyFatGoal"])
        assertEquals("a@b.com", fields["email"])
        assertEquals("Ada", fields["displayName"])
    }

    @Test
    fun defaultGoals_passValidation() {
        val g = ProfileFields.DEFAULT_GOALS
        assertEquals(
            null,
            NutritionGoals.validationError(
                g.calories.toString(), g.proteinGrams.toString(), g.carbsGrams.toString(), g.fatGrams.toString()
            )
        )
    }
}
