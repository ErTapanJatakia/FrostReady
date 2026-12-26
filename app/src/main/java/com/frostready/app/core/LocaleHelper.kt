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

/**
 * Applies the selected in-app locale (en-IN default, ru-RU, or System) across API 23-35+,
 * formats display dates and numbers according to the active locale (keeping ISO YYYY-MM-DD
 * intact in SQLite and edit forms), and dynamically renders untouched seeded task titles
 * without ever modifying user-edited titles stored in SQLite.
 */
object LocaleHelper {

    fun wrapContext(base: Context, mode: LocaleMode): Context {
        val tag = mode.languageTag ?: return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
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

        // Only translate if stored title matches one of the known starter strings for this seed key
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
