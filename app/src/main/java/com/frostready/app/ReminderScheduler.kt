package com.frostready.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

internal data class ReminderTask(val id: Long, val title: String, val dueDate: String, val completed: Boolean)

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
}

/**
 * Reconciles the complete desired alarm set with previously scheduled IDs.
 * This also cancels alarms for records deleted since the previous sync.
 */
internal class LocalReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    init { createNotificationChannel() }

    @Synchronized
    fun sync(tasks: List<ReminderTask>) {
        val previousIds = preferences.getStringSet(SCHEDULED_IDS, emptySet()).orEmpty().toSet()
        val plan = ReminderReconciliation.plan(tasks, previousIds, ZonedDateTime.now())

        plan.cancelIds.forEach { id -> id.toLongOrNull()?.let(::cancel) }
        plan.scheduled.forEach { reminder -> schedule(reminder.task, reminder.triggerAtMillis) }
        preferences.edit().putStringSet(SCHEDULED_IDS, plan.desiredIds).apply()
    }

    private fun schedule(task: ReminderTask, triggerAt: Long) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent(task))
    }

    private fun cancel(id: Long) {
        val intent = Intent(appContext, DueReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            appContext, id.toInt(), intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun pendingIntent(task: ReminderTask): PendingIntent {
        val intent = Intent(appContext, DueReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, task.id.toInt())
            putExtra(EXTRA_TASK_TITLE, task.title)
        }
        return PendingIntent.getBroadcast(
            appContext, task.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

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
        const val EXTRA_TASK_ID = "frostready.extra.TASK_ID"
        const val EXTRA_TASK_TITLE = "frostready.extra.TASK_TITLE"
        private const val PREFERENCES = "frostready_reminders"
        private const val SCHEDULED_IDS = "scheduled_task_ids"
    }
}
