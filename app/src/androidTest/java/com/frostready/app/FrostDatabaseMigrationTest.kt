package com.frostready.app

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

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
            var missingRowRejected = false
            try { database.deleteTask(999999L) } catch (_: IllegalStateException) { missingRowRejected = true }
            assertTrue("Deleting a missing task must be explicit", missingRowRejected)

            var invalidIdRejected = false
            try { database.setTaskCompleted(0L, true) } catch (_: IllegalArgumentException) { invalidIdRejected = true }
            assertTrue("Non-positive task IDs must be rejected", invalidIdRejected)
        } finally {
            database.close()
        }
    }

    private fun indexNames(database: SQLiteDatabase, table: String): Set<String> {
        val names = mutableSetOf<String>()
        database.rawQuery("PRAGMA index_list('$table')", null).use { cursor ->
            val nameColumn = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) names.add(cursor.getString(nameColumn))
        }
        return names
    }
}
