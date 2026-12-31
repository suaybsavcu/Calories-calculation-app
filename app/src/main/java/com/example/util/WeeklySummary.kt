package com.example.util

import com.example.data.model.MealLog
import com.example.data.model.UserProfile
import kotlin.math.abs

/** Calorie and macro averages for the 7 days ending at [endDay], compared with the calorie goal. */
data class WeeklyNutritionSummary(
    /** ISO dates of the window, oldest first (always [WeeklySummary.WINDOW_DAYS] entries). */
    val days: List<String>,
    /** Days with at least one meal; days without meals are not averaged as 0 kcal. */
    val loggedDays: Int,
    val unloggedDays: Int,
    /** Mean daily calories over the logged days, or null when nothing was logged. */
    val averageCalories: Double?,
    val averageProtein: Double?,
    val averageCarbs: Double?,
    val averageFat: Double?,
    val calorieGoal: Long,
    /** Logged days whose total is within the tolerance (default ±10%) of [calorieGoal]. */
    val daysWithinGoal: Int,
    /** Logged days above the upper tolerance bound. */
    val daysOverGoal: Int,
    /** Logged days below the lower tolerance bound. */
    val daysUnderGoal: Int
)

/**
 * Weekly view on top of [DailySummary]: shows whether goals are met over time, not just today.
 * Pure Kotlin (no Android types) and covered by JVM tests. Dates are ISO `yyyy-MM-dd` strings,
 * the format meals are stored with, because minSdk 24 has no `java.time` without desugaring.
 */
object WeeklySummary {
    const val WINDOW_DAYS = 7
    const val DEFAULT_TOLERANCE = 0.10

    /** The [WINDOW_DAYS] ISO dates ending at [endDay], oldest first; empty if [endDay] is invalid. */
    fun windowDays(endDay: String): List<String> {
        if (DayNavigator.parse(endDay) == null) return emptyList()
        return (WINDOW_DAYS - 1 downTo 0).map { DayNavigator.step(endDay, -it, endDay) }
    }

    /**
     * Summarizes the week ending at [endDay]. [mealsByDay] maps ISO dates to that day's meals;
     * dates outside the window are ignored. The calorie goal comes from [profile] with the same
     * fallback for unset or corrupted values as the daily summary.
     */
    fun summarizeWeek(
        mealsByDay: Map<String, List<MealLog>>,
        profile: UserProfile,
        endDay: String,
        tolerance: Double = DEFAULT_TOLERANCE
    ): WeeklyNutritionSummary {
        require(tolerance >= 0.0) { "tolerance must be >= 0, got $tolerance" }
        val days = windowDays(endDay)
        require(days.isNotEmpty()) { "endDay must be an ISO yyyy-MM-dd date, got '$endDay'" }
        val calorieGoal = DailySummary.goalOrDefault(profile.dailyCalorieGoal, DailySummary.DEFAULT_CALORIE_GOAL)

        val logged = days.mapNotNull { day ->
            mealsByDay[day]?.takeIf { it.isNotEmpty() }?.let { DailySummary.summarizeDay(it, profile) }
        }
        val within = logged.count { abs(it.totalCalories - calorieGoal) <= tolerance * calorieGoal }
        val over = logged.count { it.totalCalories > calorieGoal * (1 + tolerance) }

        fun avg(selector: (DailyNutritionSummary) -> Double): Double? =
            if (logged.isEmpty()) null else logged.sumOf(selector) / logged.size

        return WeeklyNutritionSummary(
            days = days,
            loggedDays = logged.size,
            unloggedDays = days.size - logged.size,
            averageCalories = avg { it.totalCalories.toDouble() },
            averageProtein = avg { it.totalProtein },
            averageCarbs = avg { it.totalCarbs },
            averageFat = avg { it.totalFat },
            calorieGoal = calorieGoal,
            daysWithinGoal = within,
            daysOverGoal = over,
            daysUnderGoal = logged.size - within - over
        )
    }
}
