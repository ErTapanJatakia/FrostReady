package com.frostready.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.FrostRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

interface AlarmScheduler {
    fun scheduleDailyCheck(triggerAtEpochMs: Long)
    fun cancelDailyCheck()
}

/**
 * Play-policy-compliant offline scheduler using windowed/inexact alarms.
 * Does NOT request SCHEDULE_EXACT_ALARM or USE_EXACT_ALARM.
 */
class AndroidAlarmScheduler(context: Context) : AlarmScheduler {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    override fun scheduleDailyCheck(triggerAtEpochMs: Long) {
        val am = alarmManager ?: return
        val pending = createPendingIntent() ?: return
        try {
            // 30-minute flexible window conserves battery and requires zero exact-alarm permissions
            am.setWindow(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, WINDOW_LENGTH_MS, pending)
        } catch (_: Throwable) {
            try {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pending)
            } catch (_: Throwable) {
                // Gracefully degrade when restricted by OS battery policy
            }
        }
    }

    override fun cancelDailyCheck() {
        val am = alarmManager ?: return
        val pending = createPendingIntent() ?: return
        try {
            am.cancel(pending)
        } catch (_: Throwable) {
            // Safe no-op
        }
    }

    private fun createPendingIntent(): PendingIntent? = try {
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            action = ACTION_CHECK_REMINDERS
        }
        PendingIntent.getBroadcast(
            appContext,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    } catch (_: Throwable) {
        null
    }

    companion object {
        const val ACTION_CHECK_REMINDERS = "com.frostready.app.action.CHECK_REMINDERS"
        private const val ALARM_REQUEST_CODE = 7101
        private const val WINDOW_LENGTH_MS = 30L * 60L * 1000L
    }
}

class ReminderLedgerDao(private val database: FrostDatabase) {

    fun loadAll(): Map<String, ReminderStateEntry> {
        val result = mutableMapOf<String, ReminderStateEntry>()
        database.readableDatabase.rawQuery(
            """
            SELECT reminder_key, entity_type, entity_id, scheduled_trigger_ms,
                   last_notified_date, last_notified_at, cancelled
            FROM reminder_state
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                val key = c.getString(0) ?: continue
                result[key] = ReminderStateEntry(
                    reminderKey = key,
                    entityType = c.getString(1).orEmpty(),
                    entityId = c.getLong(2),
                    scheduledTriggerMs = c.getLong(3),
                    lastNotifiedDate = c.getString(4)?.takeIf { it.isNotBlank() },
                    lastNotifiedAt = if (c.isNull(5)) null else c.getLong(5),
                    cancelled = c.getInt(6) == 1
                )
            }
        }
        return result
    }

    fun applyReconciliation(
        activeItems: List<ReminderItem>,
        notifiedKeys: Set<String>,
        staleKeys: List<String>,
        nextTriggerMs: Long?,
        todayIso: String,
        nowEpochMs: Long
    ) {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            // Remove cancelled/stale keys from ledger so DB stays clean
            for (staleKey in staleKeys) {
                db.delete("reminder_state", "reminder_key=?", arrayOf(staleKey))
            }
            val existing = loadAllInTransaction(db)
            for (item in activeItems) {
                val prior = existing[item.reminderKey]
                val notifiedNow = item.reminderKey in notifiedKeys
                val values = ContentValues().apply {
                    put("reminder_key", item.reminderKey)
                    put("entity_type", item.targetType.storageKey)
                    put("entity_id", item.entityId)
                    put("scheduled_trigger_ms", nextTriggerMs ?: 0L)
                    if (notifiedNow) {
                        put("last_notified_date", todayIso)
                        put("last_notified_at", nowEpochMs)
                    } else if (prior?.lastNotifiedDate != null) {
                        put("last_notified_date", prior.lastNotifiedDate)
                        if (prior.lastNotifiedAt != null) put("last_notified_at", prior.lastNotifiedAt)
                    }
                    put("cancelled", 0)
                }
                db.insertWithOnConflict("reminder_state", null, values, SQLiteDatabaseConflictReplace)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun loadAllInTransaction(db: android.database.sqlite.SQLiteDatabase): Map<String, ReminderStateEntry> {
        val result = mutableMapOf<String, ReminderStateEntry>()
        db.rawQuery(
            "SELECT reminder_key, entity_type, entity_id, scheduled_trigger_ms, last_notified_date, last_notified_at, cancelled FROM reminder_state",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val key = c.getString(0) ?: continue
                result[key] = ReminderStateEntry(
                    reminderKey = key,
                    entityType = c.getString(1).orEmpty(),
                    entityId = c.getLong(2),
                    scheduledTriggerMs = c.getLong(3),
                    lastNotifiedDate = c.getString(4)?.takeIf { it.isNotBlank() },
                    lastNotifiedAt = if (c.isNull(5)) null else c.getLong(5),
                    cancelled = c.getInt(6) == 1
                )
            }
        }
        return result
    }

    companion object {
        private const val SQLiteDatabaseConflictReplace = android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
    }
}

/**
 * Coordinates reminder reconciliation against live SQLite state.
 * Call after startup, CRUD mutations, permission changes, reboot, time/timezone/date changes, and app updates.
 */
class ReminderReconciler(
    private val repository: FrostRepository,
    private val ledgerDao: ReminderLedgerDao,
    private val preferences: ReminderPreferences,
    private val notificationHelper: NotificationHelper,
    private val alarmScheduler: AlarmScheduler,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    private val lock = Any()

    fun reconcile(allowNotifyNow: Boolean): ReconciliationSummary = synchronized(lock) {
        return try {
            val settings = preferences.load()
            val nowMs = clock.millis()
            val zone = clock.zone ?: ZoneId.systemDefault()
            val todayIso = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMs), zone)
                .toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE)

            val ledger = ledgerDao.loadAll()
            val tasks = repository.getTasks()
            val maintenance = repository.getMaintenance()
            val supplies = repository.getSupplies()

            val plan = ReminderPlanner.plan(
                tasks = tasks,
                maintenance = maintenance,
                supplies = supplies,
                ledger = ledger,
                settings = settings,
                nowEpochMs = nowMs,
                zoneId = zone,
                allowNotifyNow = allowNotifyNow
            )

            // Always cancel stale notifications (completed, deleted, date shifted, disabled)
            plan.staleKeysToCancel.forEach { key -> notificationHelper.cancelByKey(key) }
            if (plan.activeItems.isEmpty() || !settings.enabled) {
                notificationHelper.cancelSummary()
            }

            // Reconcile alarm schedule
            val nextTrigger = plan.nextTriggerEpochMs
            if (settings.enabled && nextTrigger != null) {
                alarmScheduler.scheduleDailyCheck(nextTrigger)
            } else {
                alarmScheduler.cancelDailyCheck()
            }

            // Post notifications only if permitted & allowed
            val permitted = notificationHelper.areNotificationsAllowed()
            val notifiedKeys = mutableSetOf<String>()
            var notifiedCount = 0
            var notifyFailed = false
            if (allowNotifyNow && settings.enabled && permitted && plan.itemsToNotifyNow.isNotEmpty()) {
                val pending = plan.itemsToNotifyNow
                if (pending.size <= MAX_INDIVIDUAL_NOTIFICATIONS) {
                    for (item in pending) {
                        val posted = try {
                            notificationHelper.notifyItem(item)
                        } catch (_: Throwable) {
                            notifyFailed = true
                            false
                        }
                        if (posted) {
                            notifiedKeys.add(item.reminderKey)
                            notifiedCount++
                        }
                    }
                    try {
                        notificationHelper.cancelSummary()
                    } catch (_: Throwable) {
                        notifyFailed = true
                    }
                } else {
                    val primaryTab = pending.first().targetType.navTabKey
                    val posted = try {
                        notificationHelper.notifySummary(pending.size, primaryTab)
                    } catch (_: Throwable) {
                        notifyFailed = true
                        false
                    }
                    if (posted) {
                        notifiedKeys.addAll(pending.map { it.reminderKey })
                        notifiedCount = pending.size
                    }
                }
            }

            ledgerDao.applyReconciliation(
                activeItems = plan.activeItems,
                notifiedKeys = notifiedKeys,
                staleKeys = plan.staleKeysToCancel,
                nextTriggerMs = nextTrigger,
                todayIso = todayIso,
                nowEpochMs = nowMs
            )

            ReconciliationSummary(
                activeItemCount = plan.activeItems.size,
                notifiedCount = notifiedCount,
                cancelledCount = plan.staleKeysToCancel.size,
                nextTriggerEpochMs = nextTrigger,
                notificationsPermitted = permitted,
                errorOccurred = notifyFailed
            )
        } catch (_: Throwable) {
            ReconciliationSummary(
                activeItemCount = 0,
                notifiedCount = 0,
                cancelledCount = 0,
                nextTriggerEpochMs = null,
                notificationsPermitted = notificationHelper.areNotificationsAllowed(),
                errorOccurred = true
            )
        }
    }

    companion object {
        const val MAX_INDIVIDUAL_NOTIFICATIONS = 3
    }
}
