package com.frostready.app.ui.navigation

import com.frostready.app.domain.model.ReadinessCategory

/**
 * Type-safe routes covering all required FrostReady Phase 2 screens.
 */
sealed class ScreenRoute {
    // Entry flows
    data object Splash : ScreenRoute()
    data class Onboarding(val fromSettings: Boolean = false) : ScreenRoute()

    // Top-level navigation destinations
    data object Dashboard : ScreenRoute()
    data object Checklist : ScreenRoute()
    data object Inventory : ScreenRoute()
    data object Maintenance : ScreenRoute()
    data object Categories : ScreenRoute()

    // Secondary detail & overview screens
    data object ReadinessOverview : ScreenRoute()
    data class TaskDetail(val taskId: Long) : ScreenRoute()
    data class InventoryDetail(val supplyId: Long) : ScreenRoute()
    data class MaintenanceDetail(val recordId: Long) : ScreenRoute()
    data object ProgressStats : ScreenRoute()
    data object Search : ScreenRoute()

    // Settings, preferences, legal & help
    data object Settings : ScreenRoute()
    data object ReminderSettings : ScreenRoute()
    data object ThemeSettings : ScreenRoute()
    data object LanguageSettings : ScreenRoute()
    data object PrivacyPolicy : ScreenRoute()
    data object DataManagement : ScreenRoute()
    data object AccessibilitySettings : ScreenRoute()
    data object AccessibilityStatement : ScreenRoute()
    data object About : ScreenRoute()
    data object Help : ScreenRoute()

    val isTopLevel: Boolean
        get() = this is Dashboard || this is Checklist || this is Inventory ||
            this is Maintenance || this is Categories

    val showsShellChrome: Boolean
        get() = this !is Splash && this !is Onboarding

    val activeTabIndex: Int
        get() = when (this) {
            Dashboard, ReadinessOverview, ProgressStats -> 0
            Checklist, is TaskDetail -> 1
            Inventory, is InventoryDetail -> 2
            Maintenance, is MaintenanceDetail -> 3
            Categories -> 4
            else -> -1
        }
}

/**
 * Simple in-memory route state holder preserving optional category filter across transitions.
 */
class NavigationState {
    var current: ScreenRoute = ScreenRoute.Splash
        private set
    private val backStack = ArrayDeque<ScreenRoute>()

    var pendingCategoryFilter: ReadinessCategory? = null

    fun resetTo(route: ScreenRoute) {
        backStack.clear()
        current = route
    }

    fun navigateTo(route: ScreenRoute) {
        if (current == route) return
        if (route.isTopLevel) {
            backStack.clear()
            if (route != ScreenRoute.Dashboard) {
                backStack.addLast(ScreenRoute.Dashboard)
            }
        } else if (current !is ScreenRoute.Splash) {
            backStack.addLast(current)
        }
        current = route
    }

    fun canGoBack(): Boolean = backStack.isNotEmpty()

    fun popBack(): Boolean {
        if (backStack.isEmpty()) return false
        current = backStack.removeLast()
        return true
    }

    fun serializeKey(): String = when (val r = current) {
        ScreenRoute.Splash -> "splash"
        is ScreenRoute.Onboarding -> "onboarding:${r.fromSettings}"
        ScreenRoute.Dashboard -> "dashboard"
        ScreenRoute.Checklist -> "checklist"
        ScreenRoute.Inventory -> "inventory"
        ScreenRoute.Maintenance -> "maintenance"
        ScreenRoute.Categories -> "categories"
        ScreenRoute.ReadinessOverview -> "readiness_overview"
        is ScreenRoute.TaskDetail -> "task_detail:${r.taskId}"
        is ScreenRoute.InventoryDetail -> "inventory_detail:${r.supplyId}"
        is ScreenRoute.MaintenanceDetail -> "maintenance_detail:${r.recordId}"
        ScreenRoute.ProgressStats -> "progress_stats"
        ScreenRoute.Search -> "search"
        ScreenRoute.Settings -> "settings"
        ScreenRoute.ReminderSettings -> "reminder_settings"
        ScreenRoute.ThemeSettings -> "theme_settings"
        ScreenRoute.LanguageSettings -> "language_settings"
        ScreenRoute.PrivacyPolicy -> "privacy_policy"
        ScreenRoute.DataManagement -> "data_management"
        ScreenRoute.AccessibilitySettings -> "accessibility_settings"
        ScreenRoute.AccessibilityStatement -> "accessibility_statement"
        ScreenRoute.About -> "about"
        ScreenRoute.Help -> "help"
    }

    companion object {
        fun fromSerializedKey(key: String?): ScreenRoute = when {
            key == null || key == "dashboard" -> ScreenRoute.Dashboard
            key == "splash" -> ScreenRoute.Splash
            key.startsWith("onboarding:") -> ScreenRoute.Onboarding(key.endsWith("true"))
            key == "checklist" -> ScreenRoute.Checklist
            key == "inventory" -> ScreenRoute.Inventory
            key == "maintenance" -> ScreenRoute.Maintenance
            key == "categories" -> ScreenRoute.Categories
            key == "readiness_overview" -> ScreenRoute.ReadinessOverview
            key.startsWith("task_detail:") -> key.substringAfter(':').toLongOrNull()
                ?.let { ScreenRoute.TaskDetail(it) } ?: ScreenRoute.Checklist
            key.startsWith("inventory_detail:") -> key.substringAfter(':').toLongOrNull()
                ?.let { ScreenRoute.InventoryDetail(it) } ?: ScreenRoute.Inventory
            key.startsWith("maintenance_detail:") -> key.substringAfter(':').toLongOrNull()
                ?.let { ScreenRoute.MaintenanceDetail(it) } ?: ScreenRoute.Maintenance
            key == "progress_stats" -> ScreenRoute.ProgressStats
            key == "search" -> ScreenRoute.Search
            key == "settings" -> ScreenRoute.Settings
            key == "reminder_settings" -> ScreenRoute.ReminderSettings
            key == "theme_settings" -> ScreenRoute.ThemeSettings
            key == "language_settings" -> ScreenRoute.LanguageSettings
            key == "privacy_policy" -> ScreenRoute.PrivacyPolicy
            key == "data_management" -> ScreenRoute.DataManagement
            key == "accessibility_settings" -> ScreenRoute.AccessibilitySettings
            key == "accessibility_statement" -> ScreenRoute.AccessibilityStatement
            key == "about" -> ScreenRoute.About
            key == "help" -> ScreenRoute.Help
            else -> ScreenRoute.Dashboard
        }
    }
}
