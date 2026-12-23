package com.example.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Day stepping for the dashboard's date navigator, kept out of the ViewModel so it
 * can be covered by JVM tests.
 *
 * Dates are ISO `yyyy-MM-dd` strings (the same format meals are stored with).
 * Uses [Calendar] instead of `java.time` because minSdk is 24 and core library
 * desugaring is not enabled.
 */
object DayNavigator {
    private const val PATTERN = "yyyy-MM-dd"

    private fun formatter(): SimpleDateFormat =
        SimpleDateFormat(PATTERN, Locale.US).apply {
            isLenient = false // reject 2026-02-30 instead of rolling it to March
            timeZone = TimeZone.getTimeZone("UTC") // no DST gaps when stepping days
        }

    /** Parses [date] strictly; returns null for blank or invalid input. */
    fun parse(date: String): Calendar? {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(date)) return null
        return try {
            val parsed = formatter().parse(date) ?: return null
            Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US).apply { time = parsed }
        } catch (e: ParseException) {
            null
        }
    }

    /**
     * Moves [date] by [offset] days and clamps the result to [today], because no meals
     * can be logged in the future. An unparseable [date] falls back to [today].
     */
    fun step(date: String, offset: Int, today: String): String {
        val start = parse(date) ?: return today
        start.add(Calendar.DAY_OF_YEAR, offset)
        val result = formatter().format(start.time)
        return if (isAfter(result, today)) today else result
    }

    /** True when the "next day" button should be enabled. */
    fun canStepForward(date: String, today: String): Boolean = isAfter(today, date)

    // ISO dates of equal length compare correctly as strings.
    private fun isAfter(a: String, b: String): Boolean = a > b
}
