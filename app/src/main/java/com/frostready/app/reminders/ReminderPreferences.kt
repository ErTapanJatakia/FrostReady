package com.frostready.app.reminders

import android.content.Context

class ReminderPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ReminderSettings = ReminderSettings(
        enabled = prefs.getBoolean(KEY_ENABLED, true),
        upcomingDaysBefore = prefs.getInt(KEY_UPCOMING_DAYS, 3).coerceIn(0, 30),
        expiryDaysBefore = prefs.getInt(KEY_EXPIRY_DAYS, 14).coerceIn(1, 90),
        dailyCheckHour = prefs.getInt(KEY_CHECK_HOUR, 9).coerceIn(0, 23),
        dailyCheckMinute = prefs.getInt(KEY_CHECK_MINUTE, 0).coerceIn(0, 59)
    )

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun setTiming(upcomingDaysBefore: Int, expiryDaysBefore: Int, hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_UPCOMING_DAYS, upcomingDaysBefore.coerceIn(0, 30))
            .putInt(KEY_EXPIRY_DAYS, expiryDaysBefore.coerceIn(1, 90))
            .putInt(KEY_CHECK_HOUR, hour.coerceIn(0, 23))
            .putInt(KEY_CHECK_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    fun wasPermissionPrompted(): Boolean = prefs.getBoolean(KEY_PERMISSION_PROMPTED, false)

    fun markPermissionPrompted() {
        prefs.edit().putBoolean(KEY_PERMISSION_PROMPTED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "frostready_reminders"
        private const val KEY_ENABLED = "reminders_enabled"
        private const val KEY_UPCOMING_DAYS = "upcoming_days_before"
        private const val KEY_EXPIRY_DAYS = "expiry_days_before"
        private const val KEY_CHECK_HOUR = "daily_check_hour"
        private const val KEY_CHECK_MINUTE = "daily_check_minute"
        private const val KEY_PERMISSION_PROMPTED = "permission_prompted"
    }
}
