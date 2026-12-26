package com.frostready.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.SqliteFrostRepository
import java.util.concurrent.Executors

/**
 * Reconciles offline reminders after reboot, date/time/timezone shifts, or app updates.
 * Strictly validates intent action against an explicit allowlist.
 */
class ReminderBootAndTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in ALLOWED_ACTIONS) return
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
                // Re-plan schedule cleanly; avoid spammy bursts on timezone/clock tweaks
                val allowNotify = action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_DATE_CHANGED
                reconciler.reconcile(allowNotifyNow = allowNotify)
            } finally {
                db.close()
                pendingResult.finish()
            }
        }
    }

    companion object {
        val ALLOWED_ACTIONS: Set<String> = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}
