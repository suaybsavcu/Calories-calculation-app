package com.example

import com.example.util.LoggingStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoggingStreakTest {

    @Test
    fun noLoggedDays_hasZeroStreaks() {
        val s = LoggingStreak.summarize(emptyList(), "2027-01-01")
        assertEquals(0, s.currentStreak)
        assertEquals(0, s.longestStreak)
        assertFalse(s.loggedToday)
    }

    @Test
    fun streakEndingToday_crossesYearBoundary() {
        val s = LoggingStreak.summarize(listOf("2026-12-30", "2026-12-31", "2027-01-01"), "2027-01-01")
        assertEquals(3, s.currentStreak)
        assertEquals(3, s.longestStreak)
        assertTrue(s.loggedToday)
    }

    @Test
    fun todayNotLoggedYet_keepsYesterdaysStreak() {
        val s = LoggingStreak.summarize(listOf("2026-02-27", "2026-02-28"), "2026-03-01")
        assertEquals(2, s.currentStreak)
        assertFalse(s.loggedToday)
    }

    @Test
    fun gapBeforeYesterday_resetsCurrentButKeepsLongest() {
        val dates = listOf("2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04", "2026-12-20")
        val s = LoggingStreak.summarize(dates, "2026-12-31")
        assertEquals(0, s.currentStreak)
        assertEquals(4, s.longestStreak)
    }

    @Test
    fun duplicatesInvalidAndFutureDates_areIgnored() {
        val dates = listOf("2026-12-30", "2026-12-30", "2026-12-31", "2026-02-30", "", "2027-01-05")
        val s = LoggingStreak.summarize(dates, "2026-12-31")
        assertEquals(2, s.currentStreak)
        assertEquals(2, s.longestStreak)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidToday_isRejected() {
        LoggingStreak.summarize(listOf("2026-12-31"), "31.12.2026")
    }
}
