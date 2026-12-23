package com.frostready.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderNotificationPolicyTest {
    private val enabled = ReminderNotificationState(
        appNotificationsEnabled = true,
        runtimePermissionGranted = true,
        channelExists = true,
        channelEnabled = true
    )

    @Test fun acceptsFullyEnabledNotificationConfiguration() {
        assertEquals(true, ReminderNotificationPolicy.isAvailable(enabled))
    }

    @Test fun rejectsAppWideNotificationBlock() {
        assertEquals(
            false,
            ReminderNotificationPolicy.isAvailable(enabled.copy(appNotificationsEnabled = false))
        )
    }

    @Test fun rejectsMissingRuntimePermission() {
        assertEquals(
            false,
            ReminderNotificationPolicy.isAvailable(enabled.copy(runtimePermissionGranted = false))
        )
    }

    @Test fun rejectsMissingOrDisabledReminderChannel() {
        assertEquals(false, ReminderNotificationPolicy.isAvailable(enabled.copy(channelExists = false)))
        assertEquals(false, ReminderNotificationPolicy.isAvailable(enabled.copy(channelEnabled = false)))
    }

    @Test fun acceptsPreRuntimePermissionAndPreChannelPlatformStates() {
        assertEquals(
            true,
            ReminderNotificationPolicy.isAvailable(
                ReminderNotificationState(true, true, true, true)
            )
        )
    }
}

class ReminderReconciliationTest {
    @Test fun legacyPendingIntentRequestCodesNeverTruncateLongTaskIds() {
        assertEquals(1, ReminderLegacyPendingIntentPolicy.requestCode(1L))
        assertEquals(Int.MAX_VALUE, ReminderLegacyPendingIntentPolicy.requestCode(Int.MAX_VALUE.toLong()))
        assertEquals(null, ReminderLegacyPendingIntentPolicy.requestCode(Int.MAX_VALUE.toLong() + 1L))
        assertEquals(null, ReminderLegacyPendingIntentPolicy.requestCode(0L))
        assertEquals(null, ReminderLegacyPendingIntentPolicy.requestCode(-1L))
    }

    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 12, 23, 8, 0, 0, 0, zone)

    @Test fun retainsOnlyFutureIncompleteTasksAndCancelsStaleIds() {
        val tasks = listOf(
            ReminderTask(1, "Tomorrow", "2026-12-24", false),
            ReminderTask(2, "Completed", "2026-12-24", true),
            ReminderTask(3, "Overdue", "2026-12-22", false),
            ReminderTask(4, "Invalid date", "not-a-date", false),
            ReminderTask(5, "Due today", "2026-12-23", false)
        )

        val plan = ReminderReconciliation.plan(tasks, setOf("1", "2", "3", "4", "99"), now)

        assertEquals(setOf("1", "5"), plan.desiredIds)
        assertEquals(setOf("2", "3", "4", "99"), plan.cancelIds)
        assertEquals(listOf(1L, 5L), plan.scheduled.map { it.task.id })
    }

    @Test fun failedStaleAlarmCancellationRemainsQueuedForNextSync() {
        val plan = ReminderReconciliation.plan(
            listOf(ReminderTask(1, "Tomorrow", "2026-12-24", false)),
            setOf("1", "2", "3"),
            now
        )

        assertEquals(setOf("2", "3"), plan.cancelIds)
        assertEquals(
            setOf("1", "3"),
            ReminderReconciliation.idsToPersist(plan, setOf("3"))
        )
        assertEquals(
            setOf("1"),
            ReminderReconciliation.idsToPersist(plan, emptySet())
        )
    }

    @Test fun emptyTaskSetCancelsEveryPreviouslyScheduledAlarm() {
        val plan = ReminderReconciliation.plan(emptyList(), setOf("7", "8"), now)
        assertTrue(plan.scheduled.isEmpty())
        assertTrue(plan.desiredIds.isEmpty())
        assertEquals(setOf("7", "8"), plan.cancelIds)
    }

    @Test fun longTaskIdsRemainDistinctWithoutIntTruncation() {
        val firstId = 7L
        val secondId = firstId + (1L shl 32)
        val plan = ReminderReconciliation.plan(
            listOf(
                ReminderTask(firstId, "First", "2026-12-24", false),
                ReminderTask(secondId, "Second", "2026-12-24", false)
            ),
            emptySet(),
            now
        )
        assertEquals(setOf(firstId.toString(), secondId.toString()), plan.desiredIds)
        assertEquals(2, plan.scheduled.size)
    }

    @Test fun invalidCurrentTaskIsCancelledEvenIfItWasNotInStoredIdSet() {
        val plan = ReminderReconciliation.plan(
            listOf(ReminderTask(42, "No date", "", false)), emptySet(), now
        )
        assertEquals(setOf("42"), plan.cancelIds)
    }

    @Test fun blankTitlesAreNotScheduledAndExistingAlarmIsCancelled() {
        val plan = ReminderReconciliation.plan(
            listOf(
                ReminderTask(11, "   ", "2026-12-24", false),
                ReminderTask(12, "Valid task", "2026-12-24", false)
            ),
            setOf("11", "12"),
            now
        )

        assertEquals(setOf("12"), plan.desiredIds)
        assertEquals(setOf("11"), plan.cancelIds)
        assertEquals(listOf(12L), plan.scheduled.map { it.task.id })
    }

    @Test fun nonPositiveTaskIdsAreIgnoredWithoutAbortingOtherReminders() {
        val plan = ReminderReconciliation.plan(
            listOf(
                ReminderTask(0, "Corrupt zero ID", "2026-12-24", false),
                ReminderTask(-1, "Corrupt negative ID", "2026-12-24", false),
                ReminderTask(9, "Valid task", "2026-12-24", false)
            ),
            setOf("0", "-1", "9", "99"),
            now
        )

        assertEquals(setOf("9"), plan.desiredIds)
        assertEquals(setOf("0", "-1", "99"), plan.cancelIds)
        assertEquals(listOf(9L), plan.scheduled.map { it.task.id })
    }
}

class ReminderDeliveryPolicyTest {
    private val today = LocalDate.parse("2026-12-23")

    @Test fun allowsOnlyCurrentIncompleteTaskDueToday() {
        val task = ChecklistTask(7L, "  Check heating  ", "Heating", "2026-12-23", false)
        assertEquals("Check heating", ReminderDeliveryPolicy.notificationTitle(task, 7L, today))
    }

    @Test fun suppressesDeletedCompletedAndMismatchedTasks() {
        val active = ChecklistTask(7L, "Check heating", "Heating", "2026-12-23", false)
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(null, 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(completed = true), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(id = 8L), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active, 0L, today))
    }

    @Test fun suppressesEditedInvalidAndNoLongerDueTasks() {
        val active = ChecklistTask(7L, "Check heating", "Heating", "2026-12-23", false)
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(title = "  "), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(dueDate = "not-a-date"), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(dueDate = null), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(dueDate = "2026-12-24"), 7L, today))
        assertEquals(null, ReminderDeliveryPolicy.notificationTitle(active.copy(dueDate = "2026-12-22"), 7L, today))
    }

    @Test fun rescheduleActionsIncludeBootClockTimezoneAndPackageReplacementOnly() {
        assertEquals(true, ReminderRescheduleActions.shouldHandle("android.intent.action.BOOT_COMPLETED"))
        assertEquals(true, ReminderRescheduleActions.shouldHandle("android.intent.action.TIME_SET"))
        assertEquals(true, ReminderRescheduleActions.shouldHandle("android.intent.action.TIMEZONE_CHANGED"))
        assertEquals(true, ReminderRescheduleActions.shouldHandle("android.intent.action.MY_PACKAGE_REPLACED"))
        assertEquals(false, ReminderRescheduleActions.shouldHandle("android.intent.action.PACKAGE_ADDED"))
        assertEquals(false, ReminderRescheduleActions.shouldHandle(null))
    }
}


class ReminderNavigationPolicyTest {
    @Test fun acceptsOnlyCanonicalPositiveTaskUris() {
        assertEquals(42L, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/42"))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri(null))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("https://example.com/task/42"))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("frostready://reminder/task/42"))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/0"))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/-42"))
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/42/extra"))
    }

    @Test fun rejectsOverflowingTaskIds() {
        assertEquals(null, ReminderNavigationPolicy.taskIdFromUri("frostready://open/task/999999999999999999999999999"))
    }
}
