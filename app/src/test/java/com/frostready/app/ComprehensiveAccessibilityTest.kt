package com.frostready.app

import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ReducedMotionMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.SqliteFrostRepository
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.domain.validation.ValidationError
import com.frostready.app.ui.FormDialogs
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.NavigationChrome
import com.frostready.app.ui.components.ReadinessRingView
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.screens.AppScreenState
import com.frostready.app.ui.screens.ChecklistAndTaskScreens
import com.frostready.app.ui.screens.DashboardAndOverviewScreens
import com.frostready.app.ui.screens.EntryScreens
import com.frostready.app.ui.screens.ScreenActions
import com.frostready.app.ui.screens.ScreenRenderContext
import com.frostready.app.ui.screens.SettingsAndInfoScreens
import android.app.Notification
import android.app.NotificationManager
import android.widget.CheckBox
import com.frostready.app.data.backup.BackupPreferences
import com.frostready.app.data.backup.LocalBackupManager
import com.frostready.app.reminders.ReminderSettings
import com.frostready.app.reminders.NotificationHelper
import com.frostready.app.reminders.ReminderItem
import com.frostready.app.reminders.ReminderKind
import com.frostready.app.reminders.ReminderTargetType
import com.frostready.app.ui.ResourceLabels
import com.frostready.app.ui.screens.InventoryAndMaintenanceScreens
import org.robolectric.Robolectric
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.FrostVisualConfig
import com.frostready.app.ui.theme.WinterThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ComprehensiveAccessibilityTest {

    private open class RecordingActions : ScreenActions {
        val navigated = mutableListOf<ScreenRoute>()
        var lastDraftMode: ThemeMode? = null
        var lastDraftTheme: WinterThemeId? = null
        var applyDraftCalls = 0
        var cancelDraftCalls = 0
        var resetThemeCalls = 0
        var lastCustomScale: Int? = null
        var setScaleCalled = false
        var lastRespectLarger: Boolean? = null
        var lastReadability: Boolean? = null
        var lastFocusIndicators: Boolean? = null
        var lastSimplifiedLayout: Boolean? = null
        var lastMotionMode: ReducedMotionMode? = null
        var resetA11yCalls = 0
        val openedUris = mutableListOf<String>()

        override fun navigate(route: ScreenRoute) { navigated.add(route) }
        override fun openCategoryChecklist(category: ReadinessCategory) = Unit
        override fun finishOnboarding(fromSettings: Boolean) = Unit
        override fun updateTaskFilters(query: String, category: ReadinessCategory?, status: TaskStatusFilter) = Unit
        override fun showAddTaskDialog(defaultCategory: ReadinessCategory?) = Unit
        override fun showEditTaskDialog(task: WinterTask) = Unit
        override fun toggleTaskDone(task: WinterTask) = Unit
        override fun deleteTask(task: WinterTask) = Unit
        override fun updateSupplyFilters(query: String, filter: SupplyFilter) = Unit
        override fun showAddSupplyDialog() = Unit
        override fun showEditSupplyDialog(item: SupplyItem) = Unit
        override fun deleteSupply(item: SupplyItem) = Unit
        override fun updateMaintenanceFilters(query: String, category: MaintenanceCategory?, filter: MaintenanceFilter) = Unit
        override fun showAddMaintenanceDialog() = Unit
        override fun showEditMaintenanceDialog(record: MaintenanceRecord) = Unit
        override fun toggleMaintenanceDone(record: MaintenanceRecord) = Unit
        override fun deleteMaintenance(record: MaintenanceRecord) = Unit
        override fun updateGlobalSearchQuery(query: String) = Unit
        override fun setRemindersEnabled(enabled: Boolean) = Unit
        override fun saveReminderTiming(upcomingDays: Int, expiryDays: Int, hour: Int, minute: Int) = Unit
        override fun requestNotificationPermission() = Unit
        override fun openSystemNotificationSettings() = Unit
        override fun refreshRemindersNow() = Unit
        override fun setThemeMode(mode: ThemeMode) = Unit
        override fun setWinterTheme(id: WinterThemeId) = Unit
        override fun setDraftThemeMode(mode: ThemeMode) { lastDraftMode = mode }
        override fun setDraftWinterTheme(id: WinterThemeId) { lastDraftTheme = id }
        override fun applyDraftTheme() { applyDraftCalls++ }
        override fun cancelDraftTheme() { cancelDraftCalls++ }
        override fun resetThemeToDefault() { resetThemeCalls++ }
        override fun setLocaleMode(mode: LocaleMode) = Unit
        override fun setCustomTextScalePercent(percent: Int?) {
            setScaleCalled = true
            lastCustomScale = percent
        }
        override fun setRespectSystemLargerText(respect: Boolean) { lastRespectLarger = respect }
        override fun setIncreasedReadability(enabled: Boolean) { lastReadability = enabled }
        override fun setEnhancedFocusIndicators(enabled: Boolean) { lastFocusIndicators = enabled }
        override fun setSimplifiedLayout(enabled: Boolean) { lastSimplifiedLayout = enabled }
        override fun setReducedMotionMode(mode: ReducedMotionMode) { lastMotionMode = mode }
        override fun resetAccessibilitySettings() { resetA11yCalls++ }
        override fun exportBackup() = Unit
        override fun importBackup() = Unit
        override fun clearAllLocalData() = Unit
        override fun openExternalUri(uriString: String) { openedUris.add(uriString) }
    }

    @Test
    fun preferences_textScaleClampsSnapsAndResetsCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = AppPreferencesStore(ctx)

        assertEquals(85, store.getCustomTextScalePercent())
        assertFalse(store.isRespectSystemLargerText())
        assertEquals(0.85f, LocaleHelper.resolveEffectiveFontScale(1.10f, store.getCustomTextScalePercent(), store.isRespectSystemLargerText()), 0.001f)
        assertFalse(store.isIncreasedReadability())
        assertTrue(store.isEnhancedFocusIndicators())
        assertFalse(store.isSimplifiedLayout())
        assertEquals(ReducedMotionMode.FOLLOW_SYSTEM, store.getReducedMotionMode())

        // Clamping & 5% increment snapping
        store.setCustomTextScalePercent(25)
        assertEquals(50, store.getCustomTextScalePercent())
        store.setCustomTextScalePercent(260)
        assertEquals(200, store.getCustomTextScalePercent())
        store.setCustomTextScalePercent(133)
        assertEquals(135, store.getCustomTextScalePercent())
        store.setCustomTextScalePercent(132)
        assertEquals(130, store.getCustomTextScalePercent())

        // Other accessibility toggles + high-contrast reset
        store.setRespectSystemLargerText(false)
        store.setIncreasedReadability(true)
        store.setEnhancedFocusIndicators(false)
        store.setSimplifiedLayout(true)
        store.setReducedMotionMode(ReducedMotionMode.ALWAYS_REDUCE)
        store.setThemeMode(ThemeMode.HIGH_CONTRAST)

        val reloaded = AppPreferencesStore(ctx)
        assertFalse(reloaded.isRespectSystemLargerText())
        assertTrue(reloaded.isIncreasedReadability())
        assertFalse(reloaded.isEnhancedFocusIndicators())
        assertTrue(reloaded.isSimplifiedLayout())
        assertEquals(ReducedMotionMode.ALWAYS_REDUCE, reloaded.getReducedMotionMode())

        reloaded.resetAccessibilityPreferences()
        assertEquals(85, reloaded.getCustomTextScalePercent())
        assertFalse(reloaded.isRespectSystemLargerText())
        assertFalse(reloaded.isIncreasedReadability())
        assertTrue(reloaded.isEnhancedFocusIndicators())
        assertFalse(reloaded.isSimplifiedLayout())
        assertEquals(ReducedMotionMode.FOLLOW_SYSTEM, reloaded.getReducedMotionMode())
        assertEquals(ThemeMode.SYSTEM, reloaded.getThemeMode())
    }

    @Test
    fun localeHelper_preventsDoubleScalingAndRespectsLargerSystemScale() {
        val base = ApplicationProvider.getApplicationContext<Context>()

        // Following system preserves OS scale
        assertEquals(1.5f, LocaleHelper.resolveEffectiveFontScale(1.5f, null, true), 0.001f)

        // When respectLargerSystem = true and system = 1.5f, custom 120% must NOT shrink below 1.5f
        assertEquals(1.5f, LocaleHelper.resolveEffectiveFontScale(1.5f, 120, respectLargerSystem = true), 0.001f)
        // Custom 185% exceeds 1.5f so takes 1.85f
        assertEquals(1.85f, LocaleHelper.resolveEffectiveFontScale(1.5f, 185, respectLargerSystem = true), 0.001f)
        // When respectLargerSystem = false, custom 120% takes effect directly
        assertEquals(1.2f, LocaleHelper.resolveEffectiveFontScale(1.5f, 120, respectLargerSystem = false), 0.001f)

        // Fine-grained custom scales below a 110% system setting must apply exactly,
        // rather than being rounded up to the system scale or multiplied twice.
        for (percent in listOf(105, 100, 95, 90, 85)) {
            assertEquals(
                percent / 100f,
                LocaleHelper.resolveEffectiveFontScale(1.10f, percent, respectLargerSystem = false),
                0.001f
            )
        }
        assertEquals(1.10f, LocaleHelper.resolveEffectiveFontScale(1.10f, 105, respectLargerSystem = true), 0.001f)
        val belowSystemContext = LocaleHelper.wrapContext(base, LocaleMode.EN_IN, 1.05f)
        assertEquals(1.05f, belowSystemContext.resources.configuration.fontScale, 0.001f)

        // Repeatedly wrapping context sets exact fontScale without multiplying
        val wrapped1 = LocaleHelper.wrapContext(base, LocaleMode.EN_IN, 1.75f)
        assertEquals(1.75f, wrapped1.resources.configuration.fontScale, 0.001f)
        val wrapped2 = LocaleHelper.wrapContext(wrapped1, LocaleMode.RU_RU, 1.75f)
        assertEquals(1.75f, wrapped2.resources.configuration.fontScale, 0.001f)
    }

    @Test
    fun reducedMotion_respectsAppOverrideAndSystemSetting() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()

        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        assertFalse(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.FOLLOW_SYSTEM))
        assertTrue(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.ALWAYS_REDUCE))
        assertFalse(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.STANDARD))

        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertTrue(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.FOLLOW_SYSTEM))
        assertTrue(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.ALWAYS_REDUCE))
        assertFalse(A11yHelper.prefersReducedMotion(ctx, ReducedMotionMode.STANDARD))
    }

    @Test
    fun visualConfig_suppressesCamoPatternAndStrengthensReadability() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val standard = FrostTheme.resolve(
            ctx,
            ThemeMode.LIGHT,
            WinterThemeId.SNOW_CAMOUFLAGE,
            FrostVisualConfig(increasedReadability = false, enhancedFocusIndicators = false, simplifiedLayout = false)
        )
        assertTrue(FrostTheme.canvasBackground(standard) !is ColorDrawable)
        assertEquals(2, FrostTheme.focusStrokeWidthDp(standard))

        val enhanced = FrostTheme.resolve(
            ctx,
            ThemeMode.LIGHT,
            WinterThemeId.SNOW_CAMOUFLAGE,
            FrostVisualConfig(increasedReadability = true, enhancedFocusIndicators = true, simplifiedLayout = true)
        )
        assertTrue("simplifiedLayout must replace camo pattern with solid ColorDrawable", FrostTheme.canvasBackground(enhanced) is ColorDrawable)
        assertTrue("increasedReadability must raise divider/border width >= 2dp", enhanced.borderWidthDp >= 2)
        assertEquals(3, FrostTheme.focusStrokeWidthDp(enhanced))
        assertTrue(
            "increasedReadability must keep or boost textSecondary contrast",
            FrostTheme.contrastRatio(enhanced.textSecondary, enhanced.surface) >=
                FrostTheme.contrastRatio(standard.textSecondary, standard.surface)
        )
    }

    @Test
    fun all40WinterPalettesAndHighContrast_meetCompleteWcag22ContrastTargets() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val allPalettes = mutableListOf<Pair<String, com.frostready.app.ui.theme.FrostPalette>>()
        for (id in WinterThemeId.entries) {
            allPalettes.add("${id.name}_LIGHT" to FrostTheme.resolve(ctx, ThemeMode.LIGHT, id))
            allPalettes.add("${id.name}_DARK" to FrostTheme.resolve(ctx, ThemeMode.DARK, id))
        }
        allPalettes.add("HIGH_CONTRAST" to FrostTheme.HighContrast)

        for ((label, p) in allPalettes) {
            assertTrue("$label textPrimary/bg < 4.5", FrostTheme.contrastRatio(p.textPrimary, p.background) >= 4.5)
            assertTrue("$label textSecondary/surface < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.surface) >= 4.5)
            assertTrue("$label onPrimary/primary < 4.5", FrostTheme.contrastRatio(p.onPrimary, p.primary) >= 4.5)
            assertTrue("$label onSecondary/secondary < 4.5", FrostTheme.contrastRatio(p.onSecondary, p.secondary) >= 4.5)
            assertTrue("$label onPrimaryContainer/primaryContainer < 4.5", FrostTheme.contrastRatio(p.onPrimaryContainer, p.primaryContainer) >= 4.5)
            assertTrue("$label onSuccessContainer/successContainer < 4.5", FrostTheme.contrastRatio(p.onSuccessContainer, p.successContainer) >= 4.5)
            assertTrue("$label onWarningContainer/warningContainer < 4.5", FrostTheme.contrastRatio(p.onWarningContainer, p.warningContainer) >= 4.5)
            assertTrue("$label onErrorContainer/errorContainer < 4.5", FrostTheme.contrastRatio(p.onErrorContainer, p.errorContainer) >= 4.5)
            assertTrue("$label error/surface < 4.5", FrostTheme.contrastRatio(p.error, p.surface) >= 4.5)
            assertTrue("$label primary/surface < 3.0", FrostTheme.contrastRatio(p.primary, p.surface) >= 3.0)
            assertTrue("$label secondary/surface < 3.0", FrostTheme.contrastRatio(p.secondary, p.surface) >= 3.0)
            assertTrue("$label chartFill/surface < 3.0", FrostTheme.contrastRatio(p.chartFill, p.surface) >= 3.0)
            assertTrue("$label focusStroke/surface < 3.0", FrostTheme.contrastRatio(p.focusStroke, p.surface) >= 3.0)
            assertTrue("$label nav unselected contrast < 4.5", FrostTheme.contrastRatio(p.textSecondary, p.navBar) >= 4.5)
            assertTrue("$label nav selected contrast < 3.0", FrostTheme.contrastRatio(p.primary, p.navBar) >= 3.0)
            assertTrue(
                "$label disabledText/disabledContainer < 2.5",
                FrostTheme.contrastRatio(p.disabledText, p.disabledContainer) >= 2.5
            )
        }
    }

    @Test
    fun themeSettings_draftPreviewApplyCancelAndResetWorkProperly() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val actions = RecordingActions()
        val stateWithDraft = AppScreenState(
            themeMode = ThemeMode.LIGHT,
            winterThemeId = WinterThemeId.RUSSIAN_WINTER_CLASSIC,
            draftThemeMode = ThemeMode.DARK,
            draftWinterThemeId = WinterThemeId.AURORA_BOREALIS
        )
        val palette = FrostTheme.resolve(ctx, stateWithDraft.themeMode, stateWithDraft.winterThemeId)
        val rc = ScreenRenderContext(ctx, palette, stateWithDraft, actions)

        val container = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderThemeSettings(rc, container)

        val texts = collectTexts(container)
        assertTrue(
            "Expected pending draft badge in preview",
            texts.any { it.contains(ctx.getString(R.string.theme_pending_badge)) }
        )
        assertTrue(
            "Expected simulated validation error sample in preview",
            texts.any { it.contains(ctx.getString(R.string.theme_preview_error_sample)) }
        )

        val applyBtn = findButtonByText(container, ctx.getString(R.string.theme_apply_btn))
        val cancelBtn = findButtonByText(container, ctx.getString(R.string.theme_cancel_btn))
        val resetBtn = findButtonByText(container, ctx.getString(R.string.theme_reset_btn))
        assertNotNull(applyBtn)
        assertNotNull(cancelBtn)
        assertNotNull(resetBtn)

        cancelBtn!!.performClick()
        applyBtn!!.performClick()
        resetBtn!!.performClick()

        assertEquals(1, actions.cancelDraftCalls)
        assertEquals(1, actions.applyDraftCalls)
        assertEquals(1, actions.resetThemeCalls)
    }

    @Test
    fun accessibilitySettings_isDiscoverableFromAllFourEntryPoints() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
        val actions = RecordingActions()
        val rc = ScreenRenderContext(ctx, palette, AppScreenState(), actions)

        // 1. Global TopBar action
        var topBarClicks = 0
        val topBar = NavigationChrome.topBar(
            context = ctx,
            palette = palette,
            title = ctx.getString(R.string.app_name),
            showBack = false,
            showSearchAction = true,
            showSettingsAction = true,
            onBack = {},
            onSearch = {},
            onSettings = {},
            showAccessibilityAction = true,
            onAccessibility = { topBarClicks++ }
        )
        val topA11yBtn = findViewByContentDesc(topBar, ctx.getString(R.string.nav_accessibility))
        assertNotNull("TopBar must include Accessibility button", topA11yBtn)
        topA11yBtn!!.performClick()
        assertEquals(1, topBarClicks)

        // 2. Onboarding header shortcut
        var onboardingClicks = 0
        val onboarding = EntryScreens.buildOnboarding(
            context = ctx,
            palette = palette,
            pageIndex = 0,
            fromSettings = false,
            onPageChanged = {},
            onFinish = {},
            onOpenAccessibility = { onboardingClicks++ }
        )
        val onbA11yBtn = findViewByContentDesc(onboarding, ctx.getString(R.string.nav_accessibility))
        assertNotNull("Onboarding must include Accessibility shortcut button", onbA11yBtn)
        onbA11yBtn!!.performClick()
        assertEquals(1, onboardingClicks)

        // 3. Main Settings hub
        val settingsCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderSettings(rc, settingsCol)
        val settingsRow = findClickableContainingText(settingsCol, ctx.getString(R.string.a11y_settings_title))
        assertNotNull("Settings screen must include Accessibility row", settingsRow)
        settingsRow!!.performClick()

        // 4. Accessibility Statement cross-link
        val statementCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderAccessibilityStatement(rc, statementCol)
        val statementRow = findClickableContainingText(statementCol, ctx.getString(R.string.a11y_settings_title))
        assertNotNull("AccessibilityStatement must link directly to AccessibilitySettings", statementRow)
        statementRow!!.performClick()

        assertEquals(listOf(ScreenRoute.AccessibilitySettings, ScreenRoute.AccessibilitySettings), actions.navigated)
    }

    @Test
    fun accessibilitySettings_rendersSliderBoundsPreviewSwitchesAndReset() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val actions = RecordingActions()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)

        // Render at minimum bound (50%)
        val minState = AppScreenState(customTextScalePercent = 50, systemTextScalePercent = 100)
        val minCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderAccessibilitySettings(ScreenRenderContext(ctx, palette, minState, actions), minCol)

        val seekBar = findFirstOfType(minCol, SeekBar::class.java)
        assertNotNull(seekBar)
        assertEquals(30, seekBar!!.max)
        assertEquals(0, seekBar.progress)

        val minusAtMin = findButtonByText(minCol, ctx.getString(R.string.a11y_scale_decrease))
        val plusAtMin = findButtonByText(minCol, ctx.getString(R.string.a11y_scale_increase))
        assertNotNull(minusAtMin)
        assertNotNull(plusAtMin)
        assertFalse("-5% must be disabled at 50%", minusAtMin!!.isEnabled)
        assertTrue("+5% must be enabled at 50%", plusAtMin!!.isEnabled)
        plusAtMin.performClick()
        assertTrue(actions.setScaleCalled)
        assertEquals(55, actions.lastCustomScale)

        // Render at maximum bound (200%)
        val maxState = AppScreenState(customTextScalePercent = 200, systemTextScalePercent = 100)
        val maxCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderAccessibilitySettings(ScreenRenderContext(ctx, palette, maxState, actions), maxCol)
        val minusAtMax = findButtonByText(maxCol, ctx.getString(R.string.a11y_scale_decrease))
        val plusAtMax = findButtonByText(maxCol, ctx.getString(R.string.a11y_scale_increase))
        assertTrue("-5% must be enabled at 200%", minusAtMax!!.isEnabled)
        assertFalse("+5% must be disabled at 200%", plusAtMax!!.isEnabled)

        // Motion card & Reset all
        findClickableContainingText(maxCol, ctx.getString(R.string.a11y_motion_always_reduce))!!.performClick()
        assertEquals(ReducedMotionMode.ALWAYS_REDUCE, actions.lastMotionMode)

        findButtonByText(maxCol, ctx.getString(R.string.a11y_reset_all_btn))!!.performClick()
        assertEquals(1, actions.resetA11yCalls)

        // Switches present for Respect system larger, High-Contrast, Increased Readability, Focus Indicators, Simplified Layout
        assertEquals(5, countOfType(maxCol, Switch::class.java))
    }

    @Test
    fun formDialogs_haveLinkedLabelsRequiredMarkersHelpersValidationFocusAndRestore() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val themed = android.view.ContextThemeWrapper(base, android.R.style.Theme_Material_Light_Dialog_Alert)
        var dismissed = 0

        FormDialogs.showTaskDialog(
            context = themed,
            existing = null,
            supplies = emptyList(),
            maintenance = emptyList(),
            submit = { draft, _, cb ->
                if (draft.title.isBlank()) cb(AppResult.Failure("Required", ValidationError.TITLE_REQUIRED))
            },
            onSaved = {},
            isDarkTheme = false,
            onDismiss = { dismissed++ }
        )

        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        val dialog = ShadowAlertDialog.getLatestAlertDialog()
        assertNotNull("Expected AlertDialog to be displayed", dialog)
        val decor = dialog.window!!.decorView
        val allText = collectTexts(decor)
        assertTrue(allText.any { it.contains(base.getString(R.string.form_required_marker)) })
        assertTrue(allText.any { it.contains(base.getString(R.string.form_optional_marker)) })
        assertTrue(allText.any { it.contains(base.getString(R.string.form_date_format_help)) })

        // Verify labelFor wiring on labels
        val labelsWithFor = collectViewsOfType(decor, TextView::class.java).filter { it.labelFor != View.NO_ID }
        assertTrue("Expected multiple TextViews with labelFor set", labelsWithFor.size >= 4)

        // Submitting empty title displays assertive error banner without dismissing dialog
        val saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        assertTrue(saveBtn.minimumHeight >= FrostTheme.dp(themed, 48))
        saveBtn.performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        val errorBanner = collectViewsOfType(decor, TextView::class.java)
            .firstOrNull { it.accessibilityLiveRegion == View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE && it.visibility == View.VISIBLE }
        assertNotNull("Expected visible assertive validation banner", errorBanner)

        dialog.dismiss()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        assertEquals(1, dismissed)
    }

    @Test
    fun reflowAt200PercentScale_stacksPairsWrapsBadgesAndPreserves48dpTargets() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "reflow_a11y_${System.nanoTime()}.db"
        val dbFile = base.getDatabasePath(dbName)
        val db = FrostDatabase(base, dbName = dbName)
        val repo = SqliteFrostRepository(db)

        try {
            val baseState = AppScreenState(
                snapshot = repo.getDashboardSnapshot(),
                tasks = repo.getTasks(),
                supplies = repo.getSupplies(),
                maintenance = repo.getMaintenance()
            )
            val actions = RecordingActions()

            for (widthDp in listOf(320, 360, 800)) {
                val cfg = Configuration(base.resources.configuration).apply {
                    fontScale = 2.0f
                    screenWidthDp = widthDp
                    smallestScreenWidthDp = minOf(widthDp, 480)
                }
                val ctx = base.createConfigurationContext(cfg)
                val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
                val rc = ScreenRenderContext(ctx, palette, baseState, actions)

                // Compact phones (<520dp) stack pairs vertically at >=145% scale; tablets (>=520dp) stay side-by-side
                val expectStacked = widthDp < 520
                assertEquals(expectStacked, FrostUi.shouldStackPairs(ctx))

                val pair = FrostUi.responsivePair(
                    ctx,
                    FrostUi.primaryButton(ctx, palette, "Apply") {},
                    FrostUi.outlinedButton(ctx, palette, "Cancel") {}
                )
                assertEquals(if (expectStacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL, pair.orientation)

                // Measure WrapLayout with 200% fontScale children at 320dp width and ensure vertical wrapping occurs cleanly
                val wrap = FrostUi.wrappingBadgeRow(ctx).apply {
                    addView(FrostUi.badge(ctx, palette, "Priority High Badge Long", palette.primaryContainer, palette.onPrimaryContainer))
                    addView(FrostUi.badge(ctx, palette, "Due Soon Warning Label", palette.warningContainer, palette.onWarningContainer))
                    addView(FrostUi.badge(ctx, palette, "Expiring Item Label", palette.errorContainer, palette.onErrorContainer))
                }
                val widthPx = FrostTheme.dp(ctx, widthDp)
                wrap.measure(
                    View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                assertTrue("Expected positive measured height for wrapped badges", wrap.measuredHeight > 0)

                val dash = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                DashboardAndOverviewScreens.renderDashboard(rc, dash)
                assertTrue(dash.childCount > 0)

                val checklist = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                ChecklistAndTaskScreens.renderChecklist(rc, checklist)
                assertTrue(checklist.childCount > 0)

                val a11yCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
                SettingsAndInfoScreens.renderAccessibilitySettings(rc, a11yCol)
                assertTrue(a11yCol.childCount > 0)

                val topBar = NavigationChrome.topBar(
                    ctx, palette, ctx.getString(R.string.a11y_settings_title), null,
                    showBack = true, showSearchAction = true, showSettingsAction = true,
                    onBack = {}, onSearch = {}, onSettings = {}, showAccessibilityAction = false
                )
                val minTouch = FrostTheme.dp(ctx, 48)
                for (clickable in collectClickableViews(topBar)) {
                    assertTrue(clickable.layoutParams.width >= minTouch)
                    assertTrue(clickable.layoutParams.height >= minTouch)
                }
            }
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun keyboardActivationAndSemantics_setPaneTitlesHeadingsAndEnterSpaceClick() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)

        val activity = org.robolectric.Robolectric.buildActivity(android.app.Activity::class.java)
            .setup()
            .get()
        val host = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        var chipClicks = 0
        val chip = FrostUi.chip(activity, palette, "High priority", selected = false) { chipClicks++ }
        host.addView(chip)
        var cardClicks = 0
        val card = FrostUi.card(activity, palette, onClick = { cardClicks++ })
        card.addView(FrostUi.bodyText(activity, palette, "Clickable card"))
        host.addView(card)
        activity.setContentView(host)
        host.measure(
            View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY)
        )
        host.layout(0, 0, 600, 600)

        assertTrue(chip.requestFocus())
        chip.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        chip.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        chip.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE))
        chip.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SPACE))
        assertEquals("Enter and Space must activate custom chip controls", 2, chipClicks)

        assertTrue(card.requestFocus())
        assertTrue(card.isFocused)
        card.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        card.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        card.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE))
        card.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SPACE))
        assertEquals("Enter and Space must activate clickable cards", 2, cardClicks)

        val disabled = FrostUi.disabledButton(ctx, palette, "Unavailable")
        assertFalse(disabled.isEnabled)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val node = android.view.accessibility.AccessibilityNodeInfo.obtain()
            disabled.onInitializeAccessibilityNodeInfo(node)
            assertFalse(node.isEnabled)
            assertEquals(ctx.getString(R.string.a11y_disabled_state), node.stateDescription?.toString())
        }

        val heading = FrostUi.sectionTitle(ctx, palette, "Section Header")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            assertTrue(heading.isAccessibilityHeading)
        }

        val pane = LinearLayout(ctx)
        A11yHelper.setPaneTitle(pane, "Accessibility")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            assertEquals("Accessibility", pane.accessibilityPaneTitle?.toString())
        }

        val ring = ReadinessRingView(ctx, palette, 84)
        assertTrue(ring.contentDescription.toString().contains("84"))
        assertTrue(ring.contentDescription.toString().contains("80"))

        val progress = FrostUi.progressBar(ctx, palette, 62, palette.chartFill, label = "Heating")
        assertTrue(progress.contentDescription.toString().contains("Heating"))
        assertTrue(progress.contentDescription.toString().contains("62"))
        assertTrue(progress.contentDescription.toString().contains("80"))
    }

    @Test
    fun corruptedAccessibilityPreferences_recoverSafelyToDefaults() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val raw = ctx.getSharedPreferences("frostready_prefs", Context.MODE_PRIVATE)
        raw.edit().clear()
            .putInt("theme_mode", 9999)
            .putInt("winter_theme_id", 123)
            .putBoolean("reduced_motion_mode", true)
            .putString("custom_text_scale_percent", "invalid_nan")
            .putInt("respect_system_larger_text", 42)
            .putString("increased_readability", "corrupt")
            .commit()

        val store = AppPreferencesStore(ctx)
        assertEquals(ThemeMode.SYSTEM, store.getThemeMode())
        assertEquals(WinterThemeId.RUSSIAN_WINTER_CLASSIC, store.getWinterThemeId())
        assertEquals(ReducedMotionMode.FOLLOW_SYSTEM, store.getReducedMotionMode())
        assertEquals(85, store.getCustomTextScalePercent())
        assertFalse(store.isRespectSystemLargerText())
        assertFalse(store.isIncreasedReadability())

        // Negative stored integer scale reverts cleanly to the 85% app default
        raw.edit().putInt("custom_text_scale_percent", -50).commit()
        assertEquals(85, store.getCustomTextScalePercent())
    }

    @Test
    fun functionalAreas_exposeReadinessTableHeatingGuidanceUnitHelpersAndStatementLinks() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val cfg = Configuration(base.resources.configuration).apply {
            fontScale = 1.0f
            screenWidthDp = 360
            smallestScreenWidthDp = 360
        }
        val ctx = base.createConfigurationContext(cfg)
        val db = FrostDatabase(ctx)
        val repo = SqliteFrostRepository(db)
        val snap = repo.getDashboardSnapshot()
        val state = AppScreenState(
            snapshot = snap,
            tasks = repo.getTasks(),
            supplies = repo.getSupplies(),
            maintenance = repo.getMaintenance()
        )
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
        val actions = RecordingActions()
        val rc = ScreenRenderContext(ctx, palette, state, actions)

        // Dashboard shows readiness level badge and incomplete summary
        val dashBox = LinearLayout(ctx)
        DashboardAndOverviewScreens.renderDashboard(rc, dashBox)
        val dashTexts = collectTexts(dashBox)
        assertTrue(dashTexts.any { it.contains(ResourceLabels.readinessLevel(ctx, snap.overallReadinessPercent, true)) })
        assertTrue(dashTexts.any { it.contains("Pending tasks") || it.contains("Tasks: on track") })

        // Readiness overview exposes a real accessible TableLayout with localized headers and weighted rows.
        val overviewBox = LinearLayout(ctx)
        DashboardAndOverviewScreens.renderReadinessOverview(rc, overviewBox)
        val overviewTexts = collectTexts(overviewBox)
        assertTrue(overviewTexts.contains(ctx.getString(R.string.a11y_readiness_table_title)))
        val readinessTables = collectViewsOfType(overviewBox, android.widget.TableLayout::class.java)
        assertTrue("Readiness summary must be a real TableLayout", readinessTables.isNotEmpty())
        val readinessTableTexts = collectTexts(readinessTables.first())
        assertTrue(readinessTableTexts.contains(ctx.getString(R.string.table_metric)))
        assertTrue(readinessTableTexts.contains(ctx.getString(R.string.table_weight)))
        assertTrue(readinessTableTexts.contains("60%"))

        // Categories shows localized Heating & Insulation guidance and non-color status text
        val catBox = LinearLayout(ctx)
        DashboardAndOverviewScreens.renderCategories(rc, catBox)
        val catTexts = collectTexts(catBox)
        assertTrue(catTexts.contains(ctx.getString(R.string.cat_guide_heating)))
        assertTrue(catTexts.contains(ctx.getString(R.string.cat_guide_insulation)))

        // Checklist and Maintenance expose non-positional descriptions and category guidance
        val checklistBox = LinearLayout(ctx)
        val heatingState = state.copy(taskCategoryFilter = ReadinessCategory.HEATING)
        ChecklistAndTaskScreens.renderChecklist(ScreenRenderContext(ctx, palette, heatingState, actions), checklistBox)
        assertTrue(collectTexts(checklistBox).any { it.contains(ctx.getString(R.string.cat_guide_heating)) })

        val maintBox = LinearLayout(ctx)
        InventoryAndMaintenanceScreens.renderMaintenance(rc, maintBox)
        assertTrue(collectTexts(maintBox).any { it.contains("Maintenance:") && it.contains("completed") })

        // Onboarding exposes Accessibility Statement before onboarding finishes; Help links to it; Statement has issue-reporting contacts
        var statementClicks = 0
        val onboarding = EntryScreens.buildOnboarding(
            context = ctx,
            palette = palette,
            pageIndex = 0,
            fromSettings = false,
            onPageChanged = {},
            onFinish = {},
            onOpenAccessibility = {},
            onOpenAccessibilityStatement = { statementClicks++ }
        )
        val stmtBtn = onboarding.findViewWithTag<View>(EntryScreens.TAG_ONBOARDING_STATEMENT_BTN)
        assertNotNull("Onboarding must expose Accessibility Statement before completion", stmtBtn)
        stmtBtn.performClick()
        assertEquals(1, statementClicks)

        val helpBox = LinearLayout(ctx)
        SettingsAndInfoScreens.renderHelp(rc, helpBox)
        findClickableContainingText(helpBox, ctx.getString(R.string.accessibility_title))?.performClick()
        assertTrue(actions.navigated.contains(ScreenRoute.AccessibilityStatement))

        val statementBox = LinearLayout(ctx)
        SettingsAndInfoScreens.renderAccessibilityStatement(rc, statementBox)
        val stmtTexts = collectTexts(statementBox)
        assertTrue(stmtTexts.contains(ctx.getString(R.string.a11y_h6)))
        assertTrue(stmtTexts.any { it.contains("TalkBack") && it.contains("Switch Access") })
        assertTrue(stmtTexts.any { it.contains("cyber.litigation.advisor@gmail.com") })
        assertNull("Accessibility Statement must not duplicate the verified email contact action", findButtonByText(statementBox, ctx.getString(R.string.publisher_email_btn)))
        assertNull("Accessibility Statement must not duplicate the publisher telephone action", findButtonByText(statementBox, ctx.getString(R.string.publisher_call_btn)))
        assertNull("Accessibility Statement must not duplicate the professional profile action", findButtonByText(statementBox, ctx.getString(R.string.publisher_web_btn)))
        assertTrue("Accessibility feedback contact details must remain visible", stmtTexts.any { it.contains("cyber.litigation.advisor@gmail.com") })
        db.close()
    }

    @Test
    fun checklistAndMaintenance_preservePredictableFocusAfterCompletionToggle() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        AppPreferencesStore(base).apply {
            setOnboardingCompleted(true)
            setThemeMode(ThemeMode.LIGHT)
        }
        val db = FrostDatabase(base)
        val repo = SqliteFrostRepository(db)
        val firstTaskRes = repo.saveTask(
            com.frostready.app.data.repository.TaskDraft(
                title = "Check boiler pressure",
                description = "",
                category = ReadinessCategory.HEATING,
                subcategory = "",
                priority = com.frostready.app.domain.model.TaskPriority.HIGH,
                dueDate = "2026-12-28",
                notes = "",
                done = false
            ),
            null
        ) as AppResult.Success
        val firstMaintRes = repo.saveMaintenance(
            com.frostready.app.data.repository.MaintenanceDraft(
                title = "Clean furnace filter",
                category = MaintenanceCategory.HEATING,
                dueDate = "2026-12-28",
                completedDate = null,
                done = false,
                recurrenceRaw = "90",
                notes = ""
            ),
            null
        ) as AppResult.Success
        val firstTaskId = firstTaskRes.value.id
        val firstMaintId = firstMaintRes.value.id
        db.close()

        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        waitBackground(activity)
        val contentRoot = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
        contentRoot.findViewWithTag<View>(EntryScreens.TAG_SPLASH_ROOT)?.performClick()
        shadowOf(activity.mainLooper).idle()

        // Simulate keyboard/switch-access mode (non-touch) where input focus moves across checkboxes and live summaries
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)

        // Toggle task while ALL filter is active -> focus remains on that exact task checkbox
        activity.navigate(ScreenRoute.Checklist)
        shadowOf(activity.mainLooper).idle()
        val taskCheck = contentRoot.findViewWithTag<CheckBox>("task_check_$firstTaskId")
        assertNotNull("Expected deterministic checkbox tag task_check_$firstTaskId", taskCheck)
        assertTrue(taskCheck!!.requestFocus())
        taskCheck.performClick()
        waitUntil(activity) {
            val cb = contentRoot.findViewWithTag<CheckBox>("task_check_$firstTaskId")
            val focused = activity.currentFocus ?: activity.window.decorView.findFocus()
            cb != null && cb.isChecked && focused == cb
        }
        val refocusedTask = contentRoot.findViewWithTag<CheckBox>("task_check_$firstTaskId")
        assertNotNull(refocusedTask)
        assertTrue("Task checkbox must reflect completed state", refocusedTask!!.isChecked)
        assertTrue("Task checkbox must regain focus after toggle", refocusedTask.isFocused)
        assertEquals(
            refocusedTask,
            activity.currentFocus ?: activity.window.decorView.findFocus()
        )

        // Toggle maintenance while PENDING filter is active -> item leaves list -> focus lands predictably on count summary
        activity.updateMaintenanceFilters("", null, MaintenanceFilter.PENDING)
        activity.navigate(ScreenRoute.Maintenance)
        shadowOf(activity.mainLooper).idle()
        val maintCheck = contentRoot.findViewWithTag<CheckBox>("maint_check_$firstMaintId")
        assertNotNull(maintCheck)
        assertTrue(maintCheck!!.requestFocus())
        maintCheck.performClick()
        waitBackground(activity)
        shadowOf(activity.mainLooper).idle()
        waitUntil(activity) {
            val cbGone = contentRoot.findViewWithTag<View>("maint_check_$firstMaintId") == null
            val fallback = contentRoot.findViewWithTag<View>(InventoryAndMaintenanceScreens.TAG_MAINT_COUNT)
            val focused = activity.currentFocus ?: activity.window.decorView.findFocus()
            cbGone && fallback != null && focused == fallback
        }
        val countFallback = contentRoot.findViewWithTag<View>(InventoryAndMaintenanceScreens.TAG_MAINT_COUNT)
        assertNotNull(countFallback)
        controller.pause().stop().destroy()
    }

    @Test
    fun notifications_useLocaleFormattingExplicitActionAndDoNotLeakAccessibilityPrefs() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        AppPreferencesStore(base).apply {
            setLocaleMode(LocaleMode.RU_RU)
            setCustomTextScalePercent(200)
            setIncreasedReadability(true)
        }
        val ruCtx = LocaleHelper.wrapContext(base, LocaleMode.RU_RU)
        val helper = object : NotificationHelper(base) {
            override fun hasRuntimePermission(): Boolean = true
            override fun areNotificationsAllowed(): Boolean = true
        }
        val nm = base.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = shadowOf(nm)

        val item = ReminderItem(
            reminderKey = "task:42:due_today",
            targetType = ReminderTargetType.TASK,
            entityId = 42L,
            title = "Проверка котла",
            dateIso = "2026-12-26",
            kind = ReminderKind.DUE_TODAY
        )
        assertTrue(helper.notifyItem(item))
        val notif = shadowNm.allNotifications.last()
        val title = notif.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = notif.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val expectedRuDate = LocaleHelper.formatDisplayDate(ruCtx, "2026-12-26")
        assertTrue("Expected Russian notification title: $title", title.contains("Срок сегодня"))
        assertTrue("Expected localized date '$expectedRuDate' in body: $body", body.contains(expectedRuDate))
        assertTrue("Expected destination section in body: $body", body.contains(ruCtx.getString(R.string.tab_checklist)))
        assertNotNull("Explicit notification action button required for accessibility", notif.actions?.firstOrNull())
        assertFalse("Accessibility preferences must never be added to notification extras", notif.extras.keySet().any { it.contains("scale") || it.contains("readability") })
    }

    @Test
    fun textScaling_exhaustiveFivePercentIncrementsAndLayoutBounds() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = AppPreferencesStore(ctx)

        // Exhaustive verification of all 31 discrete 5% increment steps between 50% and 200%
        for (pct in 50..200 step 5) {
            store.setCustomTextScalePercent(pct)
            assertEquals("Stored percent must equal stepped value", pct, store.getCustomTextScalePercent())
            val resolvedScale = LocaleHelper.resolveEffectiveFontScale(1.0f, pct, respectLargerSystem = false)
            assertEquals("Resolved fontScale must match step percentage", pct / 100f, resolvedScale, 0.001f)
        }

        // Boundary clamping
        store.setCustomTextScalePercent(20)
        assertEquals(50, store.getCustomTextScalePercent())
        store.setCustomTextScalePercent(240)
        assertEquals(200, store.getCustomTextScalePercent())

        // 85% default reset and persistence across separate preference store instances
        store.setCustomTextScalePercent(null)
        assertEquals(85, store.getCustomTextScalePercent())
        store.setCustomTextScalePercent(145)

        val freshStore = AppPreferencesStore(ctx)
        assertEquals(145, freshStore.getCustomTextScalePercent())
        freshStore.resetAccessibilityPreferences()
        assertEquals(85, freshStore.getCustomTextScalePercent())

        // No double-scaling when wrapping configuration context repeatedly
        val baseConfig = Configuration(ctx.resources.configuration).apply { fontScale = 1.0f }
        val baseCtx = ctx.createConfigurationContext(baseConfig)
        val wrapped1 = LocaleHelper.wrapContext(baseCtx, LocaleMode.EN_IN, 1.85f)
        assertEquals(1.85f, wrapped1.resources.configuration.fontScale, 0.001f)
        val wrapped2 = LocaleHelper.wrapContext(wrapped1, LocaleMode.RU_RU, 1.85f)
        assertEquals(1.85f, wrapped2.resources.configuration.fontScale, 0.001f)

        // Layout measurement at 200% font scale across phone and tablet widths
        for (widthDp in listOf(320, 360, 600)) {
            val cfg = Configuration(ctx.resources.configuration).apply {
                fontScale = 2.0f
                screenWidthDp = widthDp
            }
            val scaledCtx = ctx.createConfigurationContext(cfg)
            val palette = FrostTheme.resolve(scaledCtx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
            val card = FrostUi.card(scaledCtx, palette) { }
            card.addView(FrostUi.sectionTitle(scaledCtx, palette, "Winter Heating & Fuel Storage Plan"))
            card.addView(FrostUi.bodyText(scaledCtx, palette, "Check furnace filter and ensure fuel reserves are stocked for severe frost events."))

            val widthPx = FrostTheme.dp(scaledCtx, widthDp)
            card.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            card.layout(0, 0, card.measuredWidth, card.measuredHeight)

            assertTrue("Card measured height must be positive at 200% font scale", card.measuredHeight > 0)
            assertEquals("Card measured width must match container width without clipping", widthPx, card.measuredWidth)
        }
    }

    @Test
    fun semantics_rolesStateDescriptionsHeadingsRequiredMarkersAndNavigationSemantics() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)

        // 1. Role assignment and selection semantics
        val testActionView = View(ctx)
        A11yHelper.applyButtonSemantics(testActionView, roleStateDescription = "Checked", selected = true, enabled = true)
        val info = android.view.accessibility.AccessibilityNodeInfo.obtain()
        testActionView.onInitializeAccessibilityNodeInfo(info)
        assertEquals(Button::class.java.name, info.className.toString())
        assertTrue(info.isSelected)
        assertTrue(info.isEnabled)

        // 2. Disabled button state description
        val disabledBtn = FrostUi.disabledButton(ctx, palette, "Unavailable")
        val disabledInfo = android.view.accessibility.AccessibilityNodeInfo.obtain()
        disabledBtn.onInitializeAccessibilityNodeInfo(disabledInfo)
        assertFalse(disabledInfo.isEnabled)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            assertEquals(ctx.getString(R.string.a11y_disabled_state), disabledInfo.stateDescription?.toString())
        }

        // 3. Heading semantics
        val heading = FrostUi.sectionTitle(ctx, palette, "Heating Maintenance")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            assertTrue(heading.isAccessibilityHeading)
        }

        // 4. Required input labels and labelFor linkage
        val requiredLabel = TextView(ctx).apply {
            text = "Boiler Pressure ${ctx.getString(R.string.form_required_marker)}"
        }
        val requiredInput = EditText(ctx)
        A11yHelper.linkLabelToControl(requiredLabel, requiredInput)
        assertEquals(requiredInput.id, requiredLabel.labelFor)
        assertTrue(requiredInput.contentDescription.toString().contains(ctx.getString(R.string.form_required_marker)))

        // 5. Live region announcements
        val assertiveBanner = TextView(ctx)
        A11yHelper.setAssertiveLiveRegion(assertiveBanner)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE, assertiveBanner.accessibilityLiveRegion)

        val politeCounter = TextView(ctx)
        A11yHelper.setPoliteLiveRegion(politeCounter)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, politeCounter.accessibilityLiveRegion)

        // 6. Navigation bar semantics
        val navBar = NavigationChrome.bottomNavBar(ctx, palette, activeIndex = 0) { }
        val navClickables = collectClickableViews(navBar)
        assertTrue("Bottom navigation bar must include 5 tabs", navClickables.size >= 5)
        assertTrue("Active navigation tab must be marked selected", navClickables[0].isSelected)
        assertFalse("Inactive navigation tab must not be marked selected", navClickables[1].isSelected)

        // 7. Meaningful WCAG 2.2 Level AA conformance badge description
        val badge = android.widget.ImageView(ctx).apply {
            setImageResource(R.drawable.wcag_badge_blue)
            contentDescription = ctx.getString(R.string.wcag_badge_desc)
        }
        val badgeDesc = badge.contentDescription?.toString().orEmpty()
        assertTrue("WCAG badge description must mention WCAG 2.2 AA", badgeDesc.contains("WCAG 2.2") && badgeDesc.contains("AA"))
        assertTrue("WCAG badge must identify conformance", badgeDesc.contains("conformance badge") || badgeDesc.contains("соответствия"))

        // 8. Alternative actions for gesture controls
        // - Text scale slider provides -5% and +5% stepper buttons
        val sliderHost = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        SettingsAndInfoScreens.renderAccessibilitySettings(
            ScreenRenderContext(ctx, palette, AppScreenState(customTextScalePercent = 100), RecordingActions()),
            sliderHost
        )
        val minusBtn = findButtonByText(sliderHost, ctx.getString(R.string.a11y_scale_decrease))
        val plusBtn = findButtonByText(sliderHost, ctx.getString(R.string.a11y_scale_increase))
        assertNotNull("Slider must offer discrete decrease stepper button", minusBtn)
        assertNotNull("Slider must offer discrete increase stepper button", plusBtn)

        // - Splash launch presentation allows tapping anywhere to continue immediately
        val splashView = EntryScreens.buildSplash(ctx, palette) { }
        assertTrue("Splash root must be clickable to allow tap-to-continue", splashView.isClickable)
        val tapHint = splashView.findViewWithTag<View>(EntryScreens.TAG_SPLASH_TAP_HINT)
        assertNotNull("Splash screen must include accessible tap-to-continue affordance", tapHint)
        assertTrue("Tap hint affordance must be clickable", tapHint!!.isClickable)
    }

    @Test
    fun persistence_accessibilityPreferencesSurviveProcessRecreationWithoutDataLeak() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = AppPreferencesStore(ctx)

        // Configure a complete set of accessibility preferences
        store.setCustomTextScalePercent(175)
        store.setThemeMode(ThemeMode.HIGH_CONTRAST)
        store.setWinterThemeId(WinterThemeId.AURORA_BOREALIS)
        store.setLocaleMode(LocaleMode.RU_RU)
        store.setRespectSystemLargerText(false)
        store.setIncreasedReadability(true)
        store.setEnhancedFocusIndicators(true)
        store.setSimplifiedLayout(true)
        store.setReducedMotionMode(ReducedMotionMode.ALWAYS_REDUCE)

        // Recreate preference store to simulate process restart
        val reloadedStore = AppPreferencesStore(ctx)
        assertEquals(175, reloadedStore.getCustomTextScalePercent())
        assertEquals(ThemeMode.HIGH_CONTRAST, reloadedStore.getThemeMode())
        assertEquals(WinterThemeId.AURORA_BOREALIS, reloadedStore.getWinterThemeId())
        assertEquals(LocaleMode.RU_RU, reloadedStore.getLocaleMode())
        assertFalse(reloadedStore.isRespectSystemLargerText())
        assertTrue(reloadedStore.isIncreasedReadability())
        assertTrue(reloadedStore.isEnhancedFocusIndicators())
        assertTrue(reloadedStore.isSimplifiedLayout())
        assertEquals(ReducedMotionMode.ALWAYS_REDUCE, reloadedStore.getReducedMotionMode())

        // Verify zero accessibility preference keys leak into local JSON backups
        val db = FrostDatabase(ctx)
        val repo = SqliteFrostRepository(db)
        val backupPrefs = BackupPreferences(
            themeMode = reloadedStore.getThemeMode(),
            winterThemeId = reloadedStore.getWinterThemeId(),
            localeMode = reloadedStore.getLocaleMode(),
            onboardingCompleted = true
        )
        val reminderSettings = ReminderSettings(
            enabled = true,
            upcomingDaysBefore = 3,
            expiryDaysBefore = 7,
            dailyCheckHour = 9,
            dailyCheckMinute = 0
        )
        val snapshot = repo.createBackupSnapshot(backupPrefs, reminderSettings)
        val backupJson = LocalBackupManager.toJson(snapshot)

        assertFalse("Backup JSON must not leak text scale setting", backupJson.contains("custom_text_scale_percent"))
        assertFalse("Backup JSON must not leak readability setting", backupJson.contains("increased_readability"))
        assertFalse("Backup JSON must not leak focus setting", backupJson.contains("enhanced_focus_indicators"))
        assertFalse("Backup JSON must not leak simplified layout setting", backupJson.contains("simplified_layout"))
        assertFalse("Backup JSON must not leak reduced motion setting", backupJson.contains("reduced_motion_mode"))
        assertFalse("Backup JSON must not leak respect system larger text setting", backupJson.contains("respect_system_larger_text"))
        db.close()

        // Clean up preference state
        reloadedStore.resetAccessibilityPreferences()
    }

    private fun waitBackground(activity: MainActivity) {
        for (i in 0 until 20) {
            Thread.sleep(30)
            shadowOf(activity.mainLooper).idle()
        }
    }

    private fun waitUntil(activity: MainActivity, predicate: () -> Boolean) {
        for (i in 0 until 100) {
            shadowOf(activity.mainLooper).idle()
            if (predicate()) return
            Thread.sleep(30)
        }
        shadowOf(activity.mainLooper).idle()
    }

    private fun collectTexts(root: View): List<String> {
        val out = mutableListOf<String>()
        if (root is TextView && !root.text.isNullOrBlank()) out.add(root.text.toString())
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) out.addAll(collectTexts(root.getChildAt(i)))
        }
        return out
    }

    private fun collectClickableViews(root: View): List<View> {
        val out = mutableListOf<View>()
        if (root.isClickable) out.add(root)
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) out.addAll(collectClickableViews(root.getChildAt(i)))
        }
        return out
    }

    private fun findButtonByText(root: View, text: String): View? {
        if (root is TextView && root.text?.toString() == text) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findButtonByText(root.getChildAt(i), text)?.let { return it }
            }
        }
        return null
    }

    private fun findClickableContainingText(root: View, needle: String): View? {
        if (root.isClickable && collectTexts(root).any { it.contains(needle) }) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findClickableContainingText(root.getChildAt(i), needle)?.let { return it }
            }
        }
        return null
    }

    private fun findViewByContentDesc(root: View, desc: String): View? {
        if (root.contentDescription?.toString() == desc) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findViewByContentDesc(root.getChildAt(i), desc)?.let { return it }
            }
        }
        return null
    }

    private fun <T : View> collectViewsOfType(root: View, clazz: Class<T>): List<T> {
        val out = mutableListOf<T>()
        if (clazz.isInstance(root)) {
            @Suppress("UNCHECKED_CAST")
            out.add(root as T)
        }
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) out.addAll(collectViewsOfType(root.getChildAt(i), clazz))
        }
        return out
    }

    private fun <T : View> findFirstOfType(root: View, clazz: Class<T>): T? =
        collectViewsOfType(root, clazz).firstOrNull()

    private fun <T : View> countOfType(root: View, clazz: Class<T>): Int =
        collectViewsOfType(root, clazz).size
}
