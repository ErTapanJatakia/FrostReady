package com.frostready.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.SqliteFrostRepository
import java.util.concurrent.Executors

/**
 * Non-exported receiver triggered by internal inexact daily reminder alarms.
 * Always re-queries live SQLite data before posting to prevent stale notifications.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AndroidAlarmScheduler.ACTION_CHECK_REMINDERS) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        Executors.newSingleThreadExecutor().execute {
            val db = FrostDatabase(appContext)
            try {
                val reconciler = ReminderReconciler(
                    repository = SqliteFrostRepository(db),
                    ledgerDao = ReminderLedgerDao(db),
                    preferences = ReminderPreferences(appContext),
                    notificationHelper = NotificationHelper(appContext),
                    alarmScheduler = AndroidAlarmScheduler(appContext)
                )
                reconciler.reconcile(allowNotifyNow = true)
            } finally {
                db.close()
                pendingResult.finish()
            }
        }
    }
}
