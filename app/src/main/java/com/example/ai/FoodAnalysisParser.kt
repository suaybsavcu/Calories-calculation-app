package com.example.ai

import com.example.data.model.FoodAnalysisResult
import org.json.JSONException
import org.json.JSONObject
import kotlin.math.roundToLong

/**
 * Turns the raw text of a Gemini food-analysis response into a [FoodAnalysisResult].
 *
 * Kept separate from [CalorieAiService] (no Bitmap, no network, no logging) so the parsing
 * rules can be unit-tested. Missing or JSON-null fields fall back to defaults instead of the
 * literal string "null", fractional calories are rounded, a ```json code fence around the
 * payload is tolerated, and the result always goes through [FoodAnalysisValidator.sanitize].
 */
object FoodAnalysisParser {

    const val DEFAULT_FOOD_NAME = "Unknown Meal"
    const val DEFAULT_HEALTH_SCORE = 75L
    const val DEFAULT_SUMMARY = "Nutritious meal analyzed by CaloSnap."

    /**
     * @throws IllegalStateException if [rawText] is null/blank or is not a JSON object.
     */
    fun parse(rawText: String?): FoodAnalysisResult {
        val text = stripCodeFence(rawText.orEmpty())
        if (text.isEmpty()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
        val json = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw IllegalStateException("Gemini returned a response that is not valid JSON.", e)
        }

        val ingredients = mutableListOf<String>()
        val ingredientsArray = json.optJSONArray("ingredients")
        if (ingredientsArray != null) {
            for (i in 0 until ingredientsArray.length()) {
                if (ingredientsArray.isNull(i)) continue
                val item = ingredientsArray.optString(i)
                if (item.isNotBlank()) ingredients.add(item)
            }
        }

        val parsed = FoodAnalysisResult(
            foodName = json.stringOrNull("foodName") ?: DEFAULT_FOOD_NAME,
            mealType = json.stringOrNull("mealType") ?: FoodAnalysisValidator.DEFAULT_MEAL_TYPE,
            calories = json.roundedLong("calories", 0L),
            proteinGrams = json.optDouble("proteinGrams", 0.0),
            carbsGrams = json.optDouble("carbsGrams", 0.0),
            fatGrams = json.optDouble("fatGrams", 0.0),
            healthScore = json.roundedLong("healthScore", DEFAULT_HEALTH_SCORE),
            analysisSummary = json.stringOrNull("analysisSummary") ?: DEFAULT_SUMMARY,
            ingredients = ingredients
        )
        // Schema guarantees types, not sane values: clamp ranges and normalize fields.
        return FoodAnalysisValidator.sanitize(parsed)
    }

    /** Removes a surrounding Markdown code fence (``` or ```json) if the model added one. */
    internal fun stripCodeFence(text: String): String {
        val trimmed = text.trim()
        if (!trimmed.startsWith("```")) return trimmed
        return trimmed
            .removePrefix("```")
            .removePrefix("json")
            .removeSuffix("```")
            .trim()
    }

    /** optString() turns JSON null into the string "null"; treat null/blank as missing instead. */
    private fun JSONObject.stringOrNull(name: String): String? =
        if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }

    /** Reads a number (or numeric string) and rounds it, so 412.6 kcal becomes 413, not 412. */
    private fun JSONObject.roundedLong(name: String, fallback: Long): Long {
        val value = optDouble(name, Double.NaN)
        return if (value.isNaN() || value.isInfinite()) fallback else value.roundToLong()
    }
}
