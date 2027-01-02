package com.frostready.app

import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.widget.LinearLayout
import androidx.test.core.app.ApplicationProvider
import android.app.NotificationManager
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper
import com.frostready.app.core.LocaleMode
import com.frostready.app.reminders.NotificationHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.ResponsiveLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Modifier

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ResponsiveAndRussianLocalizationTest {

    private fun configuredContext(
        base: Context,
        widthDp: Int,
        heightDp: Int,
        smallestWidthDp: Int,
        fontScale: Float = 1f,
        orientation: Int
    ): Context {
        val configuration = Configuration(base.resources.configuration).apply {
            screenWidthDp = widthDp
            screenHeightDp = heightDp
            smallestScreenWidthDp = smallestWidthDp
            this.fontScale = fontScale
            this.orientation = orientation
        }
        return base.createConfigurationContext(configuration)
    }

    @Test
    fun windowClassAndContentWidth_supportPhoneAndTabletInBothOrientations() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val phonePortrait = configuredContext(base, 393, 850, 393, orientation = Configuration.ORIENTATION_PORTRAIT)
        val phoneLandscape = configuredContext(base, 852, 393, 393, orientation = Configuration.ORIENTATION_LANDSCAPE)
        val tabletPortrait = configuredContext(base, 800, 1280, 800, orientation = Configuration.ORIENTATION_PORTRAIT)
        val tabletLandscape = configuredContext(base, 1280, 800, 800, orientation = Configuration.ORIENTATION_LANDSCAPE)
        val tabletSplitScreen = configuredContext(base, 480, 800, 800, orientation = Configuration.ORIENTATION_PORTRAIT)

        assertFalse("A landscape phone must remain a compact-handset window class", ResponsiveLayout.isExpanded(phoneLandscape))
        assertFalse(ResponsiveLayout.isExpanded(phonePortrait))
        assertTrue(ResponsiveLayout.isExpanded(tabletPortrait))
        assertTrue(ResponsiveLayout.isExpanded(tabletLandscape))
        assertFalse("A compact split-screen tablet window must use compact navigation", ResponsiveLayout.isExpanded(tabletSplitScreen))

        assertEquals(361, ResponsiveLayout.contentWidthDp(phonePortrait))
        assertEquals(720, ResponsiveLayout.contentWidthDp(phoneLandscape))
        assertEquals(671, ResponsiveLayout.contentWidthDp(tabletPortrait))
        assertEquals(720, ResponsiveLayout.contentWidthDp(tabletLandscape))
        assertEquals(448, ResponsiveLayout.contentWidthDp(tabletSplitScreen))
    }

    @Test
    fun largeTextReflowsPairedControlsOnCompactPhoneButPreservesWideLayouts() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val phonePortrait = configuredContext(base, 393, 850, 393, 2f, Configuration.ORIENTATION_PORTRAIT)
        val phoneLandscape = configuredContext(base, 852, 393, 393, 2f, Configuration.ORIENTATION_LANDSCAPE)
        val tabletPortrait = configuredContext(base, 800, 1280, 800, 2f, Configuration.ORIENTATION_PORTRAIT)
        val tabletLandscape = configuredContext(base, 1280, 800, 800, 2f, Configuration.ORIENTATION_LANDSCAPE)

        fun pairOrientation(context: Context): Int =
            FrostUi.responsivePair(context, View(context), View(context)).orientation

        assertEquals(LinearLayout.VERTICAL, pairOrientation(phonePortrait))
        assertEquals(LinearLayout.HORIZONTAL, pairOrientation(phoneLandscape))
        assertEquals(LinearLayout.HORIZONTAL, pairOrientation(tabletPortrait))
        assertEquals(LinearLayout.HORIZONTAL, pairOrientation(tabletLandscape))
    }

    @Test
    fun notificationChannels_useRussianNamesAndDescriptionsWhenRussianIsSelected() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val preferences = AppPreferencesStore(base)
        val previousLocale = preferences.getLocaleMode()
        try {
            preferences.setLocaleMode(LocaleMode.RU_RU)
            NotificationHelper(base).ensureChannels()

            val manager = base.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ru = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)
            val due = manager.getNotificationChannel(NotificationHelper.CHANNEL_DUE)
            val overdue = manager.getNotificationChannel(NotificationHelper.CHANNEL_OVERDUE)

            assertEquals(ru.getString(R.string.notif_channel_due_name), due.name.toString())
            assertEquals(ru.getString(R.string.notif_channel_due_desc), due.description)
            assertEquals(ru.getString(R.string.notif_channel_overdue_name), overdue.name.toString())
            assertEquals(ru.getString(R.string.notif_channel_overdue_desc), overdue.description)
        } finally {
            preferences.setLocaleMode(previousLocale)
        }
    }

    @Test
    fun categoryAndReadinessLabels_matchThePolishedEnglishAndRussianLocales() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val en = LocaleHelper.wrapContext(base, LocaleMode.EN_IN)
        val ru = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)

        val categories = listOf(
            Triple(R.string.cat_home_prep, "Home Winter Preparation", "Подготовка дома к зиме"),
            Triple(R.string.cat_heating, "Heating System Readiness", "Готовность системы отопления"),
            Triple(R.string.cat_insulation, "Insulation & Draught Prevention", "Теплоизоляция и защита от сквозняков"),
            Triple(R.string.cat_windows_doors, "Windows & Doors", "Окна и двери"),
            Triple(R.string.cat_plumbing, "Plumbing & Freezing Prevention", "Водопровод и защита от замерзания"),
            Triple(R.string.cat_electrical, "Electrical Preparedness", "Электрическая готовность и безопасность"),
            Triple(R.string.cat_supplies, "Emergency Supplies", "Аварийные запасы"),
            Triple(R.string.cat_clothing, "Winter Clothing & Essentials", "Зимняя одежда и необходимые вещи"),
            Triple(R.string.cat_vehicle, "Vehicle Winter Preparedness", "Подготовка автомобиля к зиме"),
            Triple(R.string.cat_outdoor, "Outdoor Property & Equipment", "Придомовая территория и уличное оборудование"),
            Triple(R.string.cat_food_water, "Food & Water Preparedness", "Запасы продуктов и питьевой воды"),
            Triple(R.string.cat_safety, "Safety & Emergency Planning", "Безопасность и планирование действий при чрезвычайных ситуациях")
        )
        categories.forEach { (id, english, russian) ->
            assertEquals(english, en.getString(id))
            assertEquals(russian, ru.getString(id))
        }

        val englishLabels = mapOf(
            R.string.readiness to "Winter Readiness",
            R.string.checklist to "Preparation Checklist",
            R.string.inventory to "Winter Supplies",
            R.string.maintenance to "Maintenance Records",
            R.string.add_task to "Add Task",
            R.string.add_supply to "Add Supply",
            R.string.add_record to "Add Record",
            R.string.overall_readiness to "Overall Readiness",
            R.string.readiness_pillars_title to "Readiness Pillars",
            R.string.category_progress to "Progress by Category",
            R.string.filter_attention to "Needs Attention",
            R.string.filter_expiring to "Expiring / Expired",
            R.string.status_in_stock to "In Stock",
            R.string.status_low_stock to "Low Stock",
            R.string.status_out_of_stock to "Out of Stock",
            R.string.status_expiring_soon to "Expiring / Expired",
            R.string.readiness_level_strong to "Strong Readiness",
            R.string.readiness_level_moderate to "Moderate Readiness",
            R.string.readiness_level_attention to "Needs Attention",
            R.string.a11y_readiness_table_title to "Readiness Data Summary"
        )
        englishLabels.forEach { (id, expected) -> assertEquals(expected, en.getString(id)) }

        assertEquals("Готовность к зиме", ru.getString(R.string.readiness))
        assertEquals("Список подготовки", ru.getString(R.string.checklist))
        assertEquals("Зимние запасы", ru.getString(R.string.inventory))
        assertEquals("История обслуживания", ru.getString(R.string.maintenance))
        assertEquals("Добавить задачу", ru.getString(R.string.add_task))
        assertEquals("Добавить запас", ru.getString(R.string.add_supply))
        assertEquals("Добавить запись", ru.getString(R.string.add_record))
        assertEquals("Общая готовность", ru.getString(R.string.overall_readiness))
        assertEquals("Составляющие готовности", ru.getString(R.string.readiness_pillars_title))
        assertEquals("Прогресс по категориям", ru.getString(R.string.category_progress))
        assertEquals("Истекает / Просрочено", ru.getString(R.string.filter_expiring))
        assertEquals("Истекает / Просрочено", ru.getString(R.string.status_expiring_soon))
        assertEquals("Сводка данных о готовности", ru.getString(R.string.a11y_readiness_table_title))
        assertEquals("Upcoming & Overdue", en.getString(R.string.upcoming))
        assertEquals("Winter Tip", en.getString(R.string.winter_tip))
        assertEquals("Local Reminders", en.getString(R.string.reminders_title))
        assertEquals("Reminder Schedule", en.getString(R.string.reminder_timing_title))
        assertEquals("Quick Actions", en.getString(R.string.quick_actions))
        assertEquals("Progress & Statistics", en.getString(R.string.stats_screen_title))
        assertEquals("Inventory Status", en.getString(R.string.inventory_status_title))
        assertEquals("Recent Activity", en.getString(R.string.recent_activity))
        assertEquals("Prepare your Home.\\nStay Winter-ready.", en.getString(R.string.tagline))
        assertEquals("Offline First.\\nYour Data stays on this Device Only.", en.getString(R.string.splash_offline_badge))
        assertEquals("Предстоящие и просроченные", ru.getString(R.string.upcoming))
        assertEquals("Зимний совет", ru.getString(R.string.winter_tip))
        assertEquals("Локальные напоминания", ru.getString(R.string.reminders_title))
        assertEquals("Расписание напоминаний", ru.getString(R.string.reminder_timing_title))
        assertEquals("Быстрые действия", ru.getString(R.string.quick_actions))
        assertEquals("Прогресс и статистика", ru.getString(R.string.stats_screen_title))
        assertEquals("Состояние запасов", ru.getString(R.string.inventory_status_title))
        assertEquals("Недавние действия", ru.getString(R.string.recent_activity))
        assertEquals("Подготовьте дом.\nВстречайте зиму уверенно.", ru.getString(R.string.tagline))
        assertEquals("Сначала офлайн.\nВаши данные остаются только на этом устройстве.", ru.getString(R.string.splash_offline_badge))
    }

    @Test
    fun winterTips_includeAtLeastFiftyLocalizedEntriesAndRotateEveryTenSeconds() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val en = LocaleHelper.wrapContext(base, LocaleMode.EN_IN)
        val ru = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)
        val englishTips = en.resources.getStringArray(R.array.winter_tips)
        val russianTips = ru.resources.getStringArray(R.array.winter_tips)

        assertTrue("English winter tip catalogue must contain at least 50 entries", englishTips.size >= 50)
        assertTrue("Russian winter tip catalogue must contain at least 50 entries", russianTips.size >= 50)
        assertEquals("Every English tip must have a Russian translation", englishTips.size, russianTips.size)
        assertEquals("English tips must not contain blank entries", englishTips.size, englishTips.count { it.isNotBlank() })
        assertEquals("Russian tips must not contain blank entries", russianTips.size, russianTips.count { it.isNotBlank() })
        assertEquals("English tips should be distinct", englishTips.size, englishTips.toSet().size)
        assertEquals("Russian tips should be distinct", russianTips.size, russianTips.toSet().size)
        assertTrue("Every Russian tip must be translated rather than falling back to English", englishTips.zip(russianTips).all { (english, russian) -> english != russian })
        assertEquals(10_000L, com.frostready.app.ui.screens.DashboardAndOverviewScreens.WINTER_TIP_ROTATION_INTERVAL_MS)
    }

    @Test
    fun everyRussianStringResource_isLocalizedOrIntentionallyLanguageNeutral() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val en = LocaleHelper.wrapContext(base, LocaleMode.EN_IN)
        val ru = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)
        val intentionallyShared = setOf(
            R.string.app_name,                       // Product name
            R.string.lang_en_in,                     // Name of the selectable English locale
            R.string.theme_active_summary,           // Parameter-only formatting template
            R.string.form_field_label_required,      // Template composed from localized field text and marker
            R.string.form_field_label_optional,      // Template composed from localized field text and marker
            R.string.category_guidance_summary       // Template composed from localized category and guidance
        )

        val untranslated = R.string::class.java.fields
            .filter { Modifier.isStatic(it.modifiers) && it.type == Int::class.javaPrimitiveType }
            .mapNotNull { field ->
                val id = field.getInt(null)
                if (id in intentionallyShared) return@mapNotNull null
                val english = runCatching { en.getString(id) }.getOrNull() ?: return@mapNotNull null
                val russian = runCatching { ru.getString(id) }.getOrNull() ?: return@mapNotNull field.name
                if (english == russian) field.name else null
            }

        assertTrue(
            "Russian locale falls back to English for: ${untranslated.joinToString()}",
            untranslated.isEmpty()
        )

        val untranslatedPlurals = R.plurals::class.java.fields
            .filter { Modifier.isStatic(it.modifiers) && it.type == Int::class.javaPrimitiveType }
            .mapNotNull { field ->
                val id = field.getInt(null)
                val english = runCatching { en.resources.getQuantityString(id, 2) }.getOrNull()
                    ?: return@mapNotNull null
                val russian = runCatching { ru.resources.getQuantityString(id, 2) }.getOrNull()
                    ?: return@mapNotNull field.name
                if (english == russian) field.name else null
            }

        assertTrue(
            "Russian locale falls back to English plural resources for: ${untranslatedPlurals.joinToString()}",
            untranslatedPlurals.isEmpty()
        )
    }
}
