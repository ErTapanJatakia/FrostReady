package com.frostready.app.core

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.frostready.app.data.db.StarterCatalog
import com.frostready.app.domain.model.WinterTask
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Applies the selected in-app locale (en-IN default, ru-RU, or System) and optional
 * non-double-counted application text scale across API 23-35+, formats display dates
 * and numbers according to the active locale (keeping ISO YYYY-MM-DD intact in SQLite
 * and edit forms), and dynamically renders untouched seeded task titles without ever
 * modifying user-edited titles stored in SQLite.
 */
object LocaleHelper {

    /**
     * Resolves the effective Configuration fontScale once without multiplying OS and app scales.
     * When [customPercent] is null, respects [systemFontScale]. When [respectLargerSystem] is true,
     * a custom scale smaller than an elevated [systemFontScale] (> 1.0f) will not shrink text
     * below the OS setting.
     */
    fun resolveEffectiveFontScale(
        systemFontScale: Float,
        customPercent: Int?,
        respectLargerSystem: Boolean
    ): Float {
        val safeSystem = if (systemFontScale.isFinite() && systemFontScale > 0f) systemFontScale else 1.0f
        if (customPercent == null) return safeSystem
        val customScale = AppPreferencesStore.snapTextScalePercent(customPercent) / 100f
        return if (respectLargerSystem && safeSystem > 1.0f) {
            maxOf(customScale, safeSystem)
        } else {
            customScale
        }
    }

    fun resolveEffectiveFontScalePercent(
        systemFontScale: Float,
        customPercent: Int?,
        respectLargerSystem: Boolean
    ): Int = (resolveEffectiveFontScale(systemFontScale, customPercent, respectLargerSystem) * 100f).roundToInt()

    fun wrapContext(
        base: Context,
        mode: LocaleMode,
        fontScaleOverride: Float? = null
    ): Context {
        val tag = mode.languageTag
        val needsFontScale = fontScaleOverride != null &&
            fontScaleOverride.isFinite() &&
            fontScaleOverride > 0f &&
            kotlin.math.abs(base.resources.configuration.fontScale - fontScaleOverride) > 0.001f

        if (tag == null && !needsFontScale) return base

        val config = Configuration(base.resources.configuration)
        if (tag != null) {
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
        }
        if (fontScaleOverride != null && fontScaleOverride.isFinite() && fontScaleOverride > 0f) {
            config.fontScale = fontScaleOverride
        }
        return base.createConfigurationContext(config)
    }

    fun wrapWithStoredPreferences(base: Context): Context {
        val store = AppPreferencesStore(base)
        val systemScale = base.resources.configuration.fontScale
        val targetScale = resolveEffectiveFontScale(
            systemFontScale = systemScale,
            customPercent = store.getCustomTextScalePercent(),
            respectLargerSystem = store.isRespectSystemLargerText()
        )
        return wrapContext(base, store.getLocaleMode(), targetScale)
    }

    fun activeLocale(context: Context): Locale {
        val cfg = context.resources.configuration
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (!cfg.locales.isEmpty) cfg.locales[0] else Locale.forLanguageTag("en-IN")
        } else {
            @Suppress("DEPRECATION")
            cfg.locale ?: Locale.forLanguageTag("en-IN")
        }
    }

    /**
     * Formats an ISO `YYYY-MM-DD` date string for display in the active locale.
     * Returns the trimmed original string unchanged if it is blank or not a valid ISO date.
     */
    fun formatDisplayDate(context: Context, isoDate: String?): String {
        val trimmed = isoDate?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        return try {
            val parsed = LocalDate.parse(trimmed)
            val locale = activeLocale(context)
            val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
            parsed.format(formatter)
        } catch (_: Throwable) {
            trimmed
        }
    }

    /**
     * Formats a numeric quantity using the active locale's decimal and grouping symbols.
     */
    fun formatNumber(context: Context, value: Double, maxFractionDigits: Int = 2): String {
        val locale = activeLocale(context)
        val nf = NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = maxFractionDigits
            minimumFractionDigits = 0
            isGroupingUsed = true
        }
        return nf.format(value)
    }

    /**
     * Formats a supply quantity label respecting the active locale when numeric; otherwise
     * returns the user's custom label verbatim.
     */
    fun formatQuantity(context: Context, value: Double, rawLabel: String?): String {
        val trimmed = rawLabel?.trim().orEmpty()
        if (trimmed.isEmpty()) return formatNumber(context, value)
        val numeric = trimmed.replace(',', '.').toDoubleOrNull()
        return if (numeric != null) formatNumber(context, numeric) else trimmed
    }

    /**
     * Returns the localized starter title when [task] is still an unmodified seeded task
     * matching its `seedKey` in either `en-IN` or `ru-RU`. Otherwise returns the user's title verbatim.
     */
    fun displayTaskTitle(context: Context, task: WinterTask): String {
        val key = task.seedKey?.trim().orEmpty()
        if (key.isEmpty()) return task.title
        val seed = StarterCatalog.tasks.firstOrNull { it.seedKey == key } ?: return task.title

        val currentTitle = task.title.trim()
        val localizedSeedTitle = context.getString(seed.titleRes)
        if (currentTitle.equals(localizedSeedTitle, ignoreCase = true)) return localizedSeedTitle

        val knownMatches = knownStarterTitlesForKey(context, seed.titleRes)
        return if (knownMatches.any { it.equals(currentTitle, ignoreCase = true) }) {
            localizedSeedTitle
        } else {
            task.title
        }
    }

    private fun knownStarterTitlesForKey(context: Context, titleRes: Int): Set<String> {
        val titles = mutableSetOf<String>()
        for (locale in listOf(Locale("ru", "RU"), Locale("en", "IN"))) {
            try {
                val cfg = Configuration(context.resources.configuration)
                cfg.setLocale(locale)
                val localized = context.createConfigurationContext(cfg)
                titles += localized.getString(titleRes).trim()
            } catch (_: Throwable) {
                // Keep safe fallback
            }
        }
        return titles
    }
}
