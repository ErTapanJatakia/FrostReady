package com.frostready.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.time.LocalDate

internal class DueReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val taskId = intent.getLongExtra(
            ReminderPendingIntentFactory.EXTRA_TASK_ID,
            intent.getIntExtra(ReminderPendingIntentFactory.LEGACY_EXTRA_TASK_ID, 0).toLong()
        )
        if (taskId <= 0L) return

        val currentTask = try {
            val repository = SqliteFrostRepository(context)
            try {
                repository.task(taskId)
            } finally {
                repository.close()
            }
        } catch (error: Exception) {
            Log.e(TAG, "Unable to verify reminder task before delivery", error)
            return
        }
        val taskTitle = ReminderDeliveryPolicy.notificationTitle(currentTask, taskId, LocalDate.now()) ?: return

        try {
            ensureChannel(context)
            val openApp = ReminderPendingIntentFactory.openApp(context, taskId)
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, LocalReminderScheduler.CHANNEL_ID)
            } else {
                Notification.Builder(context)
            }
            val notification = builder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(context.getString(R.string.reminder_notification_title))
                .setContentText(context.getString(R.string.reminder_notification_body, taskTitle))
                .setAutoCancel(true)
                .setContentIntent(openApp)
                .build()

            // Permission can be revoked between the explicit check above and notify().
            context.getSystemService(NotificationManager::class.java).notify(taskId.toString(), 0, notification)
        } catch (error: SecurityException) {
            // Permission/channel policy can change between checks and delivery.
            Log.w(TAG, "Notification permission or policy prevented reminder delivery", error)
        } catch (error: Exception) {
            // A reminder is best-effort; storage and the rest of the app remain usable.
            Log.e(TAG, "Unable to deliver due reminder", error)
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                LocalReminderScheduler.CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.reminder_channel_description)
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private companion object {
        const val TAG = "FrostReadyReminderDelivery"
    }
}
