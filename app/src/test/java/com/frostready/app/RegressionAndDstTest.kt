package com.frostready.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.MaintenanceDraft
import com.frostready.app.data.repository.SqliteFrostRepository
import com.frostready.app.data.repository.SupplyDraft
import com.frostready.app.data.repository.TaskDraft
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.reminders.AlarmScheduler
import com.frostready.app.reminders.NotificationHelper
import com.frostready.app.reminders.ReminderBootAndTimeReceiver
import com.frostready.app.reminders.ReminderItem
import com.frostready.app.reminders.ReminderLedgerDao
import com.frostready.app.reminders.ReminderPlanner
import com.frostready.app.reminders.ReminderPreferences
import com.frostready.app.reminders.ReminderReconciler
import com.frostready.app.reminders.ReminderSettings
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.screens.AppScreenState
import com.frostready.app.ui.screens.ChecklistAndTaskScreens
import com.frostready.app.ui.screens.DashboardAndOverviewScreens
import com.frostready.app.ui.screens.EntryScreens
import com.frostready.app.ui.screens.InventoryAndMaintenanceScreens
import com.frostready.app.ui.screens.ScreenActions
import com.frostready.app.ui.screens.ScreenRenderContext
import com.frostready.app.ui.screens.SearchScreen
import com.frostready.app.ui.screens.SettingsAndInfoScreens
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.WinterThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RegressionAndDstTest {

    private class NoOpActions : ScreenActions {
        override fun navigate(route: ScreenRoute) = Unit
        override fun openCategoryChecklist(category: ReadinessCategory) = Unit
        override fun finishOnboarding(fromSettings: Boolean) = Unit
        override fun updateTaskFilters(query: String, category: ReadinessCategory?, status: TaskStatusFilter) = Unit
        override fun showAddTaskDialog(defaultCategory: ReadinessCategory?) = Unit
        override fun showEditTaskDialog(task: WinterTask) = Unit
        override fun toggleTaskDone(task: WinterTask) = Unit
        override fun deleteTask(task: WinterTask) = Unit
        override fun updateSupplyFilters(query: String, filter: SupplyFilter) = Unit
        override fun showAddSupplyDialog() = Unit
        override fun showEditSupplyDialog(item: SupplyItem) = Unit
        override fun deleteSupply(item: SupplyItem) = Unit
        override fun updateMaintenanceFilters(query: String, category: MaintenanceCategory?, filter: MaintenanceFilter) = Unit
        override fun showAddMaintenanceDialog() = Unit
        override fun showEditMaintenanceDialog(record: MaintenanceRecord) = Unit
        override fun toggleMaintenanceDone(record: MaintenanceRecord) = Unit
        override fun deleteMaintenance(record: MaintenanceRecord) = Unit
        override fun updateGlobalSearchQuery(query: String) = Unit
        override fun setRemindersEnabled(enabled: Boolean) = Unit
        override fun saveReminderTiming(upcomingDays: Int, expiryDays: Int, hour: Int, minute: Int) = Unit
        override fun requestNotificationPermission() = Unit
        override fun openSystemNotificationSettings() = Unit
        override fun refreshRemindersNow() = Unit
        override fun setThemeMode(mode: ThemeMode) = Unit
        override fun setWinterTheme(id: WinterThemeId) = Unit
        override fun setLocaleMode(mode: LocaleMode) = Unit
        override fun exportBackup() = Unit
        override fun importBackup() = Unit
        override fun clearAllLocalData() = Unit
        override fun openExternalUri(uriString: String) = Unit
    }

    private class FailingNotificationHelper(context: Context) : NotificationHelper(context) {
        override fun hasRuntimePermission(): Boolean = true
        override fun areNotificationsAllowed(): Boolean = true
        override fun notifyItem(item: ReminderItem): Boolean {
            throw IllegalStateException("Simulated notification channel failure")
        }
        override fun notifySummary(count: Int, primaryTabKey: String): Boolean {
            throw IllegalStateException("Simulated summary failure")
        }
        override fun cancelByKey(reminderKey: String) = Unit
        override fun cancelSummary() = Unit
    }

    private class CapturingAlarmScheduler : AlarmScheduler {
        var lastTriggerMs: Long? = null
        override fun scheduleDailyCheck(triggerAtEpochMs: Long) { lastTriggerMs = triggerAtEpochMs }
        override fun cancelDailyCheck() { lastTriggerMs = null }
    }

    @Test
    fun reminderPlanner_handlesSpringForwardAndFallBackDstSafely() {
        // US spring-forward: 2026-03-08 02:00 jumps to 03:00 in America/New_York
        val nyZone = ZoneId.of("America/New_York")
        val nySettings = ReminderSettings(enabled = true, dailyCheckHour = 2, dailyCheckMinute = 30)
        val beforeSpringGap = Instant.parse("2026-03-08T06:00:00Z").toEpochMilli() // 01:00 EST
        val springTrigger = ReminderPlanner.computeNextTriggerMillis(beforeSpringGap, nySettings, nyZone)
        assertTrue("Spring-forward trigger must be strictly in the future", springTrigger > beforeSpringGap)

        // US fall-back: 2026-11-01 01:00-02:00 repeats in America/New_York
        val fallSettings = ReminderSettings(enabled = true, dailyCheckHour = 1, dailyCheckMinute = 30)
        val beforeFallBack = Instant.parse("2026-11-01T04:30:00Z").toEpochMilli() // 00:30 EDT
        val fallTrigger = ReminderPlanner.computeNextTriggerMillis(beforeFallBack, fallSettings, nyZone)
        assertTrue("Fall-back trigger must be strictly in the future", fallTrigger > beforeFallBack)

        // Europe DST: 2026-03-29 01:00 jumps to 02:00 in Europe/London
        val londonZone = ZoneId.of("Europe/London")
        val londonSettings = ReminderSettings(enabled = true, dailyCheckHour = 1, dailyCheckMinute = 30)
        val beforeLondonGap = Instant.parse("2026-03-29T00:30:00Z").toEpochMilli()
        val londonTrigger = ReminderPlanner.computeNextTriggerMillis(beforeLondonGap, londonSettings, londonZone)
        assertTrue("London DST trigger must be strictly in the future", londonTrigger > beforeLondonGap)
    }

    @Test
    fun reconciler_survivesNotificationExceptionAndReportsError() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "reconcile_err_${System.nanoTime()}.db"
        val dbFile = ctx.getDatabasePath(dbName)
        val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
        val db = FrostDatabase(ctx, clock = clock, dbName = dbName)
        val repo = SqliteFrostRepository(db, clock = clock)
        val prefs = ReminderPreferences(ctx)
        prefs.setEnabled(true)

        try {
            repo.saveTask(TaskDraft(title = "Upcoming check", category = ReadinessCategory.HEATING, dueDate = "2026-12-16"))
            val reconciler = ReminderReconciler(
                repository = repo,
                ledgerDao = ReminderLedgerDao(db),
                preferences = prefs,
                notificationHelper = FailingNotificationHelper(ctx),
                alarmScheduler = CapturingAlarmScheduler(),
                clock = clock
            )
            val result = reconciler.reconcile(allowNotifyNow = true)
            assertTrue("Expected errorOccurred=true when notification service throws", result.errorOccurred)
            assertEquals(1, result.activeItemCount)
            assertEquals(0, result.notifiedCount)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun activityLog_isCappedAt200EntriesAfterHeavyWrites() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "cap_log_${System.nanoTime()}.db"
        val dbFile = ctx.getDatabasePath(dbName)
        val db = FrostDatabase(ctx, dbName = dbName)
        val repo = SqliteFrostRepository(db)
        try {
            for (i in 1..225) {
                repo.saveTask(TaskDraft(title = "Load task $i", category = ReadinessCategory.HOME_PREP))
            }
            val count = db.readableDatabase.rawQuery("SELECT COUNT(*) FROM activity_log", null).use { c ->
                c.moveToFirst()
                c.getInt(0)
            }
            assertTrue("activity_log must stay capped <= 200 entries, actual=$count", count <= 200)
            assertEquals(24 + 225, repo.getTasks().size)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun bootAndTimeReceiver_safelyIgnoresDisallowedActions() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val receiver = ReminderBootAndTimeReceiver()
        // Disallowed/untrusted action must be ignored safely without throwing
        receiver.onReceive(ctx, Intent("com.example.UNTRUSTED_ACTION"))
        // Null-action intent must be ignored safely without throwing
        receiver.onReceive(ctx, Intent())
        assertFalse("Untrusted action should not be allowlisted", "com.example.UNTRUSTED_ACTION" in ReminderBootAndTimeReceiver.ALLOWED_ACTIONS)
    }

    @Test
    fun all23Screens_renderPopulatedAndEmptyStatesInBothLocalesWithA11yChecks() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val locales = listOf(Locale("en", "IN"), Locale("ru", "RU"))
        val dbName = "ui_regression_${System.nanoTime()}.db"
        val dbFile = base.getDatabasePath(dbName)
        val db = FrostDatabase(base, dbName = dbName)
        val repo = SqliteFrostRepository(db)

        val supply = (repo.saveSupply(
            SupplyDraft("Emergency water", "10", SupplyUnit.L, "5", ReadinessCategory.FOOD_WATER, "2027-01-10", "Cool shelf")
        ) as AppResult.Success).value
        val maint = (repo.saveMaintenance(
            MaintenanceDraft("Boiler pressure check", MaintenanceCategory.HEATING, "2026-12-20", null, false, "90", "Check valve")
        ) as AppResult.Success).value
        val task = (repo.saveTask(
            TaskDraft(
                title = "Seal balcony door",
                description = "Check weatherstrip",
                category = ReadinessCategory.WINDOWS_DOORS,
                subcategory = "Seals",
                priority = TaskPriority.HIGH,
                dueDate = "2026-12-10",
                notes = "Use silicone tape",
                linkedSupplyId = supply.id,
                linkedMaintenanceId = maint.id
            )
        ) as AppResult.Success).value

        val populatedState = AppScreenState(
            snapshot = repo.getDashboardSnapshot(),
            tasks = repo.getTasks(),
            supplies = repo.getSupplies(),
            maintenance = repo.getMaintenance(),
            activityCount = repo.getRecentActivity(200).size,
            reminderSettings = ReminderSettings(enabled = true),
            activeReminderCount = 2,
            themeMode = ThemeMode.LIGHT,
            winterThemeId = WinterThemeId.RUSSIAN_WINTER_CLASSIC,
            localeMode = LocaleMode.EN_IN
        )
        val emptyState = AppScreenState(
            snapshot = repo.getDashboardSnapshot().copy(
                overallReadinessPercent = 0,
                taskCompletionPercent = 0,
                inventoryHealthPercent = 0,
                maintenanceReadinessPercent = 0,
                tasksActive = false,
                inventoryActive = false,
                maintenanceActive = false,
                totalTasks = 0,
                completedTasks = 0,
                pendingTasks = 0,
                overdueTasks = 0,
                recentActivity = emptyList()
            ),
            tasks = emptyList(),
            supplies = emptyList(),
            maintenance = emptyList(),
            activityCount = 0
        )

        val capturedSettingsLabels = mutableMapOf<Locale, String>()

        try {
            for (loc in locales) {
                val cfg = Configuration(base.resources.configuration)
                cfg.setLocale(loc)
                val ctx = base.createConfigurationContext(cfg)
                val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
                val actions = NoOpActions()

                // Standalone entry screens
                val splash = EntryScreens.buildSplash(ctx, palette)
                assertTrue("Splash should render content", countViews(splash) >= 2)
                val onboarding = EntryScreens.buildOnboarding(ctx, palette, 0, false, {}, {})
                assertA11ySanity("Onboarding[$loc]", onboarding)

                for ((label, st) in listOf("populated" to populatedState, "empty" to emptyState)) {
                    val rc = ScreenRenderContext(ctx, palette, st, actions)
                    val renderers: List<Pair<String, (LinearLayout) -> Unit>> = listOf(
                        "Dashboard" to { DashboardAndOverviewScreens.renderDashboard(rc, it) },
                        "ReadinessOverview" to { DashboardAndOverviewScreens.renderReadinessOverview(rc, it) },
                        "Categories" to { DashboardAndOverviewScreens.renderCategories(rc, it) },
                        "ProgressStats" to { DashboardAndOverviewScreens.renderProgressStats(rc, it) },
                        "Checklist" to { ChecklistAndTaskScreens.renderChecklist(rc, it) },
                        "TaskDetail" to { ChecklistAndTaskScreens.renderTaskDetail(rc, it, task.id) },
                        "Inventory" to { InventoryAndMaintenanceScreens.renderInventory(rc, it) },
                        "InventoryDetail" to { InventoryAndMaintenanceScreens.renderInventoryDetail(rc, it, supply.id) },
                        "Maintenance" to { InventoryAndMaintenanceScreens.renderMaintenance(rc, it) },
                        "MaintenanceDetail" to { InventoryAndMaintenanceScreens.renderMaintenanceDetail(rc, it, maint.id) },
                        "Search" to { SearchScreen.render(rc, it) },
                        "Settings" to { SettingsAndInfoScreens.renderSettings(rc, it) },
                        "ReminderSettings" to { SettingsAndInfoScreens.renderReminderSettings(rc, it) },
                        "ThemeSettings" to { SettingsAndInfoScreens.renderThemeSettings(rc, it) },
                        "LanguageSettings" to { SettingsAndInfoScreens.renderLanguageSettings(rc, it) },
                        "PrivacyPolicy" to { SettingsAndInfoScreens.renderPrivacyPolicy(rc, it) },
                        "DataManagement" to { SettingsAndInfoScreens.renderDataManagement(rc, it) },
                        "AccessibilitySettings" to { SettingsAndInfoScreens.renderAccessibilitySettings(rc, it) },
                        "AccessibilityStatement" to { SettingsAndInfoScreens.renderAccessibilityStatement(rc, it) },
                        "About" to { SettingsAndInfoScreens.renderAbout(rc, it) },
                        "Help" to { SettingsAndInfoScreens.renderHelp(rc, it) }
                    )

                    for ((name, renderFn) in renderers) {
                        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                        renderFn(root)
                        assertTrue("$name[$loc/$label] rendered empty container", root.childCount > 0)
                        assertA11ySanity("$name[$loc/$label]", root)
                        if (name == "Settings" && label == "populated") {
                            capturedSettingsLabels[loc] = collectText(root)
                        }
                    }
                }
            }

            // Verify English and Russian actually render localized text
            val enText = capturedSettingsLabels[Locale("en", "IN")].orEmpty()
            val ruText = capturedSettingsLabels[Locale("ru", "RU")].orEmpty()
            assertNotEquals("Settings text should differ between en-IN and ru-RU", enText, ruText)
            assertTrue("Russian Settings should contain Cyrillic", ruText.any { it in '\u0400'..'\u04FF' })
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun all20Themes_renderDashboardThemeSettingsAndPrivacyInAllModes() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "theme_regression_${System.nanoTime()}.db"
        val dbFile = ctx.getDatabasePath(dbName)
        val db = FrostDatabase(ctx, dbName = dbName)
        val repo = SqliteFrostRepository(db)
        val baseState = AppScreenState(
            snapshot = repo.getDashboardSnapshot(),
            tasks = repo.getTasks(),
            supplies = repo.getSupplies(),
            maintenance = repo.getMaintenance()
        )
        val actions = NoOpActions()

        try {
            val modes = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.HIGH_CONTRAST)
            for (themeId in WinterThemeId.entries) {
                for (mode in modes) {
                    val palette = FrostTheme.resolve(ctx, mode, themeId)
                    val rc = ScreenRenderContext(ctx, palette, baseState.copy(themeMode = mode, winterThemeId = themeId), actions)
                    val dash = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                    DashboardAndOverviewScreens.renderDashboard(rc, dash)
                    assertTrue("Dashboard[$themeId/$mode] empty", dash.childCount > 0)

                    val themes = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                    SettingsAndInfoScreens.renderThemeSettings(rc, themes)
                    assertTrue("ThemeSettings[$themeId/$mode] empty", themes.childCount > 0)

                    val privacy = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                    SettingsAndInfoScreens.renderPrivacyPolicy(rc, privacy)
                    assertTrue("PrivacyPolicy[$themeId/$mode] empty", privacy.childCount > 0)
                }
            }
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    private fun countViews(v: View): Int =
        if (v is ViewGroup) 1 + (0 until v.childCount).sumOf { countViews(v.getChildAt(it)) } else 1

    private fun collectText(v: View): String = buildString {
        if (v is TextView && !v.text.isNullOrBlank()) append(v.text).append(' ')
        if (v is ViewGroup) {
            for (i in 0 until v.childCount) append(collectText(v.getChildAt(i)))
        }
    }

    private fun assertA11ySanity(screen: String, view: View) {
        val min48Px = FrostTheme.dp(view.context, 48)
        when (view) {
            is ImageButton -> {
                assertTrue(
                    "$screen ImageButton missing contentDescription",
                    !view.contentDescription.isNullOrBlank()
                )
                assertTrue(
                    "$screen ImageButton minHeight < 48dp (${view.minimumHeight} < $min48Px)",
                    view.minimumHeight >= min48Px
                )
            }
            is Button -> {
                assertTrue(
                    "$screen Button missing text and contentDescription",
                    !view.text.isNullOrBlank() || !view.contentDescription.isNullOrBlank()
                )
                assertTrue(
                    "$screen Button minHeight < 48dp (${view.minimumHeight} < $min48Px)",
                    view.minimumHeight >= min48Px
                )
            }
            is EditText -> {
                assertTrue(
                    "$screen EditText missing accessible label/hint/description",
                    !view.contentDescription.isNullOrBlank() || !view.hint.isNullOrBlank()
                )
                assertTrue(
                    "$screen EditText minHeight < 48dp (${view.minimumHeight} < $min48Px)",
                    view.minimumHeight >= min48Px
                )
            }
            is Spinner -> {
                assertTrue(
                    "$screen Spinner missing contentDescription",
                    !view.contentDescription.isNullOrBlank()
                )
                assertTrue(
                    "$screen Spinner minHeight < 48dp (${view.minimumHeight} < $min48Px)",
                    view.minimumHeight >= min48Px
                )
            }
            is ImageView -> {
                if (view.importantForAccessibility != View.IMPORTANT_FOR_ACCESSIBILITY_NO && view.isClickable) {
                    assertTrue(
                        "$screen clickable ImageView missing contentDescription",
                        !view.contentDescription.isNullOrBlank()
                    )
                }
            }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                assertA11ySanity(screen, view.getChildAt(i))
            }
        }
    }
}
