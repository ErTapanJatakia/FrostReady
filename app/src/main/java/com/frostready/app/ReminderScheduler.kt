package com.frostready.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

internal data class ReminderTask(val id: Long, val title: String, val dueDate: String, val completed: Boolean)

/** Pure notification availability policy; Android APIs are translated into this state by the Activity. */
internal data class ReminderNotificationState(
    val appNotificationsEnabled: Boolean,
    val runtimePermissionGranted: Boolean,
    val channelExists: Boolean,
    val channelEnabled: Boolean
)

internal object ReminderNotificationPolicy {
    fun isAvailable(state: ReminderNotificationState): Boolean =
        state.appNotificationsEnabled &&
            state.runtimePermissionGranted &&
            state.channelExists &&
            state.channelEnabled
}

/** Pure date calculation: a due-today task is reminded only if 09:00 has not passed. */
internal object ReminderTime {
    const val REMINDER_HOUR = 9

    fun nextTriggerAtMillis(dueDate: LocalDate, now: ZonedDateTime, zone: ZoneId = now.zone): Long? {
        if (dueDate.isBefore(now.toLocalDate())) return null
        val trigger = dueDate.atTime(REMINDER_HOUR, 0).atZone(zone).toInstant().toEpochMilli()
        return trigger.takeIf { it > now.toInstant().toEpochMilli() }
    }
}

internal data class PlannedReminder(val task: ReminderTask, val triggerAtMillis: Long)

internal data class ReminderSyncPlan(
    val scheduled: List<PlannedReminder>,
    val desiredIds: Set<String>,
    val cancelIds: Set<String>
)

/** Pure reconciliation logic, independently testable without Android services. */
internal object ReminderReconciliation {
    fun plan(
        tasks: List<ReminderTask>,
        previouslyScheduledIds: Set<String>,
        now: ZonedDateTime
    ): ReminderSyncPlan {
        val scheduled = mutableListOf<PlannedReminder>()
        val desiredIds = mutableSetOf<String>()
        val invalidOrInactiveIds = mutableSetOf<String>()

        tasks.forEach { task ->
            // SQLite AUTOINCREMENT IDs are positive. Treat malformed repository
            // input as inactive rather than allowing an invalid PendingIntent ID
            // to abort reconciliation for every other task.
            if (task.id <= 0L) {
                invalidOrInactiveIds.add(task.id.toString())
                return@forEach
            }

            // A blank title cannot produce a useful notification. Treat corrupt
            // persisted input as inactive so it cannot leave a silent alarm behind.
            if (task.title.isBlank()) {
                invalidOrInactiveIds.add(task.id.toString())
                return@forEach
            }

            val dueDate = runCatching { LocalDate.parse(task.dueDate) }.getOrNull()
            val triggerAt = if (!task.completed && dueDate != null) {
                ReminderTime.nextTriggerAtMillis(dueDate, now)
            } else null
            if (triggerAt == null) {
                invalidOrInactiveIds.add(task.id.toString())
            } else {
                scheduled.add(PlannedReminder(task, triggerAt))
                desiredIds.add(task.id.toString())
            }
        }

        return ReminderSyncPlan(
            scheduled = scheduled,
            desiredIds = desiredIds,
            cancelIds = (previouslyScheduledIds - desiredIds) + invalidOrInactiveIds
        )
    }

    /** Retain stale IDs whose cancellation failed so a later sync retries them. */
    fun idsToPersist(plan: ReminderSyncPlan, failedCancellationIds: Set<String>): Set<String> =
        plan.desiredIds + failedCancellationIds
}

/**
 * Reconciles the complete desired alarm set with previously scheduled IDs.
 * This also cancels alarms for records deleted since the previous sync.
 */
internal class LocalReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    init {
        runCatching { createNotificationChannel() }
            .onFailure { Log.w(TAG, "Unable to create reminder notification channel", it) }
    }

    fun sync(tasks: List<ReminderTask>) {
        synchronized(PROCESS_SYNC_LOCK) {
            // Activity and lifecycle receivers can each own a scheduler instance.
            // A process-wide lock prevents their read/plan/cancel/schedule/write
            // sequences from interleaving and persisting an obsolete alarm set.
            val previousIds = preferences.getStringSet(SCHEDULED_IDS, emptySet()).orEmpty().toSet()
            val plan = ReminderReconciliation.plan(tasks, previousIds, ZonedDateTime.now())

            val failedCancellationIds = mutableSetOf<String>()
            plan.cancelIds.forEach { id ->
                val numericId = id.toLongOrNull() ?: return@forEach
                try {
                    cancel(numericId)
                } catch (error: Exception) {
                    // Keep failed cancellations in bookkeeping. Otherwise a deleted
                    // task disappears from the next plan and its stale alarm would
                    // never be retried.
                    failedCancellationIds.add(id)
                    Log.w(TAG, "Unable to cancel stale reminder for task $numericId", error)
                }
            }
            plan.scheduled.forEach { reminder ->
                // AlarmManager is an OS boundary. A transient service/permission
                // failure must not crash Activity rendering or prevent other tasks
                // from being reconciled. Every sync retries the complete desired set.
                try {
                    schedule(reminder.task, reminder.triggerAtMillis)
                } catch (error: Exception) {
                    Log.w(TAG, "Unable to schedule reminder for task ${reminder.task.id}", error)
                }
            }

            // Keep failed stale IDs until a later cancellation succeeds. Scheduling
            // is retried on every sync because every desired task is re-submitted.
            val idsToPersist = ReminderReconciliation.idsToPersist(plan, failedCancellationIds)
            if (!preferences.edit().putStringSet(SCHEDULED_IDS, idsToPersist).commit()) {
                Log.w(TAG, "Unable to persist scheduled reminder IDs; a later sync will reconcile again")
            }
        }
    }

    private fun schedule(task: ReminderTask, triggerAt: Long) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent(task))
    }

    private fun cancel(id: Long) {
        // Invalid IDs cannot have a current URI-keyed PendingIntent. They are
        // removed from persisted bookkeeping without constructing an invalid intent.
        if (id <= 0L) return
        // Cancel the URI-keyed alarm used by current builds.
        ReminderPendingIntentFactory.alarm(appContext, id, "", PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
        // Also remove the pre-URI request-code identity created by earlier V1 builds.
        // Legacy request codes are Ints; do not truncate newer Long database IDs.
        ReminderLegacyPendingIntentPolicy.requestCode(id)?.let { requestCode ->
            val legacy = PendingIntent.getBroadcast(
                appContext, requestCode, Intent(appContext, DueReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (legacy != null) {
                alarmManager.cancel(legacy)
                legacy.cancel()
            }
        }
    }

    private fun pendingIntent(task: ReminderTask): PendingIntent =
        ReminderPendingIntentFactory.alarm(appContext, task.id, task.title, PendingIntent.FLAG_UPDATE_CURRENT)

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, appContext.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = appContext.getString(R.string.reminder_channel_description)
            }
            appContext.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "frostready_due_reminders"
        const val EXTRA_TASK_ID = ReminderPendingIntentFactory.EXTRA_TASK_ID
        const val EXTRA_TASK_TITLE = ReminderPendingIntentFactory.EXTRA_TASK_TITLE
        private const val PREFERENCES = "frostready_reminders"
        private const val TAG = "FrostReadyReminderScheduler"
        private val PROCESS_SYNC_LOCK = Any()
        private const val SCHEDULED_IDS = "scheduled_task_ids"
    }
}


/**
 * URI-keyed identities avoid truncating SQLite Long IDs into PendingIntent's
 * 32-bit requestCode. Distinct records therefore retain distinct alarms even
 * when their low 32 bits happen to match.
 */
/** Legacy PendingIntent request codes were 32-bit; never truncate a newer Long task ID. */
internal object ReminderLegacyPendingIntentPolicy {
    fun requestCode(taskId: Long): Int? =
        taskId.takeIf { it in 1L..Int.MAX_VALUE.toLong() }?.toInt()
}

internal object ReminderPendingIntentFactory {
    const val EXTRA_TASK_ID = "frostready.extra.TASK_ID_LONG"
    const val LEGACY_EXTRA_TASK_ID = "frostready.extra.TASK_ID"
    const val EXTRA_TASK_TITLE = "frostready.extra.TASK_TITLE"

    fun alarm(context: Context, taskId: Long, title: String, flags: Int): PendingIntent {
        require(taskId > 0) { "Task ID must be positive" }
        val appContext = context.applicationContext
        val intent = Intent(appContext, DueReminderReceiver::class.java).apply {
            data = Uri.parse("frostready://reminder/task/$taskId")
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, title)
        }
        return PendingIntent.getBroadcast(
            appContext, 0, intent, flags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun openApp(context: Context, taskId: Long): PendingIntent {
        require(taskId > 0) { "Task ID must be positive" }
        val appContext = context.applicationContext
        val intent = Intent(appContext, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            data = Uri.parse("frostready://open/task/$taskId")
        }
        return PendingIntent.getActivity(
            appContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/** Filters lifecycle broadcasts that invalidate Android's in-memory alarm registrations. */
internal object ReminderRescheduleActions {
    private val supported = setOf(
        "android.intent.action.BOOT_COMPLETED",
        "android.intent.action.TIME_SET",
        "android.intent.action.TIMEZONE_CHANGED",
        "android.intent.action.MY_PACKAGE_REPLACED"
    )

    fun shouldHandle(action: String?): Boolean = action in supported
}

/** Suppresses stale alarms after a task is edited, completed, deleted or becomes overdue. */
internal object ReminderDeliveryPolicy {
    fun notificationTitle(task: ChecklistTask?, expectedTaskId: Long, today: LocalDate): String? {
        if (expectedTaskId <= 0L || task == null || task.id != expectedTaskId || task.completed) return null
        val title = task.title.trim()
        if (title.isEmpty()) return null
        val dueDate = task.dueDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
        if (dueDate != today) return null
        return title
    }
}


/** Parses only the app's canonical reminder-open URI; malformed or hostile IDs are ignored. */
internal object ReminderNavigationPolicy {
    private val taskUri = Regex("^frostready://open/task/([1-9][0-9]*)$")

    fun taskIdFromUri(uri: String?): Long? {
        val match = taskUri.matchEntire(uri.orEmpty()) ?: return null
        return match.groupValues[1].toLongOrNull()?.takeIf { it > 0L }
    }
}
