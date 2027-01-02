package com.frostready.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.MaintenanceDraft
import com.frostready.app.data.repository.SqliteFrostRepository
import com.frostready.app.data.repository.SupplyDraft
import com.frostready.app.data.repository.TaskDraft
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.reminders.AlarmScheduler
import com.frostready.app.reminders.NotificationHelper
import com.frostready.app.reminders.ReminderBootAndTimeReceiver
import com.frostready.app.reminders.ReminderItem
import com.frostready.app.reminders.ReminderKind
import com.frostready.app.reminders.ReminderLedgerDao
import com.frostready.app.reminders.ReminderPlanner
import com.frostready.app.reminders.ReminderPreferences
import com.frostready.app.reminders.ReminderReconciler
import com.frostready.app.reminders.ReminderSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReminderAndSecurityTest {

    private class FakeAlarmScheduler : AlarmScheduler {
        var lastTriggerMs: Long? = null
        var cancelCalls: Int = 0
        override fun scheduleDailyCheck(triggerAtEpochMs: Long) { lastTriggerMs = triggerAtEpochMs }
        override fun cancelDailyCheck() { cancelCalls++; lastTriggerMs = null }
    }

    private class FakeNotificationHelper(
        context: Context,
        var permitted: Boolean = true,
        var throwOnNotify: Boolean = false
    ) : NotificationHelper(context) {
        val notifiedItems = mutableListOf<ReminderItem>()
        val summaryCounts = mutableListOf<Int>()
        val cancelledKeys = mutableListOf<String>()
        var cancelledSummaryCount = 0

        override fun hasRuntimePermission(): Boolean = permitted
        override fun areNotificationsAllowed(): Boolean = permitted
        override fun notifyItem(item: ReminderItem): Boolean {
            if (throwOnNotify) throw RuntimeException("Simulated notification service failure")
            if (!permitted) return false
            notifiedItems.add(item)
            return true
        }
        override fun notifySummary(count: Int, primaryTabKey: String): Boolean {
            if (throwOnNotify) throw RuntimeException("Simulated notification failure")
            if (!permitted) return false
            summaryCounts.add(count)
            return true
        }
        override fun cancelByKey(reminderKey: String) { cancelledKeys.add(reminderKey) }
        override fun cancelSummary() { cancelledSummaryCount++ }
    }

    @Test
    fun v2ToV3MigrationPreservesExistingRecordsAndAddsReminderStateTable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "v2_to_v3_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Build V2 schema directly
        val v2 = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v2.version = 2
        v2.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, due TEXT, done INTEGER NOT NULL DEFAULT 0, description TEXT NOT NULL DEFAULT '', subcategory TEXT NOT NULL DEFAULT '', priority TEXT NOT NULL DEFAULT 'medium', notes TEXT NOT NULL DEFAULT '', seed_key TEXT, linked_supply_id INTEGER, linked_maintenance_id INTEGER, created_at INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL DEFAULT 0)")
        v2.execSQL("CREATE TABLE supplies(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, quantity TEXT NOT NULL, quantity_value REAL NOT NULL DEFAULT 0.0, unit TEXT NOT NULL DEFAULT 'pcs', min_quantity REAL NOT NULL DEFAULT 0.0, category TEXT NOT NULL DEFAULT 'Supplies', expiry_date TEXT, notes TEXT NOT NULL DEFAULT '', created_at INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL DEFAULT 0)")
        v2.execSQL("CREATE TABLE maintenance(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, date TEXT, notes TEXT, category TEXT NOT NULL DEFAULT 'custom', due_date TEXT, completed_date TEXT, done INTEGER NOT NULL DEFAULT 0, recurrence_days INTEGER, seed_key TEXT, created_at INTEGER NOT NULL DEFAULT 0, updated_at INTEGER NOT NULL DEFAULT 0)")
        v2.execSQL("CREATE TABLE activity_log(id INTEGER PRIMARY KEY AUTOINCREMENT, entity_type TEXT NOT NULL, entity_id INTEGER, action TEXT NOT NULL, summary TEXT NOT NULL, timestamp INTEGER NOT NULL)")
        v2.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT NOT NULL)")
        v2.insert("meta", null, ContentValues().apply { put("key", "starter_pack_v2_seeded"); put("value", "1") })
        v2.insert("tasks", null, ContentValues().apply {
            put("title", "User V2 task")
            put("category", "Heating")
            put("due", "2026-12-20")
            put("done", 0)
        })
        v2.insert("activity_log", null, ContentValues().apply {
            put("entity_type", "task")
            put("action", "created")
            put("summary", "User V2 task")
            put("timestamp", 123456L)
        })
        v2.close()

        val v3 = FrostDatabase(context, dbName = dbName)
        val repo = SqliteFrostRepository(v3)
        try {
            assertTrue(v3.quickCheckOk())
            val tasks = repo.getTasks()
            assertEquals(1, tasks.size) // meta flag prevented re-seeding
            assertEquals("User V2 task", tasks[0].title)
            assertEquals(1, repo.getRecentActivity(5).size)
            assertTrue(ReminderLedgerDao(v3).loadAll().isEmpty())
        } finally {
            v3.close()
            dbFile.delete()
        }
    }

    @Test
    fun malformedDatabaseRowsDoNotCrashRepositoryOrDashboard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "corrupt_row_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        val db = FrostDatabase(context, dbName = dbName)
        val repo = SqliteFrostRepository(db)
        try {
            // Insert rows with bad dates, negative quantity, invalid enums directly in SQLite
            db.writableDatabase.insert("tasks", null, ContentValues().apply {
                put("title", "Malformed task")
                put("category", "BAD_CATEGORY")
                put("priority", "EXTREME")
                put("due", "99-99-99")
                put("done", 0)
            })
            db.writableDatabase.insert("supplies", null, ContentValues().apply {
                put("title", "Odd supply")
                put("quantity", "-5")
                put("quantity_value", -5.0)
                put("min_quantity", -1.0)
                put("unit", "INVALID")
                put("expiry_date", "not-a-date")
            })
            val snap = repo.getDashboardSnapshot()
            assertTrue(snap.totalTasks >= 1)
            val oddSupply = repo.getSupplies().first { it.title == "Odd supply" }
            assertEquals(0.0, oddSupply.quantityValue, 0.0001)
            assertEquals(0.0, oddSupply.minQuantity, 0.0001)
            assertNull(oddSupply.expiryDate)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun reconcilerSuppressesDuplicatesCancelsStaleAndRespectsPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "reconcile_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
        val db = FrostDatabase(context, clock = clock, dbName = dbName)
        val repo = SqliteFrostRepository(db, clock = clock)
        val prefs = ReminderPreferences(context)
        prefs.setEnabled(true)
        prefs.setTiming(upcomingDaysBefore = 3, expiryDaysBefore = 14, hour = 9, minute = 0)

        val alarm = FakeAlarmScheduler()
        val notif = FakeNotificationHelper(context, permitted = true)
        val reconciler = ReminderReconciler(repo, ReminderLedgerDao(db), prefs, notif, alarm, clock)

        try {
            val taskId = (repo.saveTask(
                TaskDraft(
                    title = "Bleed radiators",
                    category = ReadinessCategory.HEATING,
                    priority = TaskPriority.HIGH,
                    dueDate = "2026-12-14" // overdue
                )
            ) as AppResult.Success).value.id

            val maintId = (repo.saveMaintenance(
                MaintenanceDraft(
                    title = "Check flue pipe",
                    category = MaintenanceCategory.HEATING,
                    dueDate = "2026-12-15" // due today
                )
            ) as AppResult.Success).value.id

            val supplyId = (repo.saveSupply(
                SupplyDraft(
                    title = "Batteries AA",
                    quantityRaw = "4",
                    unit = SupplyUnit.PCS,
                    expiryDate = "2026-12-20" // expiring soon
                )
            ) as AppResult.Success).value.id

            // Same-day and expired supplies must also stay out of the reminder ledger.
            repo.saveSupply(
                SupplyDraft(
                    title = "Same-day filter",
                    quantityRaw = "1",
                    unit = SupplyUnit.PCS,
                    expiryDate = "2026-12-15"
                )
            )
            repo.saveSupply(
                SupplyDraft(
                    title = "Expired filter",
                    quantityRaw = "1",
                    unit = SupplyUnit.PCS,
                    expiryDate = "2026-12-14"
                )
            )

            // Future-only policy: overdue task and same-day maintenance are excluded.
            val futureTaskId = (repo.saveTask(
                TaskDraft(
                    title = "Insulate attic hatch",
                    category = ReadinessCategory.HOME_PREP,
                    priority = TaskPriority.MEDIUM,
                    dueDate = "2026-12-16"
                )
            ) as AppResult.Success).value.id

            // Run 1: only the future task and future-expiry supply are notified.
            val run1 = reconciler.reconcile(allowNotifyNow = true)
            assertFalse(run1.errorOccurred)
            assertEquals(2, run1.activeItemCount)
            assertEquals(2, run1.notifiedCount)
            assertTrue(notif.notifiedItems.all { it.kind == ReminderKind.UPCOMING || it.kind == ReminderKind.EXPIRING_SOON })
            assertNotNull(alarm.lastTriggerMs)
            assertTrue(alarm.lastTriggerMs!! > clock.millis())

            // Run 2 same day: zero duplicate notifications!
            notif.notifiedItems.clear()
            val run2 = reconciler.reconcile(allowNotifyNow = true)
            assertEquals(0, run2.notifiedCount)
            assertTrue(notif.notifiedItems.isEmpty())

            // Complete task & delete maintenance & change supply expiry far ahead -> all 3 become stale & cancelled
            repo.setTaskDone(taskId, true)
            repo.setTaskDone(futureTaskId, true)
            repo.deleteMaintenance(maintId)
            repo.saveSupply(
                SupplyDraft(
                    title = "Batteries AA",
                    quantityRaw = "4",
                    unit = SupplyUnit.PCS,
                    expiryDate = "2028-01-01"
                ),
                editingId = supplyId
            )

            val run3 = reconciler.reconcile(allowNotifyNow = true)
            assertEquals(0, run3.activeItemCount)
            assertEquals(2, run3.cancelledCount)
            assertEquals(2, notif.cancelledKeys.size)

            // Re-add a future-dated task with denied permission: it must not notify without permission.
            repo.saveTask(TaskDraft(title = "Test alarm", category = ReadinessCategory.SAFETY, dueDate = "2026-12-16"))
            notif.permitted = false
            notif.notifiedItems.clear()
            val run4 = reconciler.reconcile(allowNotifyNow = true)
            assertFalse(run4.notificationsPermitted)
            assertEquals(1, run4.activeItemCount)
            assertEquals(0, run4.notifiedCount)

            // Disable reminders globally -> cancels scheduled alarms
            prefs.setEnabled(false)
            val run5 = reconciler.reconcile(allowNotifyNow = true)
            assertNull(run5.nextTriggerEpochMs)
            assertTrue(alarm.cancelCalls >= 1)
        } finally {
            prefs.setEnabled(true)
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun summaryNotificationUsedWhenMoreThanThreeItemsNeedAttention() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "summary_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
        val db = FrostDatabase(context, clock = clock, dbName = dbName)
        val repo = SqliteFrostRepository(db, clock = clock)
        val prefs = ReminderPreferences(context)
        prefs.setEnabled(true)
        val alarm = FakeAlarmScheduler()
        val notif = FakeNotificationHelper(context, permitted = true)
        val reconciler = ReminderReconciler(repo, ReminderLedgerDao(db), prefs, notif, alarm, clock)

        try {
            for (i in 1..5) {
                repo.saveTask(TaskDraft(title = "Urgent item $i", category = ReadinessCategory.SAFETY, dueDate = "2026-12-16"))
            }
            val result = reconciler.reconcile(allowNotifyNow = true)
            assertEquals(5, result.activeItemCount)
            assertEquals(listOf(5), notif.summaryCounts)
            assertTrue(notif.notifiedItems.isEmpty())
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun nextTriggerAlwaysMovesForwardAcrossTimezones() {
        val settings = ReminderSettings(enabled = true, dailyCheckHour = 9, dailyCheckMinute = 0)
        val utcNow = Instant.parse("2026-12-15T07:00:00Z").toEpochMilli()
        val moscowNext = ReminderPlanner.computeNextTriggerMillis(utcNow, settings, ZoneId.of("Europe/Moscow")) // 10:00 MSK -> next day 09:00 MSK
        val indiaNext = ReminderPlanner.computeNextTriggerMillis(utcNow, settings, ZoneId.of("Asia/Kolkata")) // 12:30 IST -> next day 09:00 IST
        val londonNext = ReminderPlanner.computeNextTriggerMillis(utcNow, settings, ZoneId.of("Europe/London")) // 07:00 GMT -> same day 09:00 GMT
        assertTrue(moscowNext > utcNow)
        assertTrue(indiaNext > utcNow)
        assertTrue(londonNext > utcNow)
        assertTrue(londonNext < moscowNext)
        assertEquals(9, ReminderSettings().dailyCheckHour)
    }

    @Test
    fun manifestEnforcesOfflinePrivacyAndMinimalPermissions() {
        val file = File("src/main/AndroidManifest.xml").takeIf { it.exists() }
            ?: File("../src/main/AndroidManifest.xml")
        assertTrue("Manifest not found", file.exists())
        val xml = file.readText()
        assertFalse("INTERNET permission must NOT be present", xml.contains("android.permission.INTERNET"))
        assertFalse("Exact alarm permission must NOT be present", xml.contains("SCHEDULE_EXACT_ALARM"))
        assertFalse("USE_EXACT_ALARM must NOT be present", xml.contains("USE_EXACT_ALARM"))
        assertFalse("Broad storage permission must NOT be present", xml.contains("READ_EXTERNAL_STORAGE"))
        assertTrue("allowBackup must remain false", xml.contains("""android:allowBackup="false""""))
        assertTrue("ReminderReceiver must stay non-exported", xml.contains("""android:name=".reminders.ReminderReceiver"""") && xml.contains("""android:exported="false""""))
        assertFalse("Unexpected receiver action rejected", "com.evil.FAKE" in ReminderBootAndTimeReceiver.ALLOWED_ACTIONS)
        assertTrue(Intent.ACTION_BOOT_COMPLETED in ReminderBootAndTimeReceiver.ALLOWED_ACTIONS)
        assertTrue(Intent.ACTION_TIMEZONE_CHANGED in ReminderBootAndTimeReceiver.ALLOWED_ACTIONS)
    }
}
