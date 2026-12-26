package com.frostready.app.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.frostready.app.DateUtils
import com.frostready.app.domain.validation.FormValidators
import java.time.Clock

/**
 * Local offline SQLite database for FrostReady (`frostready.db`).
 *
 * Version history:
 * - v1: tasks(id, title, category, due, done), supplies(id, title, quantity), maintenance(id, title, date, notes)
 * - v2: Additive non-destructive migration preserving all existing rows, adding descriptions,
 *       priorities, subcategories, notes, seed keys, cross-links, numeric supply quantities,
 *       min stock, expiry dates, maintenance categories/recurrence/completion, indexes,
 *       `activity_log`, and `meta` tables.
 * - v3: Additive non-destructive migration adding `reminder_enabled` columns and
 *       `reminder_state` deduplication/reconciliation ledger table plus index.
 *
 * Security note: Uses standard private-app-sandbox SQLite (`frostready.db`), NOT a separate
 * database cipher. Protected by Android OS app isolation and `allowBackup="false"`.
 */
class FrostDatabase(
    context: Context,
    private val clock: Clock = Clock.systemUTC(),
    dbName: String = DATABASE_NAME
) : SQLiteOpenHelper(context.applicationContext, dbName, null, DATABASE_VERSION) {

    private val appContext: Context = context.applicationContext

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
        try {
            db.enableWriteAheadLogging()
        } catch (_: Throwable) {
            // Fall back cleanly to default rollback journal mode on restricted devices
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            createV1BaseTables(db)
            applyV2SchemaUpgrades(db)
            applyV3SchemaUpgrades(db)
            createIndexes(db)
            seedStarterTasksIfNeeded(db, includeV1Tasks = true)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.beginTransaction()
        try {
            if (oldVersion < 2) {
                applyV2SchemaUpgrades(db)
                backfillLegacyData(db)
                seedStarterTasksIfNeeded(db, includeV1Tasks = false)
            }
            if (oldVersion < 3) {
                applyV3SchemaUpgrades(db)
            }
            createIndexes(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun createV1BaseTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tasks(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                category TEXT NOT NULL,
                due TEXT,
                done INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS supplies(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                quantity TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS maintenance(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                date TEXT,
                notes TEXT
            )
            """.trimIndent()
        )
    }

    private fun applyV2SchemaUpgrades(db: SQLiteDatabase) {
        // Additive columns for tasks
        addColumnIfMissing(db, "tasks", "description", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "tasks", "subcategory", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "tasks", "priority", "TEXT NOT NULL DEFAULT 'medium'")
        addColumnIfMissing(db, "tasks", "notes", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "tasks", "seed_key", "TEXT")
        addColumnIfMissing(db, "tasks", "linked_supply_id", "INTEGER")
        addColumnIfMissing(db, "tasks", "linked_maintenance_id", "INTEGER")
        addColumnIfMissing(db, "tasks", "created_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "tasks", "updated_at", "INTEGER NOT NULL DEFAULT 0")

        // Additive columns for supplies (preserving original `quantity` text column verbatim)
        addColumnIfMissing(db, "supplies", "quantity_value", "REAL NOT NULL DEFAULT 0.0")
        addColumnIfMissing(db, "supplies", "unit", "TEXT NOT NULL DEFAULT 'pcs'")
        addColumnIfMissing(db, "supplies", "min_quantity", "REAL NOT NULL DEFAULT 0.0")
        addColumnIfMissing(db, "supplies", "category", "TEXT NOT NULL DEFAULT 'Supplies'")
        addColumnIfMissing(db, "supplies", "expiry_date", "TEXT")
        addColumnIfMissing(db, "supplies", "notes", "TEXT NOT NULL DEFAULT ''")
        addColumnIfMissing(db, "supplies", "created_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "supplies", "updated_at", "INTEGER NOT NULL DEFAULT 0")

        // Additive columns for maintenance (preserving original `date` column verbatim)
        addColumnIfMissing(db, "maintenance", "category", "TEXT NOT NULL DEFAULT 'custom'")
        addColumnIfMissing(db, "maintenance", "due_date", "TEXT")
        addColumnIfMissing(db, "maintenance", "completed_date", "TEXT")
        addColumnIfMissing(db, "maintenance", "done", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "maintenance", "recurrence_days", "INTEGER")
        addColumnIfMissing(db, "maintenance", "seed_key", "TEXT")
        addColumnIfMissing(db, "maintenance", "created_at", "INTEGER NOT NULL DEFAULT 0")
        addColumnIfMissing(db, "maintenance", "updated_at", "INTEGER NOT NULL DEFAULT 0")

        // New supporting tables
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS activity_log(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                entity_type TEXT NOT NULL,
                entity_id INTEGER,
                action TEXT NOT NULL,
                summary TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS meta(
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun backfillLegacyData(db: SQLiteDatabase) {
        val now = DateUtils.nowEpochMillis(clock)
        val seedMap = StarterCatalog.buildLegacyTitleToSeedKeyMap(appContext)
        val seedByKey = StarterCatalog.tasks.associateBy { it.seedKey }

        // Backfill tasks seed_key and timestamps without ever altering user title/done/due
        db.rawQuery("SELECT id, title, seed_key, created_at, updated_at FROM tasks", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val title = c.getString(1).orEmpty()
                val existingSeed = c.getString(2)
                val createdAt = c.getLong(3)
                val updatedAt = c.getLong(4)

                val updates = ContentValues()
                if (existingSeed.isNullOrBlank()) {
                    val matchedSeedKey = seedMap[title.trim().lowercase()]
                    if (matchedSeedKey != null) {
                        updates.put("seed_key", matchedSeedKey)
                        seedByKey[matchedSeedKey]?.let { seed ->
                            updates.put("priority", seed.priority.storageKey)
                        }
                    }
                }
                if (createdAt == 0L) updates.put("created_at", now)
                if (updatedAt == 0L) updates.put("updated_at", now)
                if (updates.size() > 0) {
                    db.update("tasks", updates, "id=?", arrayOf(id.toString()))
                }
            }
        }

        // Backfill supplies numeric quantity from legacy text column while keeping original text
        db.rawQuery("SELECT id, quantity, quantity_value, created_at, updated_at FROM supplies", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val rawQty = c.getString(1).orEmpty()
                val currentValue = c.getDouble(2)
                val createdAt = c.getLong(3)
                val updatedAt = c.getLong(4)

                val updates = ContentValues()
                if (currentValue == 0.0 && rawQty.isNotBlank()) {
                    updates.put("quantity_value", FormValidators.parseLegacyQuantity(rawQty))
                }
                if (createdAt == 0L) updates.put("created_at", now)
                if (updatedAt == 0L) updates.put("updated_at", now)
                if (updates.size() > 0) {
                    db.update("supplies", updates, "id=?", arrayOf(id.toString()))
                }
            }
        }

        // Backfill maintenance completed_date & done for historical V1 records that recorded a date
        db.rawQuery("SELECT id, date, due_date, completed_date, done, created_at, updated_at FROM maintenance", null).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val legacyDate = c.getString(1)?.trim().orEmpty()
                val dueDate = c.getString(2)?.trim().orEmpty()
                val completedDate = c.getString(3)?.trim().orEmpty()
                val done = c.getInt(4)
                val createdAt = c.getLong(5)
                val updatedAt = c.getLong(6)

                val updates = ContentValues()
                if (legacyDate.isNotEmpty() && dueDate.isEmpty() && completedDate.isEmpty()) {
                    if (DateUtils.parseIsoDateOrNull(legacyDate) != null) {
                        updates.put("completed_date", legacyDate)
                        if (done == 0) updates.put("done", 1)
                    }
                }
                if (createdAt == 0L) updates.put("created_at", now)
                if (updatedAt == 0L) updates.put("updated_at", now)
                if (updates.size() > 0) {
                    db.update("maintenance", updates, "id=?", arrayOf(id.toString()))
                }
            }
        }
    }

    private fun seedStarterTasksIfNeeded(db: SQLiteDatabase, includeV1Tasks: Boolean) {
        if (getMeta(db, META_STARTER_V2_SEEDED) == "1") return

        val existingSeedKeys = mutableSetOf<String>()
        val existingTitleKeys = mutableSetOf<String>()
        db.rawQuery("SELECT title, seed_key FROM tasks", null).use { c ->
            while (c.moveToNext()) {
                c.getString(0)?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { existingTitleKeys.add(it) }
                c.getString(1)?.trim()?.takeIf { it.isNotEmpty() }?.let { existingSeedKeys.add(it) }
            }
        }

        val now = DateUtils.nowEpochMillis(clock)
        val candidates = if (includeV1Tasks) StarterCatalog.tasks else StarterCatalog.tasks.drop(9)
        for (seed in candidates) {
            val localizedTitle = appContext.getString(seed.titleRes).trim()
            if (seed.seedKey in existingSeedKeys) continue
            if (localizedTitle.lowercase() in existingTitleKeys) continue

            val values = ContentValues().apply {
                put("title", localizedTitle)
                put("description", "")
                put("category", seed.category.storageKey)
                put("subcategory", "")
                put("priority", seed.priority.storageKey)
                put("due", "")
                put("done", 0)
                put("notes", "")
                put("seed_key", seed.seedKey)
                put("created_at", now)
                put("updated_at", now)
            }
            db.insert("tasks", null, values)
        }
        setMeta(db, META_STARTER_V2_SEEDED, "1")
    }

    private fun applyV3SchemaUpgrades(db: SQLiteDatabase) {
        addColumnIfMissing(db, "tasks", "reminder_enabled", "INTEGER NOT NULL DEFAULT 1")
        addColumnIfMissing(db, "maintenance", "reminder_enabled", "INTEGER NOT NULL DEFAULT 1")
        addColumnIfMissing(db, "supplies", "reminder_enabled", "INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS reminder_state(
                reminder_key TEXT PRIMARY KEY,
                entity_type TEXT NOT NULL,
                entity_id INTEGER NOT NULL,
                scheduled_trigger_ms INTEGER NOT NULL,
                last_notified_date TEXT,
                last_notified_at INTEGER,
                cancelled INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_category ON tasks(category)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_done_due ON tasks(done, due)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_priority ON tasks(priority)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_seed_key ON tasks(seed_key)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_supplies_category ON supplies(category)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_supplies_expiry ON supplies(expiry_date)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_maintenance_done_due ON maintenance(done, due_date)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_activity_timestamp ON activity_log(timestamp DESC)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_reminder_entity ON reminder_state(entity_type, entity_id)")
    }

    fun quickCheckOk(): Boolean = try {
        readableDatabase.rawQuery("PRAGMA quick_check(1)", null).use { c ->
            c.moveToFirst() && c.getString(0).equals("ok", ignoreCase = true)
        }
    } catch (_: Throwable) {
        false
    }

    private fun addColumnIfMissing(db: SQLiteDatabase, table: String, column: String, definition: String) {
        if (hasColumn(db, table, column)) return
        db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
    }

    private fun hasColumn(db: SQLiteDatabase, table: String, column: String): Boolean {
        db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            val nameIdx = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && cursor.getString(nameIdx).equals(column, ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    private fun getMeta(db: SQLiteDatabase, key: String): String? {
        db.rawQuery("SELECT value FROM meta WHERE key=?", arrayOf(key)).use { c ->
            return if (c.moveToFirst()) c.getString(0) else null
        }
    }

    private fun setMeta(db: SQLiteDatabase, key: String, value: String) {
        val values = ContentValues().apply {
            put("key", key)
            put("value", value)
        }
        db.insertWithOnConflict("meta", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    companion object {
        const val DATABASE_NAME = "frostready.db"
        const val DATABASE_VERSION = 3
        private const val META_STARTER_V2_SEEDED = "starter_pack_v2_seeded"
    }
}
