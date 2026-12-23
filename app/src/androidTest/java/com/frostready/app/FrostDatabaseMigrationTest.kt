package com.frostready.app

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FrostDatabaseMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "frostready.db"

    @After fun cleanDatabase() {
        context.deleteDatabase(databaseName)
    }

    @Test fun upgradesVersionOneWithoutDroppingExistingRowsAndCreatesIndexes() {
        context.deleteDatabase(databaseName)
        val file = context.getDatabasePath(databaseName)
        file.parentFile?.mkdirs()
        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            legacy.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, due TEXT, done INTEGER NOT NULL DEFAULT 0)")
            legacy.execSQL("CREATE TABLE supplies(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, quantity TEXT NOT NULL)")
            legacy.execSQL("CREATE TABLE maintenance(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, date TEXT, notes TEXT)")
            legacy.insertOrThrow("tasks", null, ContentValues().apply {
                put("title", "Legacy task"); put("category", "Safety"); put("due", "2027-01-10"); put("done", 0)
            })
            legacy.insertOrThrow("supplies", null, ContentValues().apply {
                put("title", "Legacy salt"); put("quantity", "2 bags")
            })
            legacy.insertOrThrow("maintenance", null, ContentValues().apply {
                put("title", "Legacy boiler check"); put("date", "2027-01-12"); put("notes", "Keep existing note")
            })
            legacy.version = 1
        } finally {
            legacy.close()
        }

        val upgraded = FrostDatabase(context)
        try {
            val tasks = upgraded.tasks()
            val supplies = upgraded.supplies()
            val maintenance = upgraded.maintenanceRecords()
            assertEquals(1, tasks.size)
            assertEquals("Legacy task", tasks.single().title)
            assertEquals("2027-01-10", tasks.single().dueDate)
            assertEquals(1, supplies.size)
            assertEquals("Legacy salt", supplies.single().title)
            assertEquals(1, maintenance.size)
            assertEquals("Keep existing note", maintenance.single().notes)

            val taskIndexes = indexNames(upgraded.writableDatabase, "tasks")
            val maintenanceIndexes = indexNames(upgraded.writableDatabase, "maintenance")
            assertTrue(taskIndexes.contains("idx_tasks_due"))
            assertTrue(taskIndexes.contains("idx_tasks_category"))
            assertTrue(maintenanceIndexes.contains("idx_maintenance_date"))
            assertEquals(2, upgraded.writableDatabase.version)
        } finally {
            upgraded.close()
        }
    }

    @Test fun mutationsRejectMissingRowsAndInvalidIdentifiers() {
        val database = FrostDatabase(context)
        try {
            assertFailure<IllegalStateException> { database.updateTask(999999L, "Missing", "Safety", null) }
            assertFailure<IllegalStateException> { database.setTaskCompleted(999999L, true) }
            assertFailure<IllegalStateException> { database.deleteTask(999999L) }

            assertFailure<IllegalStateException> { database.updateSupply(999999L, "Missing", "1") }
            assertFailure<IllegalStateException> { database.deleteSupply(999999L) }

            assertFailure<IllegalStateException> { database.updateMaintenance(999999L, "Missing", null, null) }
            assertFailure<IllegalStateException> { database.deleteMaintenance(999999L) }

            assertFailure<IllegalArgumentException> { database.setTaskCompleted(0L, true) }
            assertFailure<IllegalArgumentException> { database.deleteSupply(-1L) }
            assertFailure<IllegalArgumentException> { database.deleteMaintenance(0L) }
        } finally {
            database.close()
        }
    }

    @Test fun invalidWritesAreRejectedWithoutPersistingPartialRecords() {
        val database = FrostDatabase(context)
        try {
            val initialTaskCount = database.tasks().size
            assertFailure<IllegalArgumentException> { database.addTask(" ", "Safety", null) }
            assertFailure<IllegalArgumentException> { database.addTask("Invalid category", "Other", null) }
            assertFailure<IllegalArgumentException> { database.addTask("Invalid date", "Safety", "2027-02-30") }
            assertFailure<IllegalArgumentException> { database.addSupply(" ", "2 bags") }
            assertFailure<IllegalArgumentException> { database.addSupply("Valid title", "   ") }
            assertFailure<IllegalArgumentException> { database.addMaintenance("Invalid date", "2027-02-30", null) }

            assertEquals(initialTaskCount, database.tasks().size)
            assertFalse(database.tasks().any { it.title == "Invalid category" || it.title == "Invalid date" })
            assertTrue(database.supplies().isEmpty())
            assertTrue(database.maintenanceRecords().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test fun targetedTaskLookupReturnsOnlyRequestedRowAndHandlesMissingIds() {
        val database = FrostDatabase(context)
        try {
            database.addTask("Lookup target", "Safety", "2027-03-01")
            database.addTask("Unrelated task", "Heating", null)
            val target = database.tasks().single { it.title == "Lookup target" }

            assertEquals(target, database.task(target.id))
            assertEquals(null, database.task(999999L))
            assertEquals(null, database.task(0L))
            assertEquals(null, database.task(-1L))
        } finally {
            database.close()
        }
    }

    @Test fun rejectedUpdatesLeaveExistingTaskAndMaintenanceRowsUnchanged() {
        val database = FrostDatabase(context)
        try {
            database.addTask("Stable task", "Safety", "2027-03-02")
            val task = database.tasks().single { it.title == "Stable task" }
            assertFailure<IllegalArgumentException> {
                database.updateTask(task.id, "Replacement", "Unknown", null)
            }
            assertFailure<IllegalArgumentException> {
                database.updateTask(task.id, "Replacement", "Safety", "2027-02-30")
            }
            assertEquals(task, database.task(task.id))

            database.addMaintenance("Stable maintenance", "2027-03-03", "Original note")
            val record = database.maintenanceRecords().single { it.title == "Stable maintenance" }
            assertFailure<IllegalArgumentException> {
                database.updateMaintenance(record.id, "Replacement", "2027-02-30", "Changed")
            }
            assertEquals(record, database.maintenanceRecords().single { it.id == record.id })
        } finally {
            database.close()
        }
    }

    @Test fun dashboardSnapshotIsExposedThroughSqliteRepositoryContract() {
        context.deleteDatabase(databaseName)
        val repository: FrostRepository = SqliteFrostRepository(context)
        try {
            repository.addTask("Snapshot task", "Safety", "2027-05-01")
            repository.addSupply("Snapshot supply", "2 bags")
            repository.addMaintenance("Snapshot maintenance", "2027-05-02", "Snapshot note")

            val snapshot = repository.snapshot()
            assertTrue(snapshot.tasks.any {
                it.title == "Snapshot task" && it.category == "Safety" && it.dueDate == "2027-05-01"
            })
            assertTrue(snapshot.supplies.any {
                it.title == "Snapshot supply" && it.quantity == "2 bags"
            })
            assertTrue(snapshot.maintenanceRecords.any {
                it.title == "Snapshot maintenance" &&
                    it.date == "2027-05-02" &&
                    it.notes == "Snapshot note"
            })
        } finally {
            repository.close()
        }
    }


    @Test fun repositoryContractSupportsCrudCompletionAndRejectsInvalidUpdates() {
        context.deleteDatabase(databaseName)
        val repository: FrostRepository = SqliteFrostRepository(context)
        try {
            repository.addTask("Contract task", "Safety", "2027-06-01")
            val task = repository.tasks().single { it.title == "Contract task" }
            repository.updateTask(task.id, "Updated contract task", "Heating", "2027-06-02")
            repository.setTaskCompleted(task.id, true)
            val updatedTask = repository.task(task.id)
            assertEquals("Updated contract task", updatedTask?.title)
            assertEquals("Heating", updatedTask?.category)
            assertEquals("2027-06-02", updatedTask?.dueDate)
            assertEquals(true, updatedTask?.completed)

            assertFailure<IllegalArgumentException> {
                repository.updateTask(task.id, "Must not persist", "Unsupported", null)
            }
            assertEquals(updatedTask, repository.task(task.id))

            repository.addSupply("Contract supply", "2 boxes")
            val supply = repository.supplies().single { it.title == "Contract supply" }
            repository.updateSupply(supply.id, "Updated contract supply", "3 boxes")
            assertEquals("3 boxes", repository.supplies().single { it.id == supply.id }.quantity)
            assertFailure<IllegalArgumentException> {
                repository.updateSupply(supply.id, "Must not persist", " ")
            }
            assertEquals("Updated contract supply", repository.supplies().single { it.id == supply.id }.title)
            repository.deleteSupply(supply.id)
            assertFalse(repository.supplies().any { it.id == supply.id })

            repository.addMaintenance("Contract maintenance", "2027-06-03", "Original")
            val maintenance = repository.maintenanceRecords().single { it.title == "Contract maintenance" }
            repository.updateMaintenance(maintenance.id, "Updated contract maintenance", "2027-06-04", "Updated")
            val updatedMaintenance = repository.maintenanceRecords().single { it.id == maintenance.id }
            assertEquals("2027-06-04", updatedMaintenance.date)
            assertEquals("Updated", updatedMaintenance.notes)
            assertFailure<IllegalArgumentException> {
                repository.updateMaintenance(maintenance.id, "Must not persist", "2027-02-30", null)
            }
            assertEquals(updatedMaintenance, repository.maintenanceRecords().single { it.id == maintenance.id })
            repository.deleteMaintenance(maintenance.id)
            assertFalse(repository.maintenanceRecords().any { it.id == maintenance.id })

            repository.deleteTask(task.id)
            assertEquals(null, repository.task(task.id))
            assertEquals(listOf("ok"), textValues(FrostDatabase(context).writableDatabase, "PRAGMA integrity_check"))
        } finally {
            repository.close()
        }
    }

    @Test fun sqliteConnectionEnablesConfiguredDefenceInDepthPragmas() {
        val database = FrostDatabase(context)
        try {
            assertEquals(1, pragmaValue(database.writableDatabase, "PRAGMA foreign_keys"))
            assertEquals(1, pragmaValue(database.writableDatabase, "PRAGMA secure_delete"))
        } finally {
            database.close()
        }
    }

    @Test fun taskSupplyAndMaintenanceMutationsRoundTripThroughSqlite() {
        val database = FrostDatabase(context)
        try {
            database.addTask("  Test winter task  ", "Safety", "2027-01-10")
            val task = database.tasks().single { it.title == "Test winter task" }
            assertEquals("Safety", task.category)
            assertEquals("2027-01-10", task.dueDate)
            assertFalse(task.completed)

            database.updateTask(task.id, "Updated winter task", "Heating", "2027-01-11")
            database.setTaskCompleted(task.id, true)
            val updatedTask = database.tasks().single { it.id == task.id }
            assertEquals("Updated winter task", updatedTask.title)
            assertEquals("Heating", updatedTask.category)
            assertEquals("2027-01-11", updatedTask.dueDate)
            assertTrue(updatedTask.completed)
            database.deleteTask(task.id)
            assertFalse(database.tasks().any { it.id == task.id })

            database.addSupply("  Test salt  ", "  2 bags  ")
            val supply = database.supplies().single { it.title == "Test salt" }
            assertEquals("2 bags", supply.quantity)
            database.updateSupply(supply.id, "Updated salt", "3 bags")
            assertEquals("3 bags", database.supplies().single { it.id == supply.id }.quantity)
            assertFailure<IllegalArgumentException> { database.updateSupply(supply.id, "Updated salt", "  ") }
            assertEquals("3 bags", database.supplies().single { it.id == supply.id }.quantity)
            database.deleteSupply(supply.id)
            assertFalse(database.supplies().any { it.id == supply.id })

            database.addMaintenance("  Test boiler check  ", "2027-01-12", "  Keep notes  ")
            val maintenance = database.maintenanceRecords().single { it.title == "Test boiler check" }
            assertEquals("Keep notes", maintenance.notes)
            database.updateMaintenance(maintenance.id, "Updated boiler check", "2027-01-13", "Updated notes")
            val updatedMaintenance = database.maintenanceRecords().single { it.id == maintenance.id }
            assertEquals("2027-01-13", updatedMaintenance.date)
            assertEquals("Updated notes", updatedMaintenance.notes)
            database.deleteMaintenance(maintenance.id)
            assertFalse(database.maintenanceRecords().any { it.id == maintenance.id })
        } finally {
            database.close()
        }
    }


    @Test fun databaseRemainsStructurallyHealthyAfterMixedMutations() {
        val database = FrostDatabase(context)
        try {
            database.addTask("Integrity task", "Safety", "2027-02-01")
            database.addSupply("Integrity salt", "1 bag")
            database.addMaintenance("Integrity boiler", "2027-02-02", "Annual check")
            assertEquals(listOf("ok"), textValues(database.writableDatabase, "PRAGMA integrity_check"))
        } finally {
            database.close()
        }
    }

    @Test fun appManifestKeepsLocalDataOutOfBackupAndDeclaresNoInternetPermission() {
        val appInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
        assertEquals("allowBackup must remain disabled", 0, appInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP)

        val requested = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        ).requestedPermissions.orEmpty().toSet()
        assertFalse("Offline app must not request INTERNET", requested.contains(android.Manifest.permission.INTERNET))
    }

    @Test fun reminderPendingIntentsDistinguishLongIdsWithIdenticalLowBits() {
        val firstId = 7L
        val secondId = firstId + (1L shl 32)
        val firstAlarm = ReminderPendingIntentFactory.alarm(
            context, firstId, "First", android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val secondAlarm = ReminderPendingIntentFactory.alarm(
            context, secondId, "Second", android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val firstOpen = ReminderPendingIntentFactory.openApp(context, firstId)
        val secondOpen = ReminderPendingIntentFactory.openApp(context, secondId)
        try {
            assertFalse("Alarm PendingIntents must have distinct identities", firstAlarm == secondAlarm)
            assertFalse("Open-app PendingIntents must have distinct identities", firstOpen == secondOpen)
        } finally {
            firstAlarm.cancel()
            secondAlarm.cancel()
            firstOpen.cancel()
            secondOpen.cancel()
        }
    }

    @Test fun committedRecordsSurviveDatabaseCloseAndReopen() {
        context.deleteDatabase(databaseName)
        val first = FrostDatabase(context)
        val taskId: Long
        val supplyId: Long
        val maintenanceId: Long
        try {
            first.addTask("Persisted task", "Heating", "2027-04-01")
            first.addSupply("Persisted supplies", "4 bags")
            first.addMaintenance("Persisted maintenance", "2027-04-02", "Reopen verification")
            taskId = first.tasks().single { it.title == "Persisted task" }.id
            supplyId = first.supplies().single { it.title == "Persisted supplies" }.id
            maintenanceId = first.maintenanceRecords().single { it.title == "Persisted maintenance" }.id
        } finally {
            first.close()
        }

        val reopened = FrostDatabase(context)
        try {
            assertEquals("Persisted task", reopened.task(taskId)?.title)
            assertEquals("4 bags", reopened.supplies().single { it.id == supplyId }.quantity)
            assertEquals(
                "Reopen verification",
                reopened.maintenanceRecords().single { it.id == maintenanceId }.notes
            )
            assertEquals(listOf("ok"), textValues(reopened.writableDatabase, "PRAGMA integrity_check"))
        } finally {
            reopened.close()
        }
    }

    @Test fun rejectedBlankTitleUpdatesPreserveExistingRows() {
        val database = FrostDatabase(context)
        try {
            database.addTask("Stable task title", "Safety", null)
            val task = database.tasks().single { it.title == "Stable task title" }
            assertFailure<IllegalArgumentException> {
                database.updateTask(task.id, "   ", "Heating", null)
            }
            assertEquals(task, database.task(task.id))

            database.addSupply("Stable supply title", "2 boxes")
            val supply = database.supplies().single { it.title == "Stable supply title" }
            assertFailure<IllegalArgumentException> {
                database.updateSupply(supply.id, " ", "3 boxes")
            }
            assertEquals(supply, database.supplies().single { it.id == supply.id })

            database.addMaintenance("Stable maintenance title", null, "Original")
            val maintenance = database.maintenanceRecords().single { it.title == "Stable maintenance title" }
            assertFailure<IllegalArgumentException> {
                database.updateMaintenance(maintenance.id, "  ", null, "Changed")
            }
            assertEquals(maintenance, database.maintenanceRecords().single { it.id == maintenance.id })
            assertEquals(listOf("ok"), textValues(database.writableDatabase, "PRAGMA integrity_check"))
        } finally {
            database.close()
        }
    }

    @Test fun localReminderSchedulerCreatesInspectableNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return

        LocalReminderScheduler(context)
        val manager = context.getSystemService(android.app.NotificationManager::class.java)
        val channel = manager.getNotificationChannel(LocalReminderScheduler.CHANNEL_ID)

        assertTrue("Reminder notification channel must exist", channel != null)
        assertEquals(context.getString(R.string.reminder_channel_name), channel?.name)
        assertEquals(
            context.getString(R.string.reminder_channel_description),
            channel?.description
        )
    }

    private inline fun <reified T : Throwable> assertFailure(noinline action: () -> Unit) {
        var thrown: Throwable? = null
        try {
            action()
        } catch (error: Throwable) {
            thrown = error
        }
        assertTrue("Expected ${T::class.java.simpleName}, got ${thrown?.javaClass?.simpleName ?: "no exception"}",
            thrown is T)
    }

    private fun textValues(database: SQLiteDatabase, query: String): List<String> =
        database.rawQuery(query, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(cursor.getString(0))
            }
        }

    private fun pragmaValue(database: SQLiteDatabase, pragma: String): Int =
        database.rawQuery(pragma, null).use { cursor ->
            check(cursor.moveToFirst()) { "PRAGMA returned no value: $pragma" }
            cursor.getInt(0)
        }

    private fun indexNames(database: SQLiteDatabase, table: String): Set<String> {
        return database.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = ?",
            arrayOf(table)
        ).use { cursor ->
            buildSet {
                while (cursor.moveToNext()) {
                    add(cursor.getString(0))
                }
            }
        }
    }
}
