package com.frostready.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.MaintenanceDraft
import com.frostready.app.data.repository.SqliteFrostRepository
import com.frostready.app.data.repository.SupplyDraft
import com.frostready.app.data.repository.TaskDraft
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.validation.ValidationError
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
import java.time.ZoneOffset
import javax.xml.parsers.DocumentBuilderFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FrostDatabaseMigrationAndRepositoryTest {

    private val fixedClock: Clock = Clock.fixed(Instant.parse("2026-12-15T09:00:00Z"), ZoneOffset.UTC)

    @Test
    fun v1ToV2MigrationPreservesAllExistingRowsAndUserEdits() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // Create genuine V1 database matching original FrostReady schema
        val v1Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v1Db.version = 1
        v1Db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, due TEXT, done INTEGER NOT NULL DEFAULT 0)")
        v1Db.execSQL("CREATE TABLE supplies(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, quantity TEXT NOT NULL)")
        v1Db.execSQL("CREATE TABLE maintenance(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, date TEXT, notes TEXT)")

        v1Db.insert("tasks", null, ContentValues().apply {
            put("title", "Осмотрите систему отопления") // untouched V1 Russian default
            put("category", "Heating")
            put("due", "2026-12-10")
            put("done", 0)
        })
        v1Db.insert("tasks", null, ContentValues().apply {
            put("title", "Check shed padlock") // custom user task
            put("category", "Safety")
            put("due", "2026-12-20")
            put("done", 1)
        })
        v1Db.insert("supplies", null, ContentValues().apply {
            put("title", "Firewood")
            put("quantity", "2 packs")
        })
        v1Db.insert("supplies", null, ContentValues().apply {
            put("title", "Blanket")
            put("quantity", "")
        })
        v1Db.insert("maintenance", null, ContentValues().apply {
            put("title", "Boiler service")
            put("date", "2026-11-01")
            put("notes", "Signed by technician")
        })
        v1Db.close()

        // Open with V2 FrostDatabase -> triggers onUpgrade(1, 2)
        val v2Helper = FrostDatabase(context, clock = fixedClock, dbName = dbName)
        val repo = SqliteFrostRepository(v2Helper, clock = fixedClock)
        try {
            val tasks = repo.getTasks()
            // Both V1 rows preserved intact
            val legacyDefault = tasks.firstOrNull { it.title == "Осмотрите систему отопления" }
            assertNotNull(legacyDefault)
            assertEquals("default_task_1", legacyDefault?.seedKey)
            assertEquals("2026-12-10", legacyDefault?.dueDate)
            assertFalse(legacyDefault!!.done)
            assertEquals(TaskPriority.HIGH, legacyDefault.priority)

            val customTask = tasks.firstOrNull { it.title == "Check shed padlock" }
            assertNotNull(customTask)
            assertNull(customTask?.seedKey)
            assertTrue(customTask!!.done)
            assertEquals("2026-12-20", customTask.dueDate)

            // Phase 2 expanded starter tasks added once across remaining categories
            assertTrue(tasks.size >= 17)

            // Supplies preserved + numeric quantity extracted safely
            val supplies = repo.getSupplies()
            assertEquals(2, supplies.size)
            val firewood = supplies.first { it.title == "Firewood" }
            assertEquals("2 packs", firewood.quantityLabel)
            assertEquals(2.0, firewood.quantityValue, 0.0001)
            val blanket = supplies.first { it.title == "Blanket" }
            assertEquals(0.0, blanket.quantityValue, 0.0001)

            // Maintenance preserved + legacy date mapped to completedDate
            val maint = repo.getMaintenance()
            assertEquals(1, maint.size)
            assertEquals("2026-11-01", maint[0].completedDate)
            assertTrue(maint[0].done)
            assertEquals("Signed by technician", maint[0].notes)
        } finally {
            v2Helper.close()
            dbFile.delete()
        }
    }

    @Test
    fun repositoryCrudLinksFiltersAndRecurringMaintenancePersistAcrossReopen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "repo_test_${System.nanoTime()}.db"
        val dbFile = context.getDatabasePath(dbName)

        val helper1 = FrostDatabase(context, clock = fixedClock, dbName = dbName)
        val repo1 = SqliteFrostRepository(helper1, clock = fixedClock)
        val createdSupplyId: Long
        val createdMaintId: Long
        val createdTaskId: Long
        try {
            val supplyRes = repo1.saveSupply(
                SupplyDraft(
                    title = "Antifreeze",
                    quantityRaw = "1,5",
                    unit = SupplyUnit.L,
                    minQuantityRaw = "2",
                    category = ReadinessCategory.VEHICLE,
                    expiryDate = "2027-03-01",
                    notes = "Garage shelf"
                )
            )
            assertTrue(supplyRes is AppResult.Success)
            createdSupplyId = (supplyRes as AppResult.Success).value.id

            // Duplicate supply blocked
            val dupSupply = repo1.saveSupply(SupplyDraft(title = "  antifreeze ", quantityRaw = "3"))
            assertTrue(dupSupply is AppResult.Failure)
            assertEquals(ValidationError.DUPLICATE_SUPPLY, (dupSupply as AppResult.Failure).fieldError)

            // Recurring maintenance created & completed -> schedules next check atomically
            val maintRes = repo1.saveMaintenance(
                MaintenanceDraft(
                    title = "Clean furnace filter",
                    category = MaintenanceCategory.FILTER,
                    dueDate = "2026-12-10",
                    recurrenceRaw = "30",
                    notes = "MERV 11"
                )
            )
            assertTrue(maintRes is AppResult.Success)
            createdMaintId = (maintRes as AppResult.Success).value.id

            val completion = repo1.setMaintenanceDone(createdMaintId, true)
            assertTrue(completion is AppResult.Success)
            val next = (completion as AppResult.Success).value.nextScheduled
            assertNotNull(next)
            assertEquals("2027-01-14", next?.dueDate)
            assertFalse(next!!.done)

            // Task linked to both supply and maintenance
            val taskRes = repo1.saveTask(
                TaskDraft(
                    title = "Top up winter washer tank",
                    description = "Check hoses too",
                    category = ReadinessCategory.VEHICLE,
                    subcategory = "Fluids",
                    priority = TaskPriority.HIGH,
                    dueDate = "2026-12-12",
                    notes = "Use -30C fluid",
                    linkedSupplyId = createdSupplyId,
                    linkedMaintenanceId = createdMaintId
                )
            )
            assertTrue(taskRes is AppResult.Success)
            createdTaskId = (taskRes as AppResult.Success).value.id

            // Delete supply -> clears linked_supply_id safely without removing task
            assertTrue(repo1.deleteSupply(createdSupplyId) is AppResult.Success)
            val afterDeleteSupply = repo1.getTasks().first { it.id == createdTaskId }
            assertNull(afterDeleteSupply.linkedSupplyId)
            assertEquals(createdMaintId, afterDeleteSupply.linkedMaintenanceId)

            // Filter queries
            assertTrue(repo1.filterTasks(query = "washer", status = TaskStatusFilter.OVERDUE).any { it.id == createdTaskId })
            assertEquals(1, repo1.filterMaintenance(category = MaintenanceCategory.FILTER, filter = MaintenanceFilter.COMPLETED).size)
            assertEquals(0, repo1.filterSupplies(filter = SupplyFilter.LOW_STOCK).size)
        } finally {
            helper1.close()
        }

        // Reopen database to verify persistence across restarts
        val helper2 = FrostDatabase(context, clock = fixedClock, dbName = dbName)
        val repo2 = SqliteFrostRepository(helper2, clock = fixedClock)
        try {
            val snap = repo2.getDashboardSnapshot()
            assertTrue(snap.tasksActive)
            assertTrue(snap.maintenanceActive)
            assertEquals(24 + 1, snap.totalTasks) // 24 starter + 1 added task
            assertTrue(snap.overdueTasks >= 1)
            assertTrue(snap.recentActivity.isNotEmpty())
            assertTrue(snap.categoryProgress.size == 12)
        } finally {
            helper2.close()
            dbFile.delete()
        }
    }

    @Test
    fun stringResourcesHaveExactKeyParityAcrossAllLocales() {
        fun loadKeys(relativePath: String, tagName: String): Set<String> {
            val file = File(relativePath).takeIf { it.exists() }
                ?: File("../$relativePath")
            assertTrue("Missing resource file: $relativePath (cwd=${File(".").absolutePath})", file.exists())
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val nodes = doc.getElementsByTagName(tagName)
            val keys = mutableSetOf<String>()
            for (i in 0 until nodes.length) {
                val name = nodes.item(i).attributes.getNamedItem("name").nodeValue
                keys.add(name)
            }
            return keys
        }

        for (tag in listOf("string", "plurals")) {
            val defaultKeys = loadKeys("src/main/res/values/strings.xml", tag)
            val ruKeys = loadKeys("src/main/res/values-ru/strings.xml", tag)
            val enInKeys = loadKeys("src/main/res/values-en-rIN/strings.xml", tag)

            assertEquals("values vs values-ru $tag mismatch", defaultKeys, ruKeys)
            assertEquals("values vs values-en-rIN $tag mismatch", defaultKeys, enInKeys)
        }
    }
}
