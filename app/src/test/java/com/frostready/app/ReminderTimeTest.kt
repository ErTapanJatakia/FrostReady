package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTimeTest {
    private val zone = ZoneId.of("Asia/Kolkata")

    @Test fun schedulesFutureDueDateAtNineLocalTime() {
        val now = ZonedDateTime.of(2026, 12, 23, 8, 0, 0, 0, zone)
        val expected = ZonedDateTime.of(2026, 12, 24, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-24"), now, zone))
    }

    @Test fun schedulesDueTodayWhenNineAmIsStillAhead() {
        val now = ZonedDateTime.of(2026, 12, 23, 8, 0, 0, 0, zone)
        val expected = ZonedDateTime.of(2026, 12, 23, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-23"), now, zone))
    }

    @Test fun doesNotScheduleDueTodayAfterNineAm() {
        val now = ZonedDateTime.of(2026, 12, 23, 9, 0, 1, 0, zone)
        assertNull(ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-23"), now, zone))
    }

    @Test fun doesNotScheduleDueTodayAtTheExactNineAmBoundary() {
        val now = ZonedDateTime.of(2026, 12, 23, 9, 0, 0, 0, zone)
        assertNull(ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-23"), now, zone))
    }

    @Test fun doesNotScheduleOverdueItems() {
        val now = ZonedDateTime.of(2026, 12, 23, 8, 0, 0, 0, zone)
        assertNull(ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-22"), now, zone))
    }

    @Test fun keepsNineAmWallClockTimeAcrossSpringDstTransition() {
        val dstZone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(2027, 3, 13, 12, 0, 0, 0, dstZone)
        val dueDate = LocalDate.parse("2027-03-14")
        val expected = dueDate.atTime(9, 0).atZone(dstZone).toInstant().toEpochMilli()
        assertEquals(expected, ReminderTime.nextTriggerAtMillis(dueDate, now, dstZone))
    }

    @Test fun keepsNineAmWallClockTimeAcrossAutumnDstTransition() {
        val dstZone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(2027, 11, 6, 12, 0, 0, 0, dstZone)
        val dueDate = LocalDate.parse("2027-11-07")
        val expected = dueDate.atTime(9, 0).atZone(dstZone).toInstant().toEpochMilli()
        assertEquals(expected, ReminderTime.nextTriggerAtMillis(dueDate, now, dstZone))
    }

    @Test fun respectsTheSelectedTimezone() {
        val utc = ZoneId.of("UTC")
        val now = ZonedDateTime.of(2026, 12, 23, 10, 0, 0, 0, utc)
        val expected = ZonedDateTime.of(2026, 12, 24, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        assertEquals(expected, ReminderTime.nextTriggerAtMillis(LocalDate.parse("2026-12-24"), now, utc))
    }
}
