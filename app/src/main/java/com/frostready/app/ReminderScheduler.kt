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

internal data class ReminderTask(
    val id: Long,
    val title: String,
    val dueDate: String,
    val completed: Boolean
)

/** Pure date calculation kept separate so reminder timing can be tested without Android. */
internal object ReminderTime {
    const val REMINDER_HOUR = 9

    fun nextTriggerAtMillis(
        dueDate: LocalDate,
        now: ZonedDateTime,
        zone: ZoneId = now.zone
    ): Long? {
        // Completed, overdue and due-today items are deliberately not scheduled.
        if (!dueDate.isAfter(now.toLocalDate())) return null
        val trigger = dueDate.atTime(REMINDER_HOUR, 0).atZone(zone).toInstant().toEpochMilli()
        return trigger.takeIf { it > now.toInstant().toEpochMilli() }
    }
}

/**
 * Schedules one inexact local alarm per dated checklist item.
 * No network, account, exact-alarm permission or background service is required.
 */
internal class LocalReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    init {
        createNotificationChannel()
    }

    fun sync(tasks: List<ReminderTask>) {
        tasks.forEach { task ->
            val pendingIntent = pendingIntent(task)
            val dueDate = runCatching { LocalDate.parse(task.dueDate) }.getOrNull()
            val triggerAt = if (!task.completed && dueDate != null) {
                ReminderTime.nextTriggerAtMillis(dueDate, ZonedDateTime.now())
            } else null

            if (triggerAt == null) {
                alarmManager.cancel(pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        }
    }

    private fun pendingIntent(task: ReminderTask): PendingIntent {
        val intent = Intent(appContext, DueReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, task.id.toInt())
            putExtra(EXTRA_TASK_TITLE, task.title)
        }
        return PendingIntent.getBroadcast(
            appContext,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = appContext.getString(R.string.reminder_channel_description)
            }
            appContext.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "frostready_due_reminders"
        const val EXTRA_TASK_ID = "frostready.extra.TASK_ID"
        const val EXTRA_TASK_TITLE = "frostready.extra.TASK_TITLE"
    }
}
