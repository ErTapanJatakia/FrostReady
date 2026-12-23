package com.frostready.app

/** Stable, UI-independent application models. Dates use ISO-8601 yyyy-MM-dd strings. */
internal data class ChecklistTask(
    val id: Long,
    val title: String,
    val category: String,
    val dueDate: String?,
    val completed: Boolean
)

internal data class SupplyItem(val id: Long, val title: String, val quantity: String)
internal data class MaintenanceRecord(val id: Long, val title: String, val date: String?, val notes: String?)
internal data class FrostDataSnapshot(
    val tasks: List<ChecklistTask>,
    val maintenanceRecords: List<MaintenanceRecord>,
    val supplies: List<SupplyItem>
)

internal interface FrostRepository : AutoCloseable {
    fun tasks(): List<ChecklistTask>
    fun task(id: Long): ChecklistTask?
    fun supplies(): List<SupplyItem>
    fun maintenanceRecords(): List<MaintenanceRecord>
    fun snapshot(): FrostDataSnapshot
    fun addTask(title: String, category: String, dueDate: String?)
    fun updateTask(id: Long, title: String, category: String, dueDate: String?)
    fun setTaskCompleted(id: Long, completed: Boolean)
    fun deleteTask(id: Long)
    fun addSupply(title: String, quantity: String)
    fun updateSupply(id: Long, title: String, quantity: String)
    fun deleteSupply(id: Long)
    fun addMaintenance(title: String, date: String?, notes: String?)
    fun updateMaintenance(id: Long, title: String, date: String?, notes: String?)
    fun deleteMaintenance(id: Long)
    override fun close()
}

/** SQLite-backed adapter; UI code depends only on FrostRepository. */
internal class SqliteFrostRepository(context: android.content.Context) : FrostRepository {
    private val database = FrostDatabase(context)
    override fun tasks() = database.tasks()
    override fun task(id: Long) = database.task(id)
    override fun supplies() = database.supplies()
    override fun maintenanceRecords() = database.maintenanceRecords()
    override fun snapshot() = database.snapshot()
    override fun addTask(title: String, category: String, dueDate: String?) = database.addTask(title, category, dueDate)
    override fun updateTask(id: Long, title: String, category: String, dueDate: String?) =
        database.updateTask(id, title, category, dueDate)
    override fun setTaskCompleted(id: Long, completed: Boolean) = database.setTaskCompleted(id, completed)
    override fun deleteTask(id: Long) = database.deleteTask(id)
    override fun addSupply(title: String, quantity: String) = database.addSupply(title, quantity)
    override fun updateSupply(id: Long, title: String, quantity: String) = database.updateSupply(id, title, quantity)
    override fun deleteSupply(id: Long) = database.deleteSupply(id)
    override fun addMaintenance(title: String, date: String?, notes: String?) = database.addMaintenance(title, date, notes)
    override fun updateMaintenance(id: Long, title: String, date: String?, notes: String?) = database.updateMaintenance(id, title, date, notes)
    override fun deleteMaintenance(id: Long) = database.deleteMaintenance(id)
    override fun close() = database.close()
}
