package com.frostready.app.ui.screens

import android.content.Context
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.domain.model.DashboardSnapshot
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.reminders.ReminderSettings
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.WinterThemeId

/**
 * Shared read-only UI snapshot passed to screen renderers.
 */
data class AppScreenState(
    val snapshot: DashboardSnapshot? = null,
    val tasks: List<WinterTask> = emptyList(),
    val supplies: List<SupplyItem> = emptyList(),
    val maintenance: List<MaintenanceRecord> = emptyList(),
    val taskQuery: String = "",
    val taskCategoryFilter: ReadinessCategory? = null,
    val taskStatusFilter: TaskStatusFilter = TaskStatusFilter.ALL,
    val supplyQuery: String = "",
    val supplyFilter: SupplyFilter = SupplyFilter.ALL,
    val maintenanceQuery: String = "",
    val maintenanceCategoryFilter: MaintenanceCategory? = null,
    val maintenanceFilter: MaintenanceFilter = MaintenanceFilter.ALL,
    val globalSearchQuery: String = "",
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val activeReminderCount: Int = 0,
    val notificationsAllowed: Boolean = true,
    val hasNotificationPermission: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val winterThemeId: WinterThemeId = WinterThemeId.RUSSIAN_WINTER_CLASSIC,
    val localeMode: LocaleMode = LocaleMode.EN_IN,
    val dbHealthWarning: Boolean = false,
    val reminderBannerError: String? = null,
    val activityCount: Int = 0
)

/**
 * Callbacks invoked by screen modules and fulfilled by MainActivity.
 */
interface ScreenActions {
    fun navigate(route: ScreenRoute)
    fun openCategoryChecklist(category: ReadinessCategory)
    fun finishOnboarding(fromSettings: Boolean)

    // Tasks
    fun updateTaskFilters(query: String, category: ReadinessCategory?, status: TaskStatusFilter)
    fun showAddTaskDialog(defaultCategory: ReadinessCategory?)
    fun showEditTaskDialog(task: WinterTask)
    fun toggleTaskDone(task: WinterTask)
    fun deleteTask(task: WinterTask)

    // Supplies
    fun updateSupplyFilters(query: String, filter: SupplyFilter)
    fun showAddSupplyDialog()
    fun showEditSupplyDialog(item: SupplyItem)
    fun deleteSupply(item: SupplyItem)

    // Maintenance
    fun updateMaintenanceFilters(query: String, category: MaintenanceCategory?, filter: MaintenanceFilter)
    fun showAddMaintenanceDialog()
    fun showEditMaintenanceDialog(record: MaintenanceRecord)
    fun toggleMaintenanceDone(record: MaintenanceRecord)
    fun deleteMaintenance(record: MaintenanceRecord)

    // Search
    fun updateGlobalSearchQuery(query: String)

    // Reminders
    fun setRemindersEnabled(enabled: Boolean)
    fun saveReminderTiming(upcomingDays: Int, expiryDays: Int, hour: Int, minute: Int)
    fun requestNotificationPermission()
    fun openSystemNotificationSettings()
    fun refreshRemindersNow()

    // Preferences
    fun setThemeMode(mode: ThemeMode)
    fun setWinterTheme(id: WinterThemeId)
    fun setLocaleMode(mode: LocaleMode)

    // Data management & publisher links
    fun exportBackup()
    fun importBackup()
    fun clearAllLocalData()
    fun openExternalUri(uriString: String)
}

data class ScreenRenderContext(
    val context: Context,
    val palette: FrostPalette,
    val state: AppScreenState,
    val actions: ScreenActions
)
