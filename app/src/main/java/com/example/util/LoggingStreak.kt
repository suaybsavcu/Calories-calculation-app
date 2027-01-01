package com.example.util

/** Consecutive-day logging streaks computed from the ISO dates that have at least one meal. */
data class StreakSummary(
    /**
     * Consecutive logged days ending today. If today has no meal yet, the streak ending
     * yesterday is still counted, so it does not drop to 0 before the first meal of the day.
     */
    val currentStreak: Int,
    /** Longest run of consecutive logged days among the given dates (future dates ignored). */
    val longestStreak: Int,
    /** True when today already has a meal, i.e. the current streak is safe for today. */
    val loggedToday: Boolean
)

/**
 * Pure Kotlin (no Android types), covered by JVM tests. Dates are ISO `yyyy-MM-dd` strings,
 * the format meals are stored with; invalid dates and dates after `today` are ignored.
 */
object LoggingStreak {

    fun summarize(loggedDates: Collection<String>, today: String): StreakSummary {
        require(DayNavigator.parse(today) != null) { "today must be an ISO yyyy-MM-dd date, got '$today'" }
        // ISO dates of equal length compare correctly as strings.
        val days = loggedDates.filter { DayNavigator.parse(it) != null && it <= today }.toSortedSet()

        var longest = 0
        var run = 0
        var previous: String? = null
        for (day in days) {
            run = if (previous != null && nextDay(previous) == day) run + 1 else 1
            if (run > longest) longest = run
            previous = day
        }

        val loggedToday = today in days
        var current = 0
        var cursor = if (loggedToday) today else DayNavigator.step(today, -1, today)
        while (cursor in days) {
            current++
            cursor = DayNavigator.step(cursor, -1, today)
        }
        return StreakSummary(currentStreak = current, longestStreak = longest, loggedToday = loggedToday)
    }

    // DayNavigator.step clamps to its third argument, so pass the far-future day itself.
    private fun nextDay(day: String): String = DayNavigator.step(day, 1, "9999-12-31")
}
