package com.frostready.app.core

import android.content.Context
import com.frostready.app.ui.theme.WinterThemeId

enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    HIGH_CONTRAST("high_contrast");

    companion object {
        fun fromStorageKey(raw: String?): ThemeMode =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) } ?: SYSTEM
    }
}

enum class LocaleMode(val storageKey: String, val languageTag: String?) {
    SYSTEM("system", null),
    EN_IN("en-IN", "en-IN"),
    RU_RU("ru-RU", "ru-RU");

    companion object {
        fun fromStorageKey(raw: String?): LocaleMode =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) } ?: EN_IN
    }
}

/**
 * Local-only preferences for theme, winter palette, language, and onboarding completion.
 * Stored strictly on this device in private app SharedPreferences.
 */
class AppPreferencesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getThemeMode(): ThemeMode =
        ThemeMode.fromStorageKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageKey))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    fun getWinterThemeId(): WinterThemeId =
        WinterThemeId.fromStorageKey(
            prefs.getString(KEY_WINTER_THEME_ID, WinterThemeId.RUSSIAN_WINTER_CLASSIC.storageKey)
        )

    fun setWinterThemeId(id: WinterThemeId) {
        prefs.edit().putString(KEY_WINTER_THEME_ID, id.storageKey).apply()
    }

    fun getLocaleMode(): LocaleMode =
        LocaleMode.fromStorageKey(prefs.getString(KEY_LOCALE_MODE, LocaleMode.EN_IN.storageKey))

    fun setLocaleMode(mode: LocaleMode) {
        prefs.edit().putString(KEY_LOCALE_MODE, mode.storageKey).apply()
    }

    fun isOnboardingCompleted(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    companion object {
        const val PREFS_NAME = "frostready_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_WINTER_THEME_ID = "winter_theme_id"
        private const val KEY_LOCALE_MODE = "locale_mode"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
