package com.frostready.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Restores local due-date alarms after device restart or a wall-clock/time-zone change. */
internal class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)) return

        val pendingResult = goAsync()
        Thread({
            try {
                val repository = SqliteFrostRepository(context)
                try {
                    LocalReminderScheduler(context).sync(
                        repository.tasks().map {
                            ReminderTask(it.id, it.title, it.dueDate.orEmpty(), it.completed)
                        }
                    )
                } finally {
                    repository.close()
                }
            } catch (error: Exception) {
                // A transient storage/service problem must not crash the process during boot.
                Log.e(TAG, "Unable to restore local reminders", error)
            } finally {
                pendingResult.finish()
            }
        }, "FrostReady-reminder-reschedule").start()
    }

    private companion object {
        const val TAG = "FrostReadyReminders"
    }
}
