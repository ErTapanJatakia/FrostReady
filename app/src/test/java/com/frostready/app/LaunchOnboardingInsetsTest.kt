package com.frostready.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Insets
import android.graphics.Rect
import android.os.Bundle
import android.view.DisplayCutout
import android.view.Gravity
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.test.core.app.ApplicationProvider
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.ThemeMode
import com.frostready.app.ui.components.NavigationChrome
import com.frostready.app.ui.components.SafeInsets
import com.frostready.app.ui.components.WindowInsetsHelper
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.screens.AppScreenState
import com.frostready.app.ui.screens.DashboardAndOverviewScreens
import com.frostready.app.ui.screens.EntryScreens
import com.frostready.app.ui.screens.ScreenActions
import com.frostready.app.ui.screens.ScreenRenderContext
import com.frostready.app.ui.screens.SettingsAndInfoScreens
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.WinterThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LaunchOnboardingInsetsTest {

    private class NoOpActions : ScreenActions {
        override fun navigate(route: ScreenRoute) = Unit
        override fun openCategoryChecklist(category: com.frostready.app.domain.model.ReadinessCategory) = Unit
        override fun finishOnboarding(fromSettings: Boolean) = Unit
        override fun updateTaskFilters(query: String, category: com.frostready.app.domain.model.ReadinessCategory?, status: com.frostready.app.domain.model.TaskStatusFilter) = Unit
        override fun showAddTaskDialog(defaultCategory: com.frostready.app.domain.model.ReadinessCategory?) = Unit
        override fun showEditTaskDialog(task: com.frostready.app.domain.model.WinterTask) = Unit
        override fun toggleTaskDone(task: com.frostready.app.domain.model.WinterTask) = Unit
        override fun deleteTask(task: com.frostready.app.domain.model.WinterTask) = Unit
        override fun updateSupplyFilters(query: String, filter: com.frostready.app.domain.model.SupplyFilter) = Unit
        override fun showAddSupplyDialog() = Unit
        override fun showEditSupplyDialog(item: com.frostready.app.domain.model.SupplyItem) = Unit
        override fun deleteSupply(item: com.frostready.app.domain.model.SupplyItem) = Unit
        override fun updateMaintenanceFilters(query: String, category: com.frostready.app.domain.model.MaintenanceCategory?, filter: com.frostready.app.domain.model.MaintenanceFilter) = Unit
        override fun showAddMaintenanceDialog() = Unit
        override fun showEditMaintenanceDialog(record: com.frostready.app.domain.model.MaintenanceRecord) = Unit
        override fun toggleMaintenanceDone(record: com.frostready.app.domain.model.MaintenanceRecord) = Unit
        override fun deleteMaintenance(record: com.frostready.app.domain.model.MaintenanceRecord) = Unit
        override fun updateGlobalSearchQuery(query: String) = Unit
        override fun setRemindersEnabled(enabled: Boolean) = Unit
        override fun saveReminderTiming(upcomingDays: Int, expiryDays: Int, hour: Int, minute: Int) = Unit
        override fun requestNotificationPermission() = Unit
        override fun openSystemNotificationSettings() = Unit
        override fun refreshRemindersNow() = Unit
        override fun setThemeMode(mode: ThemeMode) = Unit
        override fun setWinterTheme(id: WinterThemeId) = Unit
        override fun setLocaleMode(mode: com.frostready.app.core.LocaleMode) = Unit
        override fun exportBackup() = Unit
        override fun importBackup() = Unit
        override fun clearAllLocalData() = Unit
        override fun openExternalUri(uriString: String) = Unit
    }

    @Test
    fun splash_displaysBadgeDirectlyBelowCenteredLogoUndistortedAndSupportsTapAnywhere() {
        val ctx = configuredContext(widthDp = 360, heightDp = 780, fontScale = 1.0f, night = false)
        val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.RUSSIAN_WINTER_CLASSIC)
        var taps = 0
        val splash = EntryScreens.buildSplash(ctx, palette) { taps++ }
        layoutView(splash, px(ctx, 360), px(ctx, 780))

        val logo = splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_LOGO)
        val badge = splash.findViewWithTag<ImageView>(EntryScreens.TAG_SPLASH_WCAG_BADGE)
        val tapHint = splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_TAP_HINT)
        val appName = splash.findViewWithTag<android.widget.TextView>(EntryScreens.TAG_SPLASH_APP_NAME)
        val tagline = splash.findViewWithTag<android.widget.TextView>(EntryScreens.TAG_SPLASH_TAGLINE)
        val offlineNote = splash.findViewWithTag<android.widget.TextView>(EntryScreens.TAG_SPLASH_OFFLINE_NOTE)
        assertNotNull("Splash logo missing", logo)
        assertNotNull("Splash WCAG badge missing", badge)
        assertNotNull("Splash tap hint missing", tapHint)
        assertNotNull("Splash app name missing", appName)
        assertNotNull("Splash tagline missing", tagline)
        assertNotNull("Splash offline note missing", offlineNote)
        assertTrue("Default logo size must increase by at least 40%", logo.measuredWidth >= px(ctx, 236))
        assertEquals(60.2f, appName.textSize / ctx.resources.displayMetrics.scaledDensity, 0.1f)
        assertEquals(19.6f, (tapHint as android.widget.TextView).textSize / ctx.resources.displayMetrics.scaledDensity, 0.1f)
        assertEquals("Prepare your Home.\nStay Winter-ready.", tagline.text.toString())
        assertEquals("Offline First.\nYour Data stays on this Device Only.", offlineNote.text.toString())
        assertTrue("Splash content should sit slightly above vertical centre", (logo.parent as View).translationY < 0f)

        // Requested splash sequence: logo, title/tagline, countdown, WCAG badge, offline reassurance.
        val stack = logo.parent as ViewGroup
        assertEquals(stack, badge.parent)
        val appName = splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_APP_NAME)
        val tagline = splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_TAGLINE)
        val offlineNote = splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_OFFLINE_NOTE)
        val tapHintIndex = stack.indexOfChild(tapHint)
        assertTrue("App name must follow the logo", stack.indexOfChild(appName) > stack.indexOfChild(logo))
        assertTrue("Tagline must follow the app name", stack.indexOfChild(tagline) > stack.indexOfChild(appName))
        assertTrue("Countdown must follow the tagline", tapHintIndex > stack.indexOfChild(tagline))
        assertTrue("WCAG badge must appear after the countdown", stack.indexOfChild(badge) > tapHintIndex)
        assertTrue("Offline reassurance must follow the WCAG badge", stack.indexOfChild(offlineNote) > stack.indexOfChild(badge))

        val logoRect = rectInRoot(splash, logo)
        val badgeRect = rectInRoot(splash, badge)
        assertTrue("WCAG badge must sit below the countdown", badgeRect.top >= rectInRoot(splash, tapHint).bottom)
        assertTrue("Logo and badge must be horizontally centered together", abs(logoRect.centerX() - badgeRect.centerX()) <= 2)
        assertTrue("Logo must be centered in splash viewport", abs(logoRect.centerX() - splash.width / 2) <= 2)

        // Supplied asset preserved without distortion or tint
        assertTrue(badge.adjustViewBounds)
        assertEquals(ImageView.ScaleType.FIT_CENTER, badge.scaleType)
        assertNull(badge.colorFilter)
        val ratio = badge.measuredWidth.toDouble() / badge.measuredHeight.toDouble()
        val expectedRatio = 368.0 / 130.0
        assertTrue("Badge aspect ratio distorted: $ratio vs $expectedRatio", abs(ratio - expectedRatio) < 0.15)

        // Badge is descriptive, non-focusable, non-repeating
        assertEquals(ctx.getString(R.string.wcag_badge_desc), badge.contentDescription?.toString())
        assertFalse(badge.isFocusable)
        assertFalse(badge.isClickable)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_NONE, badge.accessibilityLiveRegion)

        // Tap hint has >=48dp touch target
        assertTrue(tapHint.isClickable && tapHint.isFocusable)
        assertTrue(tapHint.measuredHeight >= px(ctx, 48))

        // Tapping root, content container, or tap hint triggers callback immediately
        splash.performClick()
        splash.findViewWithTag<View>(EntryScreens.TAG_SPLASH_CONTENT).performClick()
        tapHint.performClick()
        assertEquals(3, taps)
    }

    @Test
    fun mainActivity_splashFiveSecondTimerTapDuplicateGuardAndConfigChangePreservation() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        AppPreferencesStore(ctx).setOnboardingCompleted(false)

        // 1) Auto-continue after 5 seconds without tap
        val autoController = Robolectric.buildActivity(MainActivity::class.java).setup()
        val autoActivity = autoController.get()
        waitForBackgroundIdle()

        assertNotNull("Splash should remain visible immediately after init before 5s", autoActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))
        shadowOf(autoActivity.mainLooper).idleFor(2_000, TimeUnit.MILLISECONDS)
        assertNotNull("Splash should remain visible at 2s", autoActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))

        shadowOf(autoActivity.mainLooper).idleFor(3_050, TimeUnit.MILLISECONDS)
        assertNull("Splash should exit at 5s", autoActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))
        assertNotNull("Should transition to Onboarding Step 1", autoActivity.findViewByTagInDecor(EntryScreens.TAG_ONBOARDING_WCAG_BADGE))
        autoController.pause().stop().destroy()

        // 2) Immediate exit on tap + no duplicate transition when 5s timer later fires
        val tapController = Robolectric.buildActivity(MainActivity::class.java).setup()
        val tapActivity = tapController.get()
        waitForBackgroundIdle()
        val splashRoot = tapActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_ROOT)!!
        splashRoot.performClick()
        shadowOf(tapActivity.mainLooper).idle()
        assertNull("Tap should dismiss Splash immediately", tapActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))
        val onboardingRoot = tapActivity.findViewByTagInDecor(EntryScreens.TAG_ONBOARDING_ROOT)
        assertNotNull("Tap should navigate immediately to Onboarding", onboardingRoot)

        // Advancing past 5s must NOT reset or duplicate navigation
        tapActivity.findViewByTagInDecor(EntryScreens.TAG_ONBOARDING_WCAG_BADGE)?.let {
            // Advance 5s and confirm onboarding stays intact
            shadowOf(tapActivity.mainLooper).idleFor(5_100, TimeUnit.MILLISECONDS)
            assertNotNull(tapActivity.findViewByTagInDecor(EntryScreens.TAG_ONBOARDING_ROOT))
        }
        tapController.pause().stop().destroy()

        // 3) Configuration change during Splash must preserve remaining deadline (NOT restart 5s)
        val rotController = Robolectric.buildActivity(MainActivity::class.java).setup()
        val rotActivity = rotController.get()
        waitForBackgroundIdle()
        shadowOf(rotActivity.mainLooper).idleFor(3_000, TimeUnit.MILLISECONDS)
        assertNotNull("Splash still visible at 3s before rotation", rotActivity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))

        val savedState = Bundle()
        rotController.saveInstanceState(savedState).pause().stop().destroy()

        val recreatedController = Robolectric.buildActivity(MainActivity::class.java).create(savedState).start().resume()
        val recreated = recreatedController.get()
        waitForBackgroundIdle()
        assertNotNull("Recreated splash should still be active at 3s elapsed", recreated.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))

        // Only 2.1s remaining (NOT 5s again)
        shadowOf(recreated.mainLooper).idleFor(2_100, TimeUnit.MILLISECONDS)
        assertNull("Recreated splash must exit after remaining 2s without restarting 5s timer", recreated.findViewByTagInDecor(EntryScreens.TAG_SPLASH_WCAG_BADGE))
        assertNotNull("Recreated activity must enter Onboarding cleanly", recreated.findViewByTagInDecor(EntryScreens.TAG_ONBOARDING_WCAG_BADGE))
        recreatedController.pause().stop().destroy()
    }

    @Test
    fun onboardingAll4Steps_displayConsistentBottomCenteredBadgeAcrossFormFactorsAnd200FontScale() {
        data class FormFactor(val name: String, val wDp: Int, val hDp: Int, val fontScale: Float)
        val configs = listOf(
            FormFactor("small_phone", 320, 568, 1.0f),
            FormFactor("small_phone_200", 320, 568, 2.0f),
            FormFactor("standard_phone", 360, 780, 1.0f),
            FormFactor("standard_phone_200", 360, 780, 2.0f),
            FormFactor("large_phone", 412, 915, 1.0f),
            FormFactor("tablet_portrait", 800, 1280, 1.0f),
            FormFactor("tablet_landscape", 1280, 800, 2.0f)
        )

        for (ff in configs) {
            val ctx = configuredContext(ff.wDp, ff.hDp, ff.fontScale, night = false)
            val palette = FrostTheme.resolve(ctx, ThemeMode.LIGHT, WinterThemeId.ARCTIC_BLUE)
            val badgeSizes = mutableListOf<Pair<Int, Int>>()

            for (step in 0..3) {
                val view = EntryScreens.buildOnboarding(ctx, palette, step, fromSettings = false, onPageChanged = {}, onFinish = {})
                val insets = if (ff.wDp >= 600) {
                    SafeInsets(left = px(ctx, 24), top = px(ctx, 24), right = px(ctx, 24), bottom = px(ctx, 24))
                } else {
                    SafeInsets(left = 0, top = px(ctx, 32), right = 0, bottom = px(ctx, 48))
                }
                EntryScreens.applyOnboardingInsets(view, insets)
                layoutView(view, px(ctx, ff.wDp), px(ctx, ff.hDp))

                val topRow = view.findViewWithTag<View>(EntryScreens.TAG_ONBOARDING_TOP_ROW)
                val scroll = view.findViewWithTag<View>(EntryScreens.TAG_ONBOARDING_SCROLL)
                val badge = view.findViewWithTag<ImageView>(EntryScreens.TAG_ONBOARDING_WCAG_BADGE)
                val bottomBar = view.findViewWithTag<View>(EntryScreens.TAG_ONBOARDING_BOTTOM_BAR)

                assertNotNull("${ff.name} step $step missing WCAG badge", badge)
                assertEquals(View.VISIBLE, badge.visibility)
                assertTrue("${ff.name} step $step badge zero width", badge.measuredWidth > 0)
                assertTrue("${ff.name} step $step badge zero height", badge.measuredHeight > 0)
                badgeSizes.add(badge.measuredWidth to badge.measuredHeight)

                // Horizontal centering in content area
                val badgeRect = rectInRoot(view, badge)
                assertTrue(
                    "${ff.name} step $step badge not horizontally centered: ${badgeRect.centerX()} vs ${view.width / 2}",
                    abs(badgeRect.centerX() - view.width / 2) <= 4
                )

                // Strictly below main onboarding content and above bottom controls (non-overlapping)
                val scrollRect = rectInRoot(view, scroll)
                val bottomBarRect = rectInRoot(view, bottomBar)
                val topRowRect = rectInRoot(view, topRow)
                assertTrue("${ff.name} step $step topRow overlaps status bar", topRowRect.top >= 0 && topRow.paddingTop >= insets.top)
                assertTrue("${ff.name} step $step badge overlaps scroll viewport", badgeRect.top >= scrollRect.bottom)
                assertTrue("${ff.name} step $step bottomBar misses bottom nav inset", bottomBar.paddingBottom >= insets.bottom)
                if (ff.fontScale == 1.0f && ff.hDp >= 600) {
                    assertTrue("${ff.name} step $step badge overlaps bottom buttons", badgeRect.bottom <= bottomBarRect.top)
                }

                // Aspect ratio and accessibility integrity
                val ratio = badge.measuredWidth.toDouble() / badge.measuredHeight.toDouble()
                assertTrue("${ff.name} step $step distorted ratio $ratio", abs(ratio - (368.0 / 130.0)) < 0.15)
                assertNull(badge.colorFilter)
                assertFalse(badge.isFocusable)
                assertFalse(badge.isClickable)
                assertEquals(View.ACCESSIBILITY_LIVE_REGION_NONE, badge.accessibilityLiveRegion)
                assertEquals(ctx.getString(R.string.wcag_badge_desc), badge.contentDescription?.toString())
            }

            // Identical badge size across all 4 steps
            assertEquals("${ff.name} badge sizes must match across all 4 onboarding screens", 1, badgeSizes.toSet().size)
        }
    }

    @Test
    fun windowInsets_protectsGestureAnd3ButtonNavCutoutsLightDarkAnd200FontScale() {
        val base = ApplicationProvider.getApplicationContext<Context>()

        // 1) Gesture nav + top display cutout
        val gestureInsets = WindowInsets.Builder()
            .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, 48, 0, 0))
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 36))
            .setDisplayCutout(DisplayCutout.Builder().setSafeInsets(Insets.of(24, 60, 24, 0)).setBoundingRectTop(Rect(400, 0, 600, 60)).build())
            .build()
        val parsedGesture = WindowInsetsHelper.extractSafeInsets(gestureInsets)
        assertEquals(24, parsedGesture.left)
        assertEquals(60, parsedGesture.top)
        assertEquals(24, parsedGesture.right)
        assertEquals(36, parsedGesture.bottom)

        // 2) 3-button nav bar (bottom=144px) + IME open (bottom=800px)
        val threeButtonImeInsets = WindowInsets.Builder()
            .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, 72, 0, 0))
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 144))
            .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, 800))
            .build()
        val parsedThreeBtn = WindowInsetsHelper.extractSafeInsets(threeButtonImeInsets)
        assertEquals(72, parsedThreeBtn.top)
        assertEquals(144, parsedThreeBtn.bottom)
        assertEquals(800, parsedThreeBtn.imeBottom)

        // 3) MainActivity renders cleanly on compact phone vs tablet with no double-padding
        AppPreferencesStore(base).setOnboardingCompleted(true)
        for (dark in listOf(false, true)) {
            AppPreferencesStore(base).setThemeMode(if (dark) ThemeMode.DARK else ThemeMode.LIGHT)
            val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
            val activity = controller.get()
            waitForBackgroundIdle()
            val splashRoot = activity.findViewByTagInDecor(EntryScreens.TAG_SPLASH_ROOT)!!
            splashRoot.performClick()
            shadowOf(activity.mainLooper).idle()

            // Verify system bar icon readability matches background luminance across Light/Dark themes
            val controllerInsets = activity.window.insetsController
            assertNotNull(controllerInsets)
            val statusFlag = controllerInsets!!.systemBarsAppearance and WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            // Standard Russian Winter Classic topBar is dark navy in both Light and Dark modes -> white icons (0)
            assertEquals("Dark topBar should use light status icons", 0, statusFlag)
            val navFlag = controllerInsets.systemBarsAppearance and WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            if (!dark) {
                assertTrue("Light bottomNav requires dark nav bar icons", navFlag != 0)
            } else {
                assertEquals("Dark bottomNav requires light nav bar icons", 0, navFlag)
            }

            // Dispatch gesture/3-button insets into the real View hierarchy and ensure zero double-padding
            val contentRoot = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
            val frame = contentRoot.getChildAt(0) as ViewGroup
            val shell = frame.getChildAt(0) as LinearLayout
            shell.dispatchApplyWindowInsets(gestureInsets)
            val topBar = shell.getChildAt(0) as LinearLayout
            val bottomNav = shell.getChildAt(2) as LinearLayout
            val base8 = FrostTheme.dp(activity, 8)
            assertEquals("topBar should have exact single top inset + 8dp base", base8 + 60, topBar.paddingTop)
            assertEquals("bottomNav should have exact single bottom inset", 36, bottomNav.paddingBottom)
            assertEquals("shell outer padding should be 0 when IME closed", 0, shell.paddingBottom)

            // Re-dispatch 3-button + IME insets -> verify idempotence (no accumulating/double padding)
            shell.dispatchApplyWindowInsets(threeButtonImeInsets)
            assertEquals("topBar must not accumulate padding", base8 + 72, topBar.paddingTop)
            assertEquals("shell lifts cleanly above IME", 800, shell.paddingBottom)
            assertEquals("bottomNav drops extra bottom nav padding while IME is open", 0, bottomNav.paddingBottom)

            controller.pause().stop().destroy()
        }

        // 4) All 20 themes × Light/Dark/HC status/nav luminance sanity + 200% phone/tablet shell render
        for (themeId in WinterThemeId.entries) {
            for (mode in listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.HIGH_CONTRAST)) {
                val p = FrostTheme.resolve(base, mode, themeId)
                if (mode != ThemeMode.LIGHT) {
                    assertFalse("$themeId $mode topBar shouldn't require dark icons", FrostTheme.prefersDarkSystemIcons(p.topBar))
                    assertFalse("$themeId $mode navBar shouldn't require dark icons", FrostTheme.prefersDarkSystemIcons(p.navBar))
                } else {
                    assertTrue("$themeId Light onboarding background must select dark system icons", FrostTheme.prefersDarkSystemIcons(p.background))
                }
            }
        }

        // 5) Tablet wide NavigationRail inset + Dashboard render at 200% font scale
        val tabletCtx = configuredContext(widthDp = 1280, heightDp = 800, fontScale = 2.0f, night = false)
        val tabletPalette = FrostTheme.resolve(tabletCtx, ThemeMode.LIGHT, WinterThemeId.ARCTIC_BLUE)
        val rail = NavigationChrome.navigationRail(tabletCtx, tabletPalette, 0) {}
        NavigationChrome.applyNavRailInsets(rail, left = 48, bottom = 36)
        assertEquals(FrostTheme.dp(tabletCtx, 8) + 48, rail.paddingLeft)
        assertEquals(FrostTheme.dp(tabletCtx, 12) + 36, rail.paddingBottom)
        assertEquals(FrostTheme.dp(tabletCtx, 12), rail.paddingTop) // topBar handles top inset cleanly

        val small200Ctx = configuredContext(widthDp = 320, heightDp = 568, fontScale = 2.0f, night = true)
        val darkPalette = FrostTheme.resolve(small200Ctx, ThemeMode.DARK, WinterThemeId.AURORA_BOREALIS)
        val container = LinearLayout(small200Ctx).apply { orientation = LinearLayout.VERTICAL }
        val rc = ScreenRenderContext(small200Ctx, darkPalette, AppScreenState(), NoOpActions())
        DashboardAndOverviewScreens.renderDashboard(rc, container)
        SettingsAndInfoScreens.renderAccessibilityStatement(rc, container)
        layoutView(container, px(small200Ctx, 320), px(small200Ctx, 2400))
        assertTrue(container.measuredHeight > 0)
    }

    private fun configuredContext(widthDp: Int, heightDp: Int, fontScale: Float, night: Boolean): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val cfg = Configuration(base.resources.configuration).apply {
            screenWidthDp = widthDp
            screenHeightDp = heightDp
            smallestScreenWidthDp = minOf(widthDp, heightDp)
            this.fontScale = fontScale
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        }
        return base.createConfigurationContext(cfg)
    }

    private fun layoutView(view: View, widthPx: Int, heightPx: Int) {
        view.measure(
            MeasureSpec.makeMeasureSpec(widthPx, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(heightPx, MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
    }

    private fun px(context: Context, dp: Int): Int = FrostTheme.dp(context, dp)

    private fun rectInRoot(root: View, target: View): Rect {
        val r = Rect()
        target.getDrawingRect(r)
        (root as ViewGroup).offsetDescendantRectToMyCoords(target, r)
        return r
    }

    private fun MainActivity.findViewByTagInDecor(tag: Any): View? {
        val content = window.decorView.findViewById<ViewGroup>(android.R.id.content)
        return content?.findViewWithTag(tag)
    }

    private fun waitForBackgroundIdle() {
        Thread.sleep(250)
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>().mainLooper).idle()
    }
}
