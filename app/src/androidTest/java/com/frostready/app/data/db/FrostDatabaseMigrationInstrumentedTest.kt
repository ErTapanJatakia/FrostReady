package com.frostready.app.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

/**
 * Exercises the real Android SQLiteOpenHelper upgrade path, not a Robolectric shadow.
 *
 * A genuine V1 schema is created first, then opened through the current V3 helper.
 * Assertions are scoped to the original row IDs so starter-catalog seeding cannot
 * accidentally make preservation checks pass.
 */
@RunWith(AndroidJUnit4::class)
class FrostDatabaseMigrationInstrumentedTest {

    private val context: Context =
        InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
    private val databaseName = "frostready_migration_instrumented.db"
    private val fixedClock: Clock =
        Clock.fixed(Instant.parse("2026-12-27T09:00:00Z"), ZoneOffset.UTC)

    @After
    fun cleanUp() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun upgradesRealV1DatabaseToV3WithoutLosingExistingHouseholdRecords() {
        context.deleteDatabase(databaseName)
        val file = context.getDatabasePath(databaseName)
        file.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        val taskId: Long
        val supplyId: Long
        val maintenanceId: Long
        try {
            legacy.execSQL(
                """
                CREATE TABLE tasks(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    category TEXT NOT NULL,
                    due TEXT,
                    done INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE supplies(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    quantity TEXT NOT NULL
                )
                """.trimIndent()
            )
            legacy.execSQL(
                """
                CREATE TABLE maintenance(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    date TEXT,
                    notes TEXT
                )
                """.trimIndent()
            )

            taskId = legacy.insertOrThrow(
                "tasks",
                null,
                ContentValues().apply {
                    put("title", "Owner-created winter task")
                    put("category", "Safety")
                    put("due", "2027-01-10")
                    put("done", 0)
                }
            )
            supplyId = legacy.insertOrThrow(
                "supplies",
                null,
                ContentValues().apply {
                    put("title", "Stored firewood")
                    put("quantity", "2 packs")
                }
            )
            maintenanceId = legacy.insertOrThrow(
                "maintenance",
                null,
                ContentValues().apply {
                    put("title", "Boiler service record")
                    put("date", "2026-11-01")
                    put("notes", "Existing technician note")
                }
            )
            legacy.version = 1
        } finally {
            legacy.close()
        }

        val upgraded = FrostDatabase(context, clock = fixedClock, dbName = databaseName)
        try {
            val db = upgraded.writableDatabase
            assertEquals("V1 must be upgraded through every supported schema step", 3, db.version)

            // Preserve the original task's identity and user-entered values.
            db.rawQuery(
                "SELECT title, category, due, done, reminder_enabled FROM tasks WHERE id=?",
                arrayOf(taskId.toString())
            ).use { cursor ->
                assertTrue("Original task row must still exist", cursor.moveToFirst())
                assertEquals("Owner-created winter task", cursor.getString(0))
                assertEquals("Safety", cursor.getString(1))
                assertEquals("2027-01-10", cursor.getString(2))
                assertEquals(0, cursor.getInt(3))
                assertEquals(1, cursor.getInt(4))
            }

            // Preserve the original text quantity; the additive numeric field is backfilled.
            db.rawQuery(
                "SELECT title, quantity, quantity_value, reminder_enabled FROM supplies WHERE id=?",
                arrayOf(supplyId.toString())
            ).use { cursor ->
                assertTrue("Original supply row must still exist", cursor.moveToFirst())
                assertEquals("Stored firewood", cursor.getString(0))
                assertEquals("2 packs", cursor.getString(1))
                assertEquals(2.0, cursor.getDouble(2), 0.0001)
                assertEquals(1, cursor.getInt(3))
            }

            // V1 maintenance.date is retained; migration also maps historical dated records
            // to the new completed_date field according to the documented V2 backfill.
            db.rawQuery(
                "SELECT title, date, notes, completed_date, done, reminder_enabled FROM maintenance WHERE id=?",
                arrayOf(maintenanceId.toString())
            ).use { cursor ->
                assertTrue("Original maintenance row must still exist", cursor.moveToFirst())
                assertEquals("Boiler service record", cursor.getString(0))
                assertEquals("2026-11-01", cursor.getString(1))
                assertEquals("Existing technician note", cursor.getString(2))
                assertEquals("2026-11-01", cursor.getString(3))
                assertEquals(1, cursor.getInt(4))
                assertEquals(1, cursor.getInt(5))
            }

            assertTrue(tableExists(db, "activity_log"))
            assertTrue(tableExists(db, "meta"))
            assertTrue(tableExists(db, "reminder_state"))
            assertTrue(columnExists(db, "tasks", "description"))
            assertTrue(columnExists(db, "tasks", "reminder_enabled"))
            assertTrue(columnExists(db, "supplies", "expiry_date"))
            assertTrue(columnExists(db, "maintenance", "recurrence_days"))
            assertTrue(columnExists(db, "maintenance", "reminder_enabled"))

            val indexes = indexNames(db)
            assertTrue(indexes.contains("idx_tasks_category"))
            assertTrue(indexes.contains("idx_tasks_done_due"))
            assertTrue(indexes.contains("idx_supplies_expiry"))
            assertTrue(indexes.contains("idx_maintenance_done_due"))
            assertTrue(indexes.contains("idx_reminder_entity"))

            assertEquals(1, pragmaInt(db, "PRAGMA foreign_keys"))
            assertTrue("SQLite quick_check must report a healthy database", upgraded.quickCheckOk())
        } finally {
            upgraded.close()
        }

        // Reopen independently to prove the upgraded schema and user rows are durable.
        val reopened = FrostDatabase(context, clock = fixedClock, dbName = databaseName)
        try {
            val db = reopened.readableDatabase
            assertEquals(3, db.version)
            assertEquals("Owner-created winter task", scalarString(
                db, "SELECT title FROM tasks WHERE id=?", taskId
            ))
            assertEquals("2 packs", scalarString(
                db, "SELECT quantity FROM supplies WHERE id=?", supplyId
            ))
            assertEquals("Existing technician note", scalarString(
                db, "SELECT notes FROM maintenance WHERE id=?", maintenanceId
            ))
            assertTrue(reopened.quickCheckOk())
        } finally {
            reopened.close()
        }
    }

    @Test
    fun freshDatabaseStartsAtCurrentVersionWithReminderSchemaAndHealthySqlite() {
        context.deleteDatabase(databaseName)
        val database = FrostDatabase(context, clock = fixedClock, dbName = databaseName)
        try {
            val db = database.writableDatabase
            assertEquals(3, db.version)
            assertTrue(tableExists(db, "reminder_state"))
            assertTrue(columnExists(db, "tasks", "reminder_enabled"))
            assertTrue(columnExists(db, "supplies", "reminder_enabled"))
            assertTrue(columnExists(db, "maintenance", "reminder_enabled"))
            assertTrue(database.quickCheckOk())
        } finally {
            database.close()
        }
    }

    private fun tableExists(db: SQLiteDatabase, table: String): Boolean =
        db.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(table)
        ).use { it.moveToFirst() }

    private fun columnExists(db: SQLiteDatabase, table: String, column: String): Boolean =
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            var found = false
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex).equals(column, ignoreCase = true)) {
                    found = true
                    break
                }
            }
            found
        }

    private fun indexNames(db: SQLiteDatabase): Set<String> =
        db.rawQuery("SELECT name FROM sqlite_master WHERE type='index'", null).use { cursor ->
            buildSet {
                while (cursor.moveToNext()) add(cursor.getString(0))
            }
        }

    private fun pragmaInt(db: SQLiteDatabase, pragma: String): Int =
        db.rawQuery(pragma, null).use { cursor ->
            assertTrue("Expected a result for $pragma", cursor.moveToFirst())
            cursor.getInt(0)
        }

    private fun scalarString(db: SQLiteDatabase, sql: String, id: Long): String? =
        db.rawQuery(sql, arrayOf(id.toString())).use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
}
