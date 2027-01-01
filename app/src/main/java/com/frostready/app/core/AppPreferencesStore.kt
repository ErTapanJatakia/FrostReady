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

enum class ReducedMotionMode(val storageKey: String) {
    FOLLOW_SYSTEM("follow_system"),
    ALWAYS_REDUCE("always_reduce"),
    STANDARD("standard");

    companion object {
        fun fromStorageKey(raw: String?): ReducedMotionMode =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) } ?: FOLLOW_SYSTEM
    }
}

/**
 * Local-only preferences for theme, winter palette, language, accessibility display options,
 * application-wide text scaling (50%-200% in 5% increments), and onboarding completion.
 * Stored strictly on this device in private app SharedPreferences.
 */
class AppPreferencesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeGetString(key: String, defaultValue: String): String = try {
        prefs.getString(key, defaultValue) ?: defaultValue
    } catch (_: Throwable) {
        defaultValue
    }

    private fun safeGetBoolean(key: String, defaultValue: Boolean): Boolean = try {
        prefs.getBoolean(key, defaultValue)
    } catch (_: Throwable) {
        defaultValue
    }

    private fun safeGetInt(key: String, defaultValue: Int): Int = try {
        prefs.getInt(key, defaultValue)
    } catch (_: Throwable) {
        defaultValue
    }

    fun getThemeMode(): ThemeMode =
        ThemeMode.fromStorageKey(safeGetString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageKey))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    fun getWinterThemeId(): WinterThemeId =
        WinterThemeId.fromStorageKey(
            safeGetString(KEY_WINTER_THEME_ID, WinterThemeId.RUSSIAN_WINTER_CLASSIC.storageKey)
        )

    fun setWinterThemeId(id: WinterThemeId) {
        prefs.edit().putString(KEY_WINTER_THEME_ID, id.storageKey).apply()
    }

    fun getLocaleMode(): LocaleMode =
        LocaleMode.fromStorageKey(safeGetString(KEY_LOCALE_MODE, LocaleMode.EN_IN.storageKey))

    fun setLocaleMode(mode: LocaleMode) {
        prefs.edit().putString(KEY_LOCALE_MODE, mode.storageKey).apply()
    }

    fun isOnboardingCompleted(): Boolean =
        safeGetBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    /**
     * Custom app-wide text scale percentage in [50, 200] stepped by 5%. The default and reset value is
     * 85%; corrupt or legacy system-default sentinel values also resolve to this app default.
     */
    fun getCustomTextScalePercent(): Int? {
        val raw = safeGetInt(KEY_CUSTOM_TEXT_SCALE_PERCENT, DEFAULT_TEXT_SCALE_PERCENT)
        return snapTextScalePercent(if (raw <= 0) DEFAULT_TEXT_SCALE_PERCENT else raw)
    }

    fun setCustomTextScalePercent(percent: Int?) {
        val editor = prefs.edit()
        if (percent == null) {
            editor.putInt(KEY_CUSTOM_TEXT_SCALE_PERCENT, DEFAULT_TEXT_SCALE_PERCENT)
        } else {
            editor.putInt(KEY_CUSTOM_TEXT_SCALE_PERCENT, snapTextScalePercent(percent))
        }
        editor.apply()
    }

    /**
     * When true, custom app scale will never shrink text below the user's larger OS font scale.
     */
    fun isRespectSystemLargerText(): Boolean =
        safeGetBoolean(KEY_RESPECT_SYSTEM_LARGER_TEXT, false)

    fun setRespectSystemLargerText(respect: Boolean) {
        prefs.edit().putBoolean(KEY_RESPECT_SYSTEM_LARGER_TEXT, respect).apply()
    }

    fun isIncreasedReadability(): Boolean =
        safeGetBoolean(KEY_INCREASED_READABILITY, false)

    fun setIncreasedReadability(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_INCREASED_READABILITY, enabled).apply()
    }

    fun isEnhancedFocusIndicators(): Boolean =
        safeGetBoolean(KEY_ENHANCED_FOCUS_INDICATORS, true)

    fun setEnhancedFocusIndicators(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENHANCED_FOCUS_INDICATORS, enabled).apply()
    }

    fun isSimplifiedLayout(): Boolean =
        safeGetBoolean(KEY_SIMPLIFIED_LAYOUT, false)

    fun setSimplifiedLayout(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SIMPLIFIED_LAYOUT, enabled).apply()
    }

    fun getReducedMotionMode(): ReducedMotionMode =
        ReducedMotionMode.fromStorageKey(
            safeGetString(KEY_REDUCED_MOTION_MODE, ReducedMotionMode.FOLLOW_SYSTEM.storageKey)
        )

    fun setReducedMotionMode(mode: ReducedMotionMode) {
        prefs.edit().putString(KEY_REDUCED_MOTION_MODE, mode.storageKey).apply()
    }

    fun resetAccessibilityPreferences() {
        prefs.edit()
            .putInt(KEY_CUSTOM_TEXT_SCALE_PERCENT, TEXT_SCALE_SYSTEM_DEFAULT)
            .putBoolean(KEY_RESPECT_SYSTEM_LARGER_TEXT, false)
            .putBoolean(KEY_INCREASED_READABILITY, false)
            .putBoolean(KEY_ENHANCED_FOCUS_INDICATORS, true)
            .putBoolean(KEY_SIMPLIFIED_LAYOUT, false)
            .putString(KEY_REDUCED_MOTION_MODE, ReducedMotionMode.FOLLOW_SYSTEM.storageKey)
            .apply()
        if (getThemeMode() == ThemeMode.HIGH_CONTRAST) {
            setThemeMode(ThemeMode.SYSTEM)
        }
    }

    companion object {
        const val PREFS_NAME = "frostready_prefs"
        const val MIN_TEXT_SCALE_PERCENT = 50
        const val MAX_TEXT_SCALE_PERCENT = 200
        const val TEXT_SCALE_STEP_PERCENT = 5
        const val DEFAULT_TEXT_SCALE_PERCENT = 85
        const val TEXT_SCALE_SYSTEM_DEFAULT = -1

        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_WINTER_THEME_ID = "winter_theme_id"
        private const val KEY_LOCALE_MODE = "locale_mode"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_CUSTOM_TEXT_SCALE_PERCENT = "custom_text_scale_percent"
        private const val KEY_RESPECT_SYSTEM_LARGER_TEXT = "respect_system_larger_text"
        private const val KEY_INCREASED_READABILITY = "increased_readability"
        private const val KEY_ENHANCED_FOCUS_INDICATORS = "enhanced_focus_indicators"
        private const val KEY_SIMPLIFIED_LAYOUT = "simplified_layout"
        private const val KEY_REDUCED_MOTION_MODE = "reduced_motion_mode"

        fun snapTextScalePercent(raw: Int): Int {
            val clamped = raw.coerceIn(MIN_TEXT_SCALE_PERCENT, MAX_TEXT_SCALE_PERCENT)
            val steps = ((clamped - MIN_TEXT_SCALE_PERCENT) + (TEXT_SCALE_STEP_PERCENT / 2)) / TEXT_SCALE_STEP_PERCENT
            return (MIN_TEXT_SCALE_PERCENT + steps * TEXT_SCALE_STEP_PERCENT)
                .coerceIn(MIN_TEXT_SCALE_PERCENT, MAX_TEXT_SCALE_PERCENT)
        }
    }
}
