package com.frostready.app

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.NavigationChrome
import com.frostready.app.ui.components.ReadinessRingView
import com.frostready.app.ui.navigation.NavigationState
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.screens.EntryScreens
import com.frostready.app.ui.theme.CamoPatternDrawable
import com.frostready.app.ui.theme.CanvasPatternStyle
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.WinterThemeCatalog
import com.frostready.app.ui.theme.WinterThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppExperienceAndNavigationTest {

    @Test
    fun preferences_persistThemeLocaleAndOnboarding() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = AppPreferencesStore(ctx)

        assertEquals(ThemeMode.SYSTEM, store.getThemeMode())
        assertEquals(WinterThemeId.RUSSIAN_WINTER_CLASSIC, store.getWinterThemeId())
        assertEquals(LocaleMode.EN_IN, store.getLocaleMode())
        assertFalse(store.isOnboardingCompleted())

        store.setThemeMode(ThemeMode.HIGH_CONTRAST)
        store.setLocaleMode(LocaleMode.RU_RU)
        store.setOnboardingCompleted(true)
        for (themeId in WinterThemeId.entries) {
            store.setWinterThemeId(themeId)
            assertEquals(themeId, AppPreferencesStore(ctx).getWinterThemeId())
        }

        val reloaded = AppPreferencesStore(ctx)
        assertEquals(ThemeMode.HIGH_CONTRAST, reloaded.getThemeMode())
        assertEquals(LocaleMode.RU_RU, reloaded.getLocaleMode())
        assertEquals(WinterThemeId.entries.last(), reloaded.getWinterThemeId())
        assertTrue(reloaded.isOnboardingCompleted())
    }

    @Test
    fun localeHelper_translatesUntouchedSeedTask_andPreservesUserEditedTitle() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val ruCtx = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)
        val enCtx = LocaleHelper.wrapContext(base, LocaleMode.EN_IN)

        val untouchedRussianSeed = WinterTask(
            id = 1L,
            title = ruCtx.getString(R.string.default_task_1),
            seedKey = "default_task_1"
        )
        assertEquals(
            enCtx.getString(R.string.default_task_1),
            LocaleHelper.displayTaskTitle(enCtx, untouchedRussianSeed)
        )
        assertEquals(
            ruCtx.getString(R.string.default_task_1),
            LocaleHelper.displayTaskTitle(ruCtx, untouchedRussianSeed)
        )

        val editedSeed = untouchedRussianSeed.copy(title = "My custom boiler inspection")
        assertEquals(
            "My custom boiler inspection",
            LocaleHelper.displayTaskTitle(ruCtx, editedSeed)
        )
        assertEquals(
            "My custom boiler inspection",
            LocaleHelper.displayTaskTitle(enCtx, editedSeed)
        )
    }

    @Test
    fun localeHelper_formatsDatesNumbersAndPluralsPerLocale() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val enCtx = LocaleHelper.wrapContext(base, LocaleMode.EN_IN)
        val ruCtx = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)

        val enDate = LocaleHelper.formatDisplayDate(enCtx, "2026-12-26")
        val ruDate = LocaleHelper.formatDisplayDate(ruCtx, "2026-12-26")
        assertTrue("Expected en-IN date to contain 2026: $enDate", enDate.contains("2026"))
        assertTrue("Expected ru-RU date to contain 2026: $ruDate", ruDate.contains("2026"))
        assertNotEquals("en-IN and ru-RU display dates should differ", enDate, ruDate)
        assertEquals("", LocaleHelper.formatDisplayDate(enCtx, ""))
        assertEquals("not-a-date", LocaleHelper.formatDisplayDate(enCtx, "not-a-date"))

        val enNum = LocaleHelper.formatNumber(enCtx, 1234.5)
        val ruNum = LocaleHelper.formatNumber(ruCtx, 1234.5)
        assertTrue("Expected en-IN decimal point in $enNum", enNum.contains("."))
        assertTrue("Expected ru-RU decimal comma in $ruNum", ruNum.contains(","))
        assertEquals("Custom pack", LocaleHelper.formatQuantity(ruCtx, 1.5, "Custom pack"))
        assertTrue(LocaleHelper.formatQuantity(ruCtx, 1.5, "1.5").contains(","))

        assertEquals("1 day", enCtx.resources.getQuantityString(R.plurals.days_count, 1, 1))
        assertEquals("5 days", enCtx.resources.getQuantityString(R.plurals.days_count, 5, 5))
        assertEquals("1 день", ruCtx.resources.getQuantityString(R.plurals.days_count, 1, 1))
        assertEquals("2 дня", ruCtx.resources.getQuantityString(R.plurals.days_count, 2, 2))
        assertEquals("5 дней", ruCtx.resources.getQuantityString(R.plurals.days_count, 5, 5))
    }

    @Test
    fun navigationState_handlesBackStackAndSerializationAcrossRoutes() {
        val nav = NavigationState()
        nav.resetTo(ScreenRoute.Dashboard)
        nav.navigateTo(ScreenRoute.Settings)
        nav.navigateTo(ScreenRoute.ThemeSettings)
        assertEquals("theme_settings", nav.serializeKey())
        assertTrue(nav.popBack())
        assertEquals(ScreenRoute.Settings, nav.current)
        assertTrue(nav.popBack())
        assertEquals(ScreenRoute.Dashboard, nav.current)
        assertFalse(nav.popBack())

        val detail = ScreenRoute.TaskDetail(42L)
        nav.navigateTo(detail)
        val restored = NavigationState.fromSerializedKey(nav.serializeKey())
        assertEquals(detail, restored)

        val routes = listOf(
            ScreenRoute.Dashboard,
            ScreenRoute.Checklist,
            ScreenRoute.Inventory,
            ScreenRoute.Maintenance,
            ScreenRoute.Categories,
            ScreenRoute.ReadinessOverview,
            ScreenRoute.TaskDetail(1L),
            ScreenRoute.InventoryDetail(2L),
            ScreenRoute.MaintenanceDetail(3L),
            ScreenRoute.ProgressStats,
            ScreenRoute.Search,
            ScreenRoute.Settings,
            ScreenRoute.ReminderSettings,
            ScreenRoute.ThemeSettings,
            ScreenRoute.LanguageSettings,
            ScreenRoute.PrivacyPolicy,
            ScreenRoute.DataManagement,
            ScreenRoute.AccessibilitySettings,
            ScreenRoute.AccessibilityStatement,
            ScreenRoute.About,
            ScreenRoute.Help,
            ScreenRoute.Onboarding(fromSettings = true)
        )
        routes.forEach { r ->
            nav.resetTo(r)
            assertEquals(r, NavigationState.fromSerializedKey(nav.serializeKey()))
        }
    }

    @Test
    fun frostTheme_resolvesDistinctPalettesForLightDarkAndHighContrast() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val light = FrostTheme.resolve(ctx, ThemeMode.LIGHT)
        val dark = FrostTheme.resolve(ctx, ThemeMode.DARK)
        val hc = FrostTheme.resolve(ctx, ThemeMode.HIGH_CONTRAST)

        assertFalse(light.isDark)
        assertTrue(dark.isDark)
        assertTrue(hc.isHighContrast)
        assertNotEquals(light.background, dark.background)
        assertNotEquals(dark.background, hc.background)
        assertTrue(hc.borderWidthDp >= 2)
    }

    @Test
    fun winterThemeCatalog_has20DistinctThemesWithWcagContrastAndCamoPatterns() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val themes = WinterThemeId.entries
        assertTrue("Expected at least 20 winter themes, found ${themes.size}", themes.size >= 20)

        val lightSignatures = mutableSetOf<Triple<Int, Int, Int>>()
        val darkSignatures = mutableSetOf<Triple<Int, Int, Int>>()
        var camoCount = 0

        for (id in themes) {
            assertTrue(ctx.getString(id.titleRes).isNotBlank())
            assertTrue(ctx.getString(id.descRes).isNotBlank())

            val light = WinterThemeCatalog.buildPalette(id, isDark = false, isHighContrast = false)
            val dark = WinterThemeCatalog.buildPalette(id, isDark = true, isHighContrast = false)

            assertTrue("Duplicate light palette for $id", lightSignatures.add(Triple(light.primary, light.background, light.surface)))
            assertTrue("Duplicate dark palette for $id", darkSignatures.add(Triple(dark.primary, dark.background, dark.surface)))

            // WCAG 2.2 AA contrast >= 4.5:1 for normal text and >= 3.0:1 for UI/graphical components
            for ((variant, p) in listOf("light" to light, "dark" to dark)) {
                val label = "$id ($variant)"
                assertTrue("$label textPrimary/bg < 4.5", FrostTheme.contrastRatio(p.textPrimary, p.background) >= 4.5)
                assertTrue("$label textPrimary/surface < 4.5", FrostTheme.contrastRatio(p.textPrimary, p.surface) >= 4.5)
                assertTrue("$label textSecondary/bg < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.background) >= 4.5)
                assertTrue("$label textSecondary/surface < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.surface) >= 4.5)
                assertTrue("$label onPrimary/primary < 4.5", FrostTheme.contrastRatio(p.onPrimary, p.primary) >= 4.5)
                assertTrue("$label onPrimaryContainer/container < 4.5", FrostTheme.contrastRatio(p.onPrimaryContainer, p.primaryContainer) >= 4.5)
                assertTrue("$label onSuccessContainer/successContainer < 4.5", FrostTheme.contrastRatio(p.onSuccessContainer, p.successContainer) >= 4.5)
                assertTrue("$label onWarningContainer/warningContainer < 4.5", FrostTheme.contrastRatio(p.onWarningContainer, p.warningContainer) >= 4.5)
                assertTrue("$label onErrorContainer/errorContainer < 4.5", FrostTheme.contrastRatio(p.onErrorContainer, p.errorContainer) >= 4.5)

                val barInk = if (p.isDark) p.textPrimary else p.onPrimary
                assertTrue("$label topBarInk/topBar < 4.5", FrostTheme.contrastRatio(barInk, p.topBar) >= 4.5)
                val barSub = if (p.isDark) p.textSecondary else 0xFFD9ECFC.toInt()
                assertTrue("$label topBarSub/topBar < 4.5", FrostTheme.contrastRatio(barSub, p.topBar) >= 4.5)

                if (id.patternStyle != CanvasPatternStyle.NONE) {
                    assertTrue("$label textPrimary/camoColorA < 4.5", FrostTheme.contrastRatio(p.textPrimary, p.camoColorA) >= 4.5)
                    assertTrue("$label textPrimary/camoColorB < 4.5", FrostTheme.contrastRatio(p.textPrimary, p.camoColorB) >= 4.5)
                    assertTrue("$label textSecondary/camoColorA < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.camoColorA) >= 4.5)
                    assertTrue("$label textSecondary/camoColorB < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.camoColorB) >= 4.5)
                }

                // Non-text contrast >= 3.0:1 (WCAG 2.2 SC 1.4.11)
                assertTrue("$label primary/surface < 3.0", FrostTheme.contrastRatio(p.primary, p.surface) >= 3.0)
                assertTrue("$label chartFill/surface < 3.0", FrostTheme.contrastRatio(p.chartFill, p.surface) >= 3.0)
                assertTrue("$label focusStroke/surface < 3.0", FrostTheme.contrastRatio(p.focusStroke, p.surface) >= 3.0)
                assertTrue("$label error/surface < 3.0", FrostTheme.contrastRatio(p.error, p.surface) >= 3.0)
                assertTrue("$label success/surface < 3.0", FrostTheme.contrastRatio(p.success, p.surface) >= 3.0)
                assertTrue("$label warning/surface < 3.0", FrostTheme.contrastRatio(p.warning, p.surface) >= 3.0)
            }

            val drawable = FrostTheme.canvasBackground(light)
            if (id.patternStyle != CanvasPatternStyle.NONE) {
                camoCount++
                assertTrue("Expected CamoPatternDrawable for $id", drawable is CamoPatternDrawable)
            } else {
                assertTrue("Expected ColorDrawable for $id", drawable is ColorDrawable)
            }
        }
        assertEquals("Expected 4 tasteful winter camo themes", 4, camoCount)

        val hc = FrostTheme.HighContrast
        assertTrue(FrostTheme.contrastRatio(hc.textPrimary, hc.background) >= 7.0)
        assertTrue(FrostTheme.contrastRatio(hc.onPrimary, hc.primary) >= 7.0)
        assertTrue(FrostTheme.contrastRatio(hc.onSuccessContainer, hc.successContainer) >= 7.0)
        assertTrue(FrostTheme.contrastRatio(hc.onWarningContainer, hc.warningContainer) >= 7.0)
        assertTrue(FrostTheme.contrastRatio(hc.onErrorContainer, hc.errorContainer) >= 7.0)
        assertTrue(FrostTheme.contrastRatio(hc.focusStroke, hc.surface) >= 7.0)
    }

    @Test
    fun accessibilityHelpersAndViews_satisfySemanticsFocusAndTouchTargets() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
        val minTouchPx = FrostTheme.dp(ctx, 48)

        // Chart accessible text summary
        val ring = ReadinessRingView(ctx, palette, 73)
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, ring.importantForAccessibility)
        assertTrue(
            "Expected ring contentDescription to mention 73: ${ring.contentDescription}",
            ring.contentDescription?.toString()?.contains("73") == true
        )

        // Label-to-control association
        val label = TextView(ctx).apply { text = "Due date" }
        val input = EditText(ctx)
        A11yHelper.linkLabelToControl(label, input)
        assertNotEquals(View.NO_ID, input.id)
        assertEquals(input.id, label.labelFor)
        assertEquals("Due date", input.contentDescription?.toString())

        // Navigation chrome touch targets, focusability & descriptions
        val topBar = NavigationChrome.topBar(
            ctx, palette, "Checklist", "Subtitle",
            showBack = true, showSearchAction = true, showSettingsAction = true,
            onBack = {}, onSearch = {}, onSettings = {}
        )
        val topClickables = collectClickableViews(topBar)
        assertEquals(3, topClickables.size)
        for (v in topClickables) {
            assertTrue("Top bar action should be focusable", v.isFocusable)
            assertFalse("Top bar action needs contentDescription", v.contentDescription.isNullOrBlank())
            val lp = v.layoutParams
            assertTrue("Top bar action width >= 48dp", lp.width >= minTouchPx)
            assertTrue("Top bar action height >= 48dp", lp.height >= minTouchPx)
        }

        val bottomNav = NavigationChrome.bottomNavBar(ctx, palette, activeIndex = 0, onSelect = {})
        val navItems = collectClickableViews(bottomNav)
        assertEquals(5, navItems.size)
        assertTrue("Active nav item should be selected", navItems.first().isSelected)
        for (item in navItems) {
            assertTrue("Nav item should be focusable", item.isFocusable)
            assertFalse("Nav item needs contentDescription", item.contentDescription.isNullOrBlank())
            assertTrue("Nav item minWidth >= 48dp", item.minimumWidth >= minTouchPx)
            assertTrue("Nav item minHeight >= 48dp", item.minimumHeight >= minTouchPx)
        }

        // Accessibility statement attribution & completed conformance assessment
        val note = ctx.getString(R.string.a11y_self_assessment_note)
        val p6 = ctx.getString(R.string.a11y_p6)
        assertTrue(note.contains("Er. Tapan Jatakia"))
        assertTrue(p6.contains("Er. Tapan Jatakia") && p6.contains("cyber.litigation.advisor@gmail.com"))
        assertTrue(p6.contains("qualified WCAG Auditor") || p6.contains("Chartered Engineer"))
    }

    @Test
    fun splash_respectsReducedMotionSetting() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)

        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val animatedSplash = EntryScreens.buildSplash(ctx, palette)
        assertTrue("Splash countdown must remain visible", containsViewType(animatedSplash, TextView::class.java))

        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val reducedSplash = EntryScreens.buildSplash(ctx, palette)
        assertFalse("Splash must not add motion when reduced motion is enabled", containsViewType(reducedSplash, ProgressBar::class.java))
        assertTrue(A11yHelper.prefersReducedMotion(ctx))
        assertTrue(reducedSplash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_TAP_HINT) != null)
    }

    private fun collectClickableViews(root: View): List<View> {
        val out = mutableListOf<View>()
        if (root.isClickable) out.add(root)
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                out.addAll(collectClickableViews(root.getChildAt(i)))
            }
        }
        return out
    }

    private fun containsViewType(root: View, type: Class<*>): Boolean {
        if (type.isInstance(root)) return true
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                if (containsViewType(root.getChildAt(i), type)) return true
            }
        }
        return false
    }
}
