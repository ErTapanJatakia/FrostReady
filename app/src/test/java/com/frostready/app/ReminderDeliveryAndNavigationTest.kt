package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReminderDeliveryPolicyTest {
    private val today = LocalDate.parse("2026-12-23")

    @Test fun allowsOnlyTheCurrentIncompleteTaskDueToday() {
        val task = ChecklistTask(7L, "Check the boiler", "Heating", "2026-12-23", false)
        assertEquals("Check the boiler", ReminderDeliveryPolicy.notificationTitle(task, 7L, today))
    }

    @Test fun suppressesMissingOrMismatchedTask() {
        assertNull(ReminderDeliveryPolicy.notificationTitle(null, 7L, today))
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(8L, "Other task", "Safety", "2026-12-23", false),
                7L,
                today
            )
        )
    }

    @Test fun suppressesCompletedOverdueAndFutureTasks() {
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "Completed", "Heating", "2026-12-23", true), 7L, today
            )
        )
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "Overdue", "Heating", "2026-12-22", false), 7L, today
            )
        )
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "Future", "Heating", "2026-12-24", false), 7L, today
            )
        )
    }

    @Test fun suppressesInvalidDatesBlankTitlesAndInvalidExpectedIds() {
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "Invalid date", "Heating", "2026-02-30", false), 7L, today
            )
        )
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "  ", "Heating", "2026-12-23", false), 7L, today
            )
        )
        assertNull(
            ReminderDeliveryPolicy.notificationTitle(
                ChecklistTask(7L, "Valid", "Heating", "2026-12-23", false), 0L, today
            )
        )
    }
}

class ReminderNavigationPolicyTest {
    @Test fun acceptsOnlyCanonicalPositiveTaskUris() {
        assertEquals(42L, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/42"))
        assertNull(ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/0"))
        assertNull(ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/-1"))
        assertNull(ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/042"))
    }

    @Test fun rejectsHostileMalformedAndOverflowUris() {
        listOf(
            null,
            "",
            "https://open/task/42",
            "frostready://other/task/42",
            "frostready://open/task/42?next=1",
            "frostready://open/task/42/extra",
            "frostready://open/task/999999999999999999999999999999999999"
        ).forEach { assertNull(ReminderNavigationPolicy.taskIdFromUri(it)) }
    }
}

class ReminderRescheduleActionsTest {
    @Test fun handlesOnlyTheFourSupportedSystemLifecycleBroadcasts() {
        listOf(
            "android.intent.action.BOOT_COMPLETED",
            "android.intent.action.TIME_SET",
            "android.intent.action.TIMEZONE_CHANGED",
            "android.intent.action.MY_PACKAGE_REPLACED"
        ).forEach { assertEquals(true, ReminderRescheduleActions.shouldHandle(it)) }

        listOf(null, "", "android.intent.action.SCREEN_ON", "com.example.UNRELATED").forEach {
            assertEquals(false, ReminderRescheduleActions.shouldHandle(it))
        }
    }
}
