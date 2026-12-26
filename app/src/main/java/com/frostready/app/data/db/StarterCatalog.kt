package com.frostready.app.data.db

import android.content.Context
import android.content.res.Configuration
import com.frostready.app.R
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.TaskPriority
import java.util.Locale

data class StarterTaskSeed(
    val seedKey: String,
    val titleRes: Int,
    val category: ReadinessCategory,
    val priority: TaskPriority
)

/**
 * Practical household winter-readiness starter tasks spanning all 12 categories.
 * Keys `default_task_1`..`default_task_9` preserve the original V1 checklist.
 */
object StarterCatalog {
    val tasks: List<StarterTaskSeed> = listOf(
        // Original V1 tasks (preserved)
        StarterTaskSeed("default_task_1", R.string.default_task_1, ReadinessCategory.HEATING, TaskPriority.HIGH),
        StarterTaskSeed("default_task_2", R.string.default_task_2, ReadinessCategory.HEATING, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_3", R.string.default_task_3, ReadinessCategory.HEATING, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_4", R.string.default_task_4, ReadinessCategory.INSULATION, TaskPriority.HIGH),
        StarterTaskSeed("default_task_5", R.string.default_task_5, ReadinessCategory.INSULATION, TaskPriority.HIGH),
        StarterTaskSeed("default_task_6", R.string.default_task_6, ReadinessCategory.HOME_PREP, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_7", R.string.default_task_7, ReadinessCategory.SAFETY, TaskPriority.HIGH),
        StarterTaskSeed("default_task_8", R.string.default_task_8, ReadinessCategory.ELECTRICAL, TaskPriority.HIGH),
        StarterTaskSeed("default_task_9", R.string.default_task_9, ReadinessCategory.SUPPLIES, TaskPriority.HIGH),

        // Expanded Phase 2 starter coverage across remaining winter-readiness categories
        StarterTaskSeed("default_task_10", R.string.default_task_10, ReadinessCategory.WINDOWS_DOORS, TaskPriority.HIGH),
        StarterTaskSeed("default_task_11", R.string.default_task_11, ReadinessCategory.WINDOWS_DOORS, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_12", R.string.default_task_12, ReadinessCategory.PLUMBING, TaskPriority.HIGH),
        StarterTaskSeed("default_task_13", R.string.default_task_13, ReadinessCategory.PLUMBING, TaskPriority.HIGH),
        StarterTaskSeed("default_task_14", R.string.default_task_14, ReadinessCategory.ELECTRICAL, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_15", R.string.default_task_15, ReadinessCategory.ELECTRICAL, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_16", R.string.default_task_16, ReadinessCategory.CLOTHING, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_17", R.string.default_task_17, ReadinessCategory.CLOTHING, TaskPriority.LOW),
        StarterTaskSeed("default_task_18", R.string.default_task_18, ReadinessCategory.VEHICLE, TaskPriority.HIGH),
        StarterTaskSeed("default_task_19", R.string.default_task_19, ReadinessCategory.VEHICLE, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_20", R.string.default_task_20, ReadinessCategory.OUTDOOR, TaskPriority.LOW),
        StarterTaskSeed("default_task_21", R.string.default_task_21, ReadinessCategory.FOOD_WATER, TaskPriority.HIGH),
        StarterTaskSeed("default_task_22", R.string.default_task_22, ReadinessCategory.FOOD_WATER, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_23", R.string.default_task_23, ReadinessCategory.SAFETY, TaskPriority.MEDIUM),
        StarterTaskSeed("default_task_24", R.string.default_task_24, ReadinessCategory.SUPPLIES, TaskPriority.MEDIUM)
    )

    /**
     * Builds a lookup of known localized titles for V1 default tasks (`ru` and `en-IN`)
     * so v1 -> v2 migration can backfill `seed_key` strictly on untouched defaults
     * without altering any user-edited titles.
     */
    fun buildLegacyTitleToSeedKeyMap(context: Context): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val locales = listOf(Locale("ru", "RU"), Locale("en", "IN"))
        val v1Seeds = tasks.take(9)
        for (locale in locales) {
            val localizedContext = try {
                val config = Configuration(context.resources.configuration)
                config.setLocale(locale)
                context.createConfigurationContext(config)
            } catch (_: Throwable) {
                context
            }
            for (seed in v1Seeds) {
                val text = localizedContext.getString(seed.titleRes).trim().lowercase()
                if (text.isNotEmpty()) map[text] = seed.seedKey
            }
        }
        return map
    }
}
