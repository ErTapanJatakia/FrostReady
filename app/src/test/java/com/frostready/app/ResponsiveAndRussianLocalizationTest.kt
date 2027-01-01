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
