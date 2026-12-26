package com.frostready.app

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.data.backup.BackupParseResult
import com.frostready.app.data.backup.BackupPreferences
import com.frostready.app.data.backup.FrostReadyBackup
import com.frostready.app.data.backup.LocalBackupManager
import com.frostready.app.data.backup.RestoreMode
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
import com.frostready.app.reminders.ReminderSettings
import com.frostready.app.ui.navigation.NavigationState
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.WinterThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BackupAndPrivacyTest {

    @Test
    fun backupJson_roundTripsAllEntitiesAndPreferences() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = FrostDatabase(ctx, dbName = "backup_roundtrip.db")
        val repo = SqliteFrostRepository(db)

        val supply = (repo.saveSupply(
            SupplyDraft(
                title = "Wood pellets",
                quantityRaw = "12.5",
                unit = SupplyUnit.KG,
                minQuantityRaw = "5",
                category = ReadinessCategory.HEATING,
                expiryDate = "2027-03-01",
                notes = "Keep dry"
            )
        ) as AppResult.Success).value

        val maint = (repo.saveMaintenance(
            MaintenanceDraft(
                title = "Chimney sweep",
                category = MaintenanceCategory.HEATING,
                dueDate = "2026-11-15",
                recurrenceRaw = "180",
                notes = "Annual check"
            )
        ) as AppResult.Success).value

        repo.saveTask(
            TaskDraft(
                title = "Stack firewood",
                description = "Under shelter",
                category = ReadinessCategory.HEATING,
                subcategory = "Fuel",
                priority = TaskPriority.HIGH,
                dueDate = "2026-11-01",
                notes = "Dry birch",
                linkedSupplyId = supply.id,
                linkedMaintenanceId = maint.id
            )
        )

        val prefs = BackupPreferences(
            themeMode = ThemeMode.DARK,
            winterThemeId = WinterThemeId.TAIGA_FOREST,
            localeMode = LocaleMode.RU_RU,
            onboardingCompleted = true
        )
        val reminderSettings = ReminderSettings(
            enabled = true,
            upcomingDaysBefore = 5,
            expiryDaysBefore = 10,
            dailyCheckHour = 8,
            dailyCheckMinute = 30
        )

        val snapshot = repo.createBackupSnapshot(prefs, reminderSettings)
        val json = LocalBackupManager.toJson(snapshot)
        val parsed = LocalBackupManager.parseJson(json)

        assertTrue(parsed is BackupParseResult.Success)
        val restored = (parsed as BackupParseResult.Success).backup
        assertEquals(FrostReadyBackup.FORMAT_ID, restored.format)
        assertEquals(FrostReadyBackup.SCHEMA_VERSION, restored.schemaVersion)
        assertEquals(snapshot.tasks.size, restored.tasks.size)
        assertEquals(snapshot.supplies.size, restored.supplies.size)
        assertEquals(snapshot.maintenance.size, restored.maintenance.size)
        assertEquals(prefs, restored.preferences)
        assertEquals(reminderSettings, restored.reminderSettings)
        assertTrue(restored.tasks.any { it.title == "Stack firewood" && it.linkedSupplyId == supply.id && it.linkedMaintenanceId == maint.id })
        db.close()
    }

    @Test
    fun backupJson_rejectsInvalidEmptyWrongFormatVersionOrOversized() {
        assertEquals("EMPTY_FILE", (LocalBackupManager.parseJson("   ") as BackupParseResult.Error).reason)
        assertEquals("MALFORMED_JSON", (LocalBackupManager.parseJson("{not-json") as BackupParseResult.Error).reason)
        assertEquals(
            "INVALID_FORMAT",
            (LocalBackupManager.parseJson("""{"format":"other_app","schemaVersion":1}""") as BackupParseResult.Error).reason
        )
        assertEquals(
            "UNSUPPORTED_VERSION",
            (LocalBackupManager.parseJson("""{"format":"frostready_backup","schemaVersion":99}""") as BackupParseResult.Error).reason
        )
        val huge = " ".repeat(FrostReadyBackup.MAX_IMPORT_BYTES + 10)
        assertEquals("EMPTY_FILE", (LocalBackupManager.parseJson(huge) as BackupParseResult.Error).reason)
        val hugeNonBlank = "a".repeat(FrostReadyBackup.MAX_IMPORT_BYTES + 10)
        assertEquals("FILE_TOO_LARGE", (LocalBackupManager.parseJson(hugeNonBlank) as BackupParseResult.Error).reason)
    }

    @Test
    fun importBackup_mergePreservesExistingSkipsDuplicatesAndRemapsLinks() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val sourceDb = FrostDatabase(ctx, dbName = "backup_src.db")
        val sourceRepo = SqliteFrostRepository(sourceDb)
        val srcSupply = (sourceRepo.saveSupply(
            SupplyDraft("Emergency salt", "4", SupplyUnit.KG, "1", ReadinessCategory.OUTDOOR, null, "")
        ) as AppResult.Success).value
        val srcMaint = (sourceRepo.saveMaintenance(
            MaintenanceDraft("Inspect roof", MaintenanceCategory.CUSTOM, "2026-12-01", null, false, "365", "")
        ) as AppResult.Success).value
        sourceRepo.saveTask(
            TaskDraft(
                title = "Ice-proof driveway",
                description = "",
                category = ReadinessCategory.OUTDOOR,
                subcategory = "",
                priority = TaskPriority.HIGH,
                dueDate = "2026-12-05",
                notes = "",
                linkedSupplyId = srcSupply.id,
                linkedMaintenanceId = srcMaint.id
            )
        )
        val backup = sourceRepo.createBackupSnapshot(null, null)
        sourceDb.close()

        val targetDb = FrostDatabase(ctx, dbName = "backup_target_merge.db")
        val targetRepo = SqliteFrostRepository(targetDb)
        targetRepo.saveSupply(
            SupplyDraft("Existing candles", "6", SupplyUnit.PCS, "2", ReadinessCategory.SUPPLIES, null, "")
        )

        val firstMerge = targetRepo.importBackup(backup, RestoreMode.MERGE)
        assertTrue(firstMerge is AppResult.Success)
        val s1 = (firstMerge as AppResult.Success).value
        assertEquals(1, s1.tasksImported) // Starter tasks already present are skipped as duplicates
        assertEquals(1, s1.suppliesImported)
        assertEquals(1, s1.maintenanceImported)
        assertTrue(s1.skippedDuplicates > 0)

        val insertedTask = targetRepo.getTasks().first { it.title == "Ice-proof driveway" }
        val insertedSupply = targetRepo.getSupplies().first { it.title == "Emergency salt" }
        val insertedMaint = targetRepo.getMaintenance().first { it.title == "Inspect roof" }
        assertEquals(insertedSupply.id, insertedTask.linkedSupplyId)
        assertEquals(insertedMaint.id, insertedTask.linkedMaintenanceId)
        assertTrue(targetRepo.getSupplies().any { it.title == "Existing candles" })

        // Second identical merge skips everything cleanly
        val secondMerge = (targetRepo.importBackup(backup, RestoreMode.MERGE) as AppResult.Success).value
        assertEquals(0, secondMerge.tasksImported)
        assertEquals(0, secondMerge.suppliesImported)
        assertEquals(0, secondMerge.maintenanceImported)
        targetDb.close()
    }

    @Test
    fun importBackup_replaceAndClearAllDataWorkAtomically() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = FrostDatabase(ctx, dbName = "backup_replace_clear.db")
        val repo = SqliteFrostRepository(db)
        repo.saveSupply(SupplyDraft("Old item", "1", SupplyUnit.PCS, "0", ReadinessCategory.SUPPLIES, null, ""))
        val backup = LocalBackupManager.parseJson(
            """
            {
              "format": "frostready_backup",
              "schemaVersion": 1,
              "tasks": [{"id": 10, "title": "Restored task", "category": "Heating", "priority": "high", "done": true}],
              "supplies": [{"id": 20, "title": "Restored water", "quantityValue": 10, "unit": "l", "category": "Food"}],
              "maintenance": [{"id": 30, "title": "Restored boiler check", "category": "heating_system"}],
              "activityLog": [{"entityType": "task", "action": "created", "summary": "Test entry", "timestamp": 123456}]
            }
            """.trimIndent()
        )
        val parsed = (backup as BackupParseResult.Success).backup

        val res = (repo.importBackup(parsed, RestoreMode.REPLACE) as AppResult.Success).value
        assertEquals(1, res.tasksImported)
        assertEquals(1, res.suppliesImported)
        assertEquals(1, res.maintenanceImported)
        assertEquals(listOf("Restored task"), repo.getTasks().map { it.title })
        assertEquals(listOf("Restored water"), repo.getSupplies().map { it.title })
        assertEquals(listOf("Restored boiler check"), repo.getMaintenance().map { it.title })

        val clearRes = repo.clearAllData()
        assertTrue(clearRes is AppResult.Success)
        assertTrue(repo.getTasks().isEmpty())
        assertTrue(repo.getSupplies().isEmpty())
        assertTrue(repo.getMaintenance().isEmpty())
        assertTrue(repo.getRecentActivity(20).isEmpty())
        db.close()
    }

    @Test
    fun privacyPolicy_has20SectionsAndExactPublisherContactsInBothLocales() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val locales = listOf(Locale("en", "IN"), Locale("ru", "RU"))
        val requiredHeadings = listOf(
            R.string.privacy_h1, R.string.privacy_h2, R.string.privacy_h3, R.string.privacy_h4,
            R.string.privacy_h5, R.string.privacy_h6, R.string.privacy_h7, R.string.privacy_h8,
            R.string.privacy_h9, R.string.privacy_h10, R.string.privacy_h11, R.string.privacy_h12,
            R.string.privacy_h13, R.string.privacy_h14, R.string.privacy_h15, R.string.privacy_h16,
            R.string.privacy_h17, R.string.privacy_h18, R.string.privacy_h19, R.string.privacy_h20
        )
        val requiredBodies = listOf(
            R.string.privacy_p1, R.string.privacy_p2, R.string.privacy_p3, R.string.privacy_p4,
            R.string.privacy_p5, R.string.privacy_p6, R.string.privacy_p7, R.string.privacy_p8,
            R.string.privacy_p9, R.string.privacy_p10, R.string.privacy_p11, R.string.privacy_p12,
            R.string.privacy_p13, R.string.privacy_p14, R.string.privacy_p15, R.string.privacy_p16,
            R.string.privacy_p17, R.string.privacy_p18, R.string.privacy_p19, R.string.privacy_p20
        )

        for (loc in locales) {
            val cfg = Configuration(base.resources.configuration)
            cfg.setLocale(loc)
            val ctx = base.createConfigurationContext(cfg)
            for (resId in requiredHeadings + requiredBodies) {
                assertTrue("Blank string for $loc res=$resId", ctx.getString(resId).isNotBlank())
            }
            val p20 = ctx.getString(R.string.privacy_p20)
            val aboutPub = ctx.getString(R.string.about_publisher_body)
            for (text in listOf(p20, aboutPub)) {
                assertTrue(text.contains("Er. Tapan Jatakia"))
                assertTrue(text.contains("cyber.litigation.advisor@gmail.com"))
                assertTrue(text.contains("+91 9664332984"))
                assertTrue(text.contains("https://linktr.ee/ertapanjatakia"))
            }
            // Honest non-encryption disclosure must remain in section 16
            val p16 = ctx.getString(R.string.privacy_p16).lowercase(Locale.ROOT)
            assertTrue(p16.contains("frostready.db"))
            assertTrue(p16.contains("not") || p16.contains("не"))
            // Clearing/uninstalling does not delete exported files
            val p14 = ctx.getString(R.string.privacy_p14).lowercase(Locale.ROOT)
            assertTrue(p14.contains("not") || p14.contains("не"))
        }

        // Route serialization round-trip for DataManagement
        val nav = NavigationState()
        nav.navigateTo(ScreenRoute.DataManagement)
        val key = nav.serializeKey()
        assertEquals("data_management", key)
        assertEquals(ScreenRoute.DataManagement, NavigationState.fromSerializedKey(key))
        assertNotNull(base.getString(R.string.data_mgmt_export_warning_body))
    }
}
