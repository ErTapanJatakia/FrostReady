package com.frostready.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class FrostDatabase(context: Context) : SQLiteOpenHelper(context.applicationContext, "frostready.db", null, DATABASE_VERSION) {
    private val appContext = context.applicationContext
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
        // Requests SQLite to overwrite deleted cell content where supported.
        // This is defence-in-depth, not database encryption.
        db.rawQuery("PRAGMA secure_delete=ON", null).use { cursor -> cursor.moveToFirst() }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, due TEXT, done INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE supplies(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, quantity TEXT NOT NULL)")
        db.execSQL("CREATE TABLE maintenance(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, date TEXT, notes TEXT)")
        val defaults = listOf(
            appContext.getString(R.string.default_task_1) to "Heating",
            appContext.getString(R.string.default_task_2) to "Heating",
            appContext.getString(R.string.default_task_3) to "Heating",
            appContext.getString(R.string.default_task_4) to "Insulation",
            appContext.getString(R.string.default_task_5) to "Insulation",
            appContext.getString(R.string.default_task_6) to "Insulation",
            appContext.getString(R.string.default_task_7) to "Safety",
            appContext.getString(R.string.default_task_8) to "Safety",
            appContext.getString(R.string.default_task_9) to "Supplies"
        )
        defaults.forEach { (title, category) ->
            val values = ContentValues().apply { put("title", title); put("category", category) }
            db.insert("tasks", null, values)
        }
        createIndexes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // SQLiteOpenHelper executes upgrades in a transaction; existing user rows are preserved.
        if (oldVersion < 2) createIndexes(db)
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_due ON tasks(due)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_category ON tasks(category)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_maintenance_date ON maintenance(date)")
    }

    companion object {
        private const val DATABASE_VERSION = 2
    }

    /**
     * Reads all dashboard collections inside one SQLite read transaction.
     * The UI therefore cannot combine task, inventory and maintenance lists
     * from different committed database states.
     */
    fun snapshot(): FrostDataSnapshot {
        val database = readableDatabase
        database.beginTransactionNonExclusive()
        try {
            val result = FrostDataSnapshot(
                tasks = tasks(),
                maintenanceRecords = maintenanceRecords(),
                supplies = supplies()
            )
            database.setTransactionSuccessful()
            return result
        } finally {
            database.endTransaction()
        }
    }

    /** Fetches one task without loading the full checklist; returns null when it was deleted. */
    fun task(id: Long): ChecklistTask? {
        if (id <= 0L) return null
        return readableDatabase.query(
            "tasks",
            arrayOf("id", "title", "category", "due", "done"),
            "id=?",
            arrayOf(id.toString()),
            null,
            null,
            null,
            "1"
        ).use { cursor ->
            if (!cursor.moveToFirst()) null else ChecklistTask(
                id = cursor.getLong(0),
                title = cursor.getString(1),
                category = cursor.getString(2),
                dueDate = cursor.getString(3)?.takeIf { it.isNotBlank() },
                completed = cursor.getInt(4) == 1
            )
        }
    }

    fun tasks(): List<ChecklistTask> {
        val result = mutableListOf<ChecklistTask>()
        readableDatabase.rawQuery("SELECT id, title, category, due, done FROM tasks ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(
                ChecklistTask(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    category = cursor.getString(2),
                    dueDate = cursor.getString(3)?.takeIf { it.isNotBlank() },
                    completed = cursor.getInt(4) == 1
                )
            )
        }
        return result
    }
    fun supplies(): List<SupplyItem> {
        val result = mutableListOf<SupplyItem>()
        readableDatabase.rawQuery("SELECT id, title, quantity FROM supplies ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(SupplyItem(cursor.getLong(0), cursor.getString(1), cursor.getString(2)))
        }
        return result
    }
    fun maintenanceRecords(): List<MaintenanceRecord> {
        val result = mutableListOf<MaintenanceRecord>()
        readableDatabase.rawQuery("SELECT id, title, date, notes FROM maintenance ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(
                MaintenanceRecord(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3))
            )
        }
        return result
    }
    fun addTask(title: String, category: String, dueDate: String?) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Task title is required" }
        val safeCategory = FrostValidation.requiredCategory(category)
        val safeDueDate = dueDate?.let { FrostValidation.optionalIsoDate(it) }
        writableDatabase.insertOrThrow("tasks", null, ContentValues().apply {
            put("title", safeTitle); put("category", safeCategory); put("due", safeDueDate)
        })
    }
    fun updateTask(id: Long, title: String, category: String, dueDate: String?) {
        require(id > 0) { "Invalid task identifier" }
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Task title is required" }
        val safeCategory = FrostValidation.requiredCategory(category)
        val safeDueDate = dueDate?.let { FrostValidation.optionalIsoDate(it) }
        val changed = writableDatabase.update("tasks", ContentValues().apply {
            put("title", safeTitle); put("category", safeCategory); put("due", safeDueDate)
        }, "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Task no longer exists" }
    }
    fun setTaskCompleted(id: Long, completed: Boolean) {
        require(id > 0) { "Invalid task identifier" }
        val changed = writableDatabase.update("tasks", ContentValues().apply {
            put("done", if (completed) 1 else 0)
        }, "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Task no longer exists" }
    }
    fun deleteTask(id: Long) {
        require(id > 0) { "Invalid task identifier" }
        val changed = writableDatabase.delete("tasks", "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Task no longer exists" }
    }
    fun addSupply(title: String, quantity: String) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Supply title is required" }
        val safeQuantity = requireNotNull(FrostValidation.requiredText(quantity)) { "Supply quantity is required" }
        writableDatabase.insertOrThrow("supplies", null, ContentValues().apply {
            put("title", safeTitle); put("quantity", safeQuantity)
        })
    }
    fun updateSupply(id: Long, title: String, quantity: String) {
        require(id > 0) { "Invalid supply identifier" }
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Supply title is required" }
        val safeQuantity = requireNotNull(FrostValidation.requiredText(quantity)) { "Supply quantity is required" }
        val changed = writableDatabase.update("supplies", ContentValues().apply {
            put("title", safeTitle); put("quantity", safeQuantity)
        }, "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Supply item no longer exists" }
    }
    fun deleteSupply(id: Long) {
        require(id > 0) { "Invalid supply identifier" }
        val changed = writableDatabase.delete("supplies", "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Supply item no longer exists" }
    }
    fun addMaintenance(title: String, date: String?, notes: String?) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Maintenance title is required" }
        val safeDate = date?.let { FrostValidation.optionalIsoDate(it) }
        writableDatabase.insertOrThrow("maintenance", null, ContentValues().apply {
            put("title", safeTitle); put("date", safeDate); put("notes", notes?.trim())
        })
    }
    fun updateMaintenance(id: Long, title: String, date: String?, notes: String?) {
        require(id > 0) { "Invalid maintenance identifier" }
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Maintenance title is required" }
        val safeDate = date?.let { FrostValidation.optionalIsoDate(it) }
        val changed = writableDatabase.update("maintenance", ContentValues().apply {
            put("title", safeTitle); put("date", safeDate); put("notes", notes?.trim())
        }, "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Maintenance record no longer exists" }
    }
    fun deleteMaintenance(id: Long) {
        require(id > 0) { "Invalid maintenance identifier" }
        val changed = writableDatabase.delete("maintenance", "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Maintenance record no longer exists" }
    }

}
