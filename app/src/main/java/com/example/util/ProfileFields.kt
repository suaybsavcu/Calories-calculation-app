package com.example.util

/**
 * Builds the field maps written to `users/{uid}`. Pure Kotlin (no Firebase types), so the
 * repository only adds the server timestamps and the logic is covered by JVM tests.
 *
 * The profile is written on every app start (to create it on first sign-in and to refresh
 * email / display name). Previously that call always passed the default goals, so an existing
 * profile's targets were reset to 2000 kcal / 130 P / 220 C / 65 F on each launch. Goal fields
 * are now only part of an update when [goals] is given.
 */
object ProfileFields {

    /** Goals used when a profile is created without explicit targets (same as [DailySummary] defaults). */
    val DEFAULT_GOALS = NutritionGoals.Goals(
        calories = DailySummary.DEFAULT_CALORIE_GOAL,
        proteinGrams = DailySummary.DEFAULT_PROTEIN_GOAL,
        carbsGrams = DailySummary.DEFAULT_CARBS_GOAL,
        fatGrams = DailySummary.DEFAULT_FAT_GOAL
    )

    /** Fields for a new profile document; [goals] defaults to [DEFAULT_GOALS]. Null email/name are omitted. */
    fun forCreate(
        userId: String,
        email: String?,
        displayName: String?,
        goals: NutritionGoals.Goals? = null
    ): Map<String, Any> =
        mapOf("userId" to userId) + identity(email, displayName) + goalFields(goals ?: DEFAULT_GOALS)

    /**
     * Fields for updating an existing profile: email / display name, plus the goal fields
     * only when [goals] is not null, so a plain refresh keeps the user's saved targets.
     */
    fun forUpdate(email: String?, displayName: String?, goals: NutritionGoals.Goals? = null): Map<String, Any> =
        identity(email, displayName) + (goals?.let(::goalFields) ?: emptyMap())

    private fun identity(email: String?, displayName: String?): Map<String, Any> = buildMap {
        email?.let { put("email", it) }
        displayName?.let { put("displayName", it) }
    }

    private fun goalFields(goals: NutritionGoals.Goals): Map<String, Any> = mapOf(
        "dailyCalorieGoal" to goals.calories,
        "dailyProteinGoal" to goals.proteinGrams,
        "dailyCarbsGoal" to goals.carbsGrams,
        "dailyFatGoal" to goals.fatGrams
    )
}
