package com.frostready.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import com.frostready.app.core.AppExecutors
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ReducedMotionMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.data.backup.BackupParseResult
import com.frostready.app.data.backup.BackupPreferences
import com.frostready.app.data.backup.FrostReadyBackup
import com.frostready.app.data.backup.LocalBackupManager
import com.frostready.app.data.backup.RestoreMode
import com.frostready.app.data.db.FrostDatabase
import com.frostready.app.data.repository.FrostRepository
import com.frostready.app.data.repository.MaintenanceDraft
import com.frostready.app.data.repository.SqliteFrostRepository
import com.frostready.app.data.repository.SupplyDraft
import com.frostready.app.data.repository.TaskDraft
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.reminders.AndroidAlarmScheduler
import com.frostready.app.reminders.NotificationHelper
import com.frostready.app.reminders.ReminderLedgerDao
import com.frostready.app.reminders.ReminderPreferences
import com.frostready.app.reminders.ReminderReconciler
import com.frostready.app.ui.FormDialogs
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.NavigationChrome
import com.frostready.app.ui.components.ResponsiveLayout
import com.frostready.app.ui.components.WindowInsetsHelper
import com.frostready.app.ui.navigation.NavigationState
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.screens.AppScreenState
import com.frostready.app.ui.screens.ChecklistAndTaskScreens
import com.frostready.app.ui.screens.DashboardAndOverviewScreens
import com.frostready.app.ui.screens.EntryScreens
import com.frostready.app.ui.screens.InventoryAndMaintenanceScreens
import com.frostready.app.ui.screens.ScreenActions
import com.frostready.app.ui.screens.ScreenRenderContext
import com.frostready.app.ui.screens.SearchScreen
import com.frostready.app.ui.screens.SettingsAndInfoScreens
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.FrostVisualConfig
import com.frostready.app.ui.theme.WinterThemeId
import kotlin.math.roundToInt

class MainActivity : Activity(), ScreenActions {

    private lateinit var executors: AppExecutors
    private lateinit var prefs: AppPreferencesStore
    private lateinit var database: FrostDatabase
    private lateinit var repository: FrostRepository
    private lateinit var reminderPrefs: ReminderPreferences
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var reminderReconciler: ReminderReconciler

    private val nav = NavigationState()
    private var state = AppScreenState()
    private var onboardingPageIndex = 0
    private var splashExited = false
    private var splashInitComplete = false
    private var splashUserTapped = false
    private var splashTimerElapsed = false
    private var splashDeadlineElapsedMs = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var splashTimeoutRunnable: Runnable? = null
    private var splashCountdownRunnable: Runnable? = null
    private var backCallback: OnBackInvokedCallback? = null

    private var rootFrame: FrameLayout? = null
    private var activeScrollView: ScrollView? = null
    private var pendingDeepLink: Pair<String, Long?>? = null
    private var systemBaseFontScale: Float = 1.0f
    private var lastFocusedBeforeDialog: View? = null
    private var pendingFocusViewTag: String? = null
    private var pendingFallbackFocusViewTag: String? = null

    override fun attachBaseContext(newBase: Context) {
        systemBaseFontScale = newBase.resources.configuration.fontScale
            .takeIf { it.isFinite() && it > 0f } ?: 1.0f
        super.attachBaseContext(LocaleHelper.wrapWithStoredPreferences(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        executors = AppExecutors()
        prefs = AppPreferencesStore(this)
        database = FrostDatabase(this)
        repository = SqliteFrostRepository(database)
        reminderPrefs = ReminderPreferences(this)
        notificationHelper = NotificationHelper(this)
        reminderReconciler = ReminderReconciler(
            repository = repository,
            ledgerDao = ReminderLedgerDao(database),
            preferences = reminderPrefs,
            notificationHelper = notificationHelper,
            alarmScheduler = AndroidAlarmScheduler(this)
        )

        state = state.copy(
            themeMode = prefs.getThemeMode(),
            winterThemeId = prefs.getWinterThemeId(),
            localeMode = prefs.getLocaleMode(),
            customTextScalePercent = prefs.getCustomTextScalePercent(),
            systemTextScalePercent = (systemBaseFontScale * 100f).roundToInt(),
            respectSystemLargerText = prefs.isRespectSystemLargerText(),
            increasedReadability = prefs.isIncreasedReadability(),
            enhancedFocusIndicators = prefs.isEnhancedFocusIndicators(),
            simplifiedLayout = prefs.isSimplifiedLayout(),
            reducedMotionMode = prefs.getReducedMotionMode(),
            reminderSettings = reminderPrefs.load(),
            hasNotificationPermission = notificationHelper.hasRuntimePermission(),
            notificationsAllowed = notificationHelper.areNotificationsAllowed()
        )

        val restoredRouteKey = savedInstanceState?.getString(KEY_ROUTE)
        if (restoredRouteKey == "splash") {
            nav.resetTo(ScreenRoute.Splash)
            splashExited = false
            splashUserTapped = savedInstanceState.getBoolean(KEY_SPLASH_USER_TAPPED, false)
            splashDeadlineElapsedMs = savedInstanceState.getLong(
                KEY_SPLASH_DEADLINE_ELAPSED_MS,
                SystemClock.elapsedRealtime() + MAX_SPLASH_MS
            )
            splashTimerElapsed = SystemClock.elapsedRealtime() >= splashDeadlineElapsedMs
        } else if (restoredRouteKey != null) {
            nav.resetTo(NavigationState.fromSerializedKey(restoredRouteKey))
            onboardingPageIndex = savedInstanceState.getInt(KEY_ONBOARDING_PAGE, 0)
            state = state.copy(
                taskQuery = savedInstanceState.getString(KEY_TASK_QUERY).orEmpty(),
                supplyQuery = savedInstanceState.getString(KEY_SUPPLY_QUERY).orEmpty(),
                maintenanceQuery = savedInstanceState.getString(KEY_MAINT_QUERY).orEmpty(),
                globalSearchQuery = savedInstanceState.getString(KEY_GLOBAL_QUERY).orEmpty()
            )
            splashExited = true
        } else {
            splashDeadlineElapsedMs = SystemClock.elapsedRealtime() + MAX_SPLASH_MS
        }

        extractDeepLink(intent)?.let { pendingDeepLink = it }

        configureEdgeToEdge()
        registerBackHandler()

        rootFrame = FrameLayout(this)
        setContentView(rootFrame)

        if (splashExited) {
            renderCurrentScreen()
            loadAllDataAsync(reconcileReminders = false)
        } else {
            nav.resetTo(ScreenRoute.Splash)
            renderCurrentScreen()
            startSplashInit()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)?.let { link ->
            pendingDeepLink = link
            if (splashExited) {
                consumePendingDeepLink()
                renderCurrentScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        state = state.copy(
            hasNotificationPermission = notificationHelper.hasRuntimePermission(),
            notificationsAllowed = notificationHelper.areNotificationsAllowed(),
            reminderSettings = reminderPrefs.load()
        )
        if (splashExited && nav.current is ScreenRoute.ReminderSettings) {
            renderCurrentScreen()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_ROUTE, nav.serializeKey())
        outState.putLong(KEY_SPLASH_DEADLINE_ELAPSED_MS, splashDeadlineElapsedMs)
        outState.putBoolean(KEY_SPLASH_USER_TAPPED, splashUserTapped)
        outState.putInt(KEY_ONBOARDING_PAGE, onboardingPageIndex)
        outState.putString(KEY_TASK_QUERY, state.taskQuery)
        outState.putString(KEY_SUPPLY_QUERY, state.supplyQuery)
        outState.putString(KEY_MAINT_QUERY, state.maintenanceQuery)
        outState.putString(KEY_GLOBAL_QUERY, state.globalSearchQuery)
    }

    override fun onDestroy() {
        splashTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        splashCountdownRunnable?.let { mainHandler.removeCallbacks(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backCallback != null) {
            onBackInvokedDispatcher.unregisterOnBackInvokedCallback(backCallback!!)
        }
        executors.shutdown()
        super.onDestroy()
    }

    @Deprecated("Handled alongside OnBackInvokedCallback for API 23-32 compatibility")
    override fun onBackPressed() {
        if (nav.current is ScreenRoute.Onboarding && onboardingPageIndex > 0) {
            onboardingPageIndex -= 1
            renderCurrentScreen()
            return
        }
        if (nav.popBack()) {
            state = state.copy(draftThemeMode = null, draftWinterThemeId = null, liveStatusMessage = null)
            renderCurrentScreen()
        } else {
            super.onBackPressed()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_NOTIFICATIONS) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            state = state.copy(
                hasNotificationPermission = notificationHelper.hasRuntimePermission(),
                notificationsAllowed = notificationHelper.areNotificationsAllowed()
            )
            if (granted) {
                refreshRemindersNow()
            } else {
                renderCurrentScreen()
            }
        }
    }

    @Deprecated("Uses platform SAF result callback without adding ActivityX dependencies")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            REQ_EXPORT_BACKUP -> writeBackupToUri(uri)
            REQ_IMPORT_BACKUP -> readBackupFromUri(uri)
        }
    }

    private fun startSplashInit() {
        val countdown = object : Runnable {
            override fun run() {
                if (splashExited || isFinishing || isDestroyed) return
                val remaining = (splashDeadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                val seconds = ((remaining + 999L) / 1_000L).toInt()
                rootFrame?.findViewWithTag<android.widget.TextView>(EntryScreens.TAG_SPLASH_TAP_HINT)?.text =
                    getString(R.string.splash_tap_to_continue, seconds)
                if (remaining > 0L) mainHandler.postDelayed(this, minOf(1_000L, remaining))
            }
        }
        splashCountdownRunnable = countdown
        countdown.run()

        val remainingMs = (splashDeadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        if (remainingMs == 0L) {
            splashTimerElapsed = true
        } else {
            val timeout = Runnable {
                splashTimerElapsed = true
                finishSplashTransition()
            }
            splashTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, remainingMs)
        }

        executors.runIo(
            task = {
                val healthy = try {
                    database.quickCheckOk()
                } catch (_: Throwable) {
                    false
                }
                val loaded = fetchStateSnapshot()
                val reminderResult = try {
                    reminderReconciler.reconcile(allowNotifyNow = false)
                } catch (_: Throwable) {
                    null
                }
                loaded.copy(
                    dbHealthWarning = !healthy || loaded.dbHealthWarning,
                    activeReminderCount = reminderResult?.activeItemCount ?: state.activeReminderCount
                )
            },
            onSuccess = { loaded ->
                state = loaded
                splashInitComplete = true
                if (splashExited) {
                    if (!isFinishing && !isDestroyed) renderCurrentScreen()
                } else if (splashUserTapped || splashTimerElapsed) {
                    finishSplashTransition()
                }
            },
            onError = {
                state = state.copy(dbHealthWarning = true)
                splashInitComplete = true
                if (splashExited) {
                    if (!isFinishing && !isDestroyed) renderCurrentScreen()
                } else if (splashUserTapped || splashTimerElapsed) {
                    finishSplashTransition()
                }
            }
        )
    }

    private fun onSplashTap() {
        if (splashExited || isFinishing || isDestroyed) return
        splashUserTapped = true
        if (splashInitComplete) {
            finishSplashTransition()
        }
    }

    private fun finishSplashTransition() {
        if (splashExited || isFinishing || isDestroyed) return
        splashExited = true
        splashTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        splashTimeoutRunnable = null
        splashCountdownRunnable?.let { mainHandler.removeCallbacks(it) }
        splashCountdownRunnable = null

        if (!prefs.isOnboardingCompleted()) {
            onboardingPageIndex = 0
            nav.resetTo(ScreenRoute.Onboarding(fromSettings = false))
        } else {
            nav.resetTo(ScreenRoute.Dashboard)
            consumePendingDeepLink()
        }
        renderCurrentScreen()
    }

    private fun loadAllDataAsync(reconcileReminders: Boolean) {
        executors.runIo(
            task = {
                val loaded = fetchStateSnapshot()
                val remCount = if (reconcileReminders) {
                    try {
                        reminderReconciler.reconcile(allowNotifyNow = false).activeItemCount
                    } catch (_: Throwable) {
                        loaded.activeReminderCount
                    }
                } else {
                    loaded.activeReminderCount
                }
                loaded.copy(activeReminderCount = remCount)
            },
            onSuccess = { loaded ->
                if (isFinishing || isDestroyed) return@runIo
                state = loaded
                renderCurrentScreen()
            }
        )
    }

    private fun fetchStateSnapshot(): AppScreenState = try {
        val snap = repository.getDashboardSnapshot()
        val tasks = repository.getTasks()
        val supplies = repository.getSupplies()
        val maintenance = repository.getMaintenance()
        val activityCount = repository.getRecentActivity(200).size
        state.copy(
            snapshot = snap,
            tasks = tasks,
            supplies = supplies,
            maintenance = maintenance,
            activityCount = activityCount,
            reminderSettings = reminderPrefs.load(),
            hasNotificationPermission = notificationHelper.hasRuntimePermission(),
            notificationsAllowed = notificationHelper.areNotificationsAllowed(),
            themeMode = prefs.getThemeMode(),
            winterThemeId = prefs.getWinterThemeId(),
            localeMode = prefs.getLocaleMode(),
            customTextScalePercent = prefs.getCustomTextScalePercent(),
            systemTextScalePercent = (systemBaseFontScale * 100f).roundToInt(),
            respectSystemLargerText = prefs.isRespectSystemLargerText(),
            increasedReadability = prefs.isIncreasedReadability(),
            enhancedFocusIndicators = prefs.isEnhancedFocusIndicators(),
            simplifiedLayout = prefs.isSimplifiedLayout(),
            reducedMotionMode = prefs.getReducedMotionMode()
        )
    } catch (_: Throwable) {
        state.copy(dbHealthWarning = true)
    }

    private fun currentVisualConfig(): FrostVisualConfig = FrostVisualConfig(
        increasedReadability = state.increasedReadability,
        enhancedFocusIndicators = state.enhancedFocusIndicators,
        simplifiedLayout = state.simplifiedLayout
    )

    private fun currentUiContext(): Context {
        val targetScale = LocaleHelper.resolveEffectiveFontScale(
            systemFontScale = systemBaseFontScale,
            customPercent = state.customTextScalePercent,
            respectLargerSystem = state.respectSystemLargerText
        )
        return LocaleHelper.wrapContext(this, state.localeMode, targetScale)
    }

    private fun renderCurrentScreen() {
        val frame = rootFrame ?: return
        val uiCtx = currentUiContext()
        val palette = FrostTheme.resolve(uiCtx, state.themeMode, state.winterThemeId, currentVisualConfig())
        val route = nav.current
        val isWide = ResponsiveLayout.isExpanded(uiCtx)
        applySystemBarAppearance(palette, route, isWide)

        val prevScrollY = activeScrollView?.scrollY ?: 0
        frame.removeAllViews()
        frame.background = FrostTheme.canvasBackground(palette)

        if (route is ScreenRoute.Splash) {
            val splashView = EntryScreens.buildSplash(uiCtx, palette) { onSplashTap() }
            A11yHelper.setPaneTitle(splashView, uiCtx.getString(R.string.app_name))
            frame.addView(splashView)
            WindowInsetsHelper.attach(splashView) { insets ->
                EntryScreens.applySplashInsets(splashView, insets)
            }
            return
        }
        if (route is ScreenRoute.Onboarding) {
            val view = EntryScreens.buildOnboarding(
                context = uiCtx,
                palette = palette,
                pageIndex = onboardingPageIndex,
                fromSettings = route.fromSettings,
                onPageChanged = { idx ->
                    onboardingPageIndex = idx
                    renderCurrentScreen()
                },
                onFinish = { fromSettings -> finishOnboarding(fromSettings) },
                onOpenAccessibility = { navigate(ScreenRoute.AccessibilitySettings) },
                onOpenAccessibilityStatement = { navigate(ScreenRoute.AccessibilityStatement) }
            )
            A11yHelper.setPaneTitle(view, uiCtx.getString(R.string.replay_onboarding))
            frame.addView(view)
            WindowInsetsHelper.attach(view) { insets ->
                EntryScreens.applyOnboardingInsets(view, insets)
            }
            return
        }

        val shell = LinearLayout(uiCtx).apply {
            orientation = LinearLayout.VERTICAL
            background = FrostTheme.canvasBackground(palette)
        }
        A11yHelper.setPaneTitle(shell, screenTitleFor(route, uiCtx))

        val showBack = !route.isTopLevel || nav.canGoBack() && route != ScreenRoute.Dashboard
        val topBar = NavigationChrome.topBar(
            context = uiCtx,
            palette = palette,
            title = screenTitleFor(route, uiCtx),
            subtitle = if (route is ScreenRoute.Dashboard) uiCtx.getString(R.string.tagline) else null,
            showBack = showBack,
            showSearchAction = route !is ScreenRoute.Search,
            showSettingsAction = route !is ScreenRoute.Settings,
            onBack = {
                if (nav.popBack()) {
                    state = state.copy(draftThemeMode = null, draftWinterThemeId = null, liveStatusMessage = null)
                    renderCurrentScreen()
                }
            },
            onSearch = { navigate(ScreenRoute.Search) },
            onSettings = { navigate(ScreenRoute.Settings) },
            showAccessibilityAction = route !is ScreenRoute.AccessibilitySettings,
            onAccessibility = { navigate(ScreenRoute.AccessibilitySettings) }
        )
        shell.addView(topBar)

        val bodyRow = LinearLayout(uiCtx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        var navRail: LinearLayout? = null
        if (isWide) {
            navRail = NavigationChrome.navigationRail(uiCtx, palette, route.activeTabIndex) { dest ->
                navigate(dest)
            }
            bodyRow.addView(navRail)
            bodyRow.addView(View(uiCtx).apply {
                setBackgroundColor(palette.divider)
                layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(uiCtx, 1), ViewGroup.LayoutParams.MATCH_PARENT)
            })
        }

        val scroll = ScrollView(uiCtx).apply {
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        activeScrollView = scroll

        val centerWrap = LinearLayout(uiCtx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val pad = FrostTheme.dp(uiCtx, 16)
            setPadding(pad, pad, pad, pad + FrostTheme.dp(uiCtx, 12))
        }
        val contentCol = LinearLayout(uiCtx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                if (uiCtx.resources.configuration.screenWidthDp >= 600) {
                    FrostTheme.dp(uiCtx, ResponsiveLayout.contentWidthDp(uiCtx))
                } else {
                    ViewGroup.LayoutParams.MATCH_PARENT
                },
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        if (state.snapshot == null) {
            contentCol.addView(FrostUi.emptyCard(uiCtx, palette, uiCtx.getString(R.string.loading)))
        } else {
            val rc = ScreenRenderContext(uiCtx, palette, state, this)
            when (route) {
                ScreenRoute.Dashboard -> DashboardAndOverviewScreens.renderDashboard(rc, contentCol)
                ScreenRoute.ReadinessOverview -> DashboardAndOverviewScreens.renderReadinessOverview(rc, contentCol)
                ScreenRoute.Categories -> DashboardAndOverviewScreens.renderCategories(rc, contentCol)
                ScreenRoute.ProgressStats -> DashboardAndOverviewScreens.renderProgressStats(rc, contentCol)
                ScreenRoute.Checklist -> ChecklistAndTaskScreens.renderChecklist(rc, contentCol)
                is ScreenRoute.TaskDetail -> ChecklistAndTaskScreens.renderTaskDetail(rc, contentCol, route.taskId)
                ScreenRoute.Inventory -> InventoryAndMaintenanceScreens.renderInventory(rc, contentCol)
                is ScreenRoute.InventoryDetail -> InventoryAndMaintenanceScreens.renderInventoryDetail(rc, contentCol, route.supplyId)
                ScreenRoute.Maintenance -> InventoryAndMaintenanceScreens.renderMaintenance(rc, contentCol)
                is ScreenRoute.MaintenanceDetail -> InventoryAndMaintenanceScreens.renderMaintenanceDetail(rc, contentCol, route.recordId)
                ScreenRoute.Search -> SearchScreen.render(rc, contentCol)
                ScreenRoute.Settings -> SettingsAndInfoScreens.renderSettings(rc, contentCol)
                ScreenRoute.ReminderSettings -> SettingsAndInfoScreens.renderReminderSettings(rc, contentCol)
                ScreenRoute.ThemeSettings -> SettingsAndInfoScreens.renderThemeSettings(rc, contentCol)
                ScreenRoute.LanguageSettings -> SettingsAndInfoScreens.renderLanguageSettings(rc, contentCol)
                ScreenRoute.PrivacyPolicy -> SettingsAndInfoScreens.renderPrivacyPolicy(rc, contentCol)
                ScreenRoute.DataManagement -> SettingsAndInfoScreens.renderDataManagement(rc, contentCol)
                ScreenRoute.AccessibilitySettings -> SettingsAndInfoScreens.renderAccessibilitySettings(rc, contentCol)
                ScreenRoute.AccessibilityStatement -> SettingsAndInfoScreens.renderAccessibilityStatement(rc, contentCol)
                ScreenRoute.About -> SettingsAndInfoScreens.renderAbout(rc, contentCol)
                ScreenRoute.Help -> SettingsAndInfoScreens.renderHelp(rc, contentCol)
                else -> Unit
            }
        }

        centerWrap.addView(contentCol)
        scroll.addView(centerWrap)
        bodyRow.addView(scroll)
        shell.addView(bodyRow)

        var bottomNav: LinearLayout? = null
        if (!isWide) {
            bottomNav = NavigationChrome.bottomNavBar(uiCtx, palette, route.activeTabIndex) { dest ->
                navigate(dest)
            }
            shell.addView(bottomNav)
        }

        frame.addView(shell)
        WindowInsetsHelper.attach(shell) { insets ->
            NavigationChrome.applyTopBarInsets(topBar, insets.left, insets.top, insets.right)
            val basePad = FrostTheme.dp(uiCtx, 16)
            val baseBottomExtra = FrostTheme.dp(uiCtx, 12)
            val imeActive = insets.imeBottom > insets.bottom
            shell.setPadding(0, 0, 0, if (imeActive) insets.imeBottom else 0)
            if (bottomNav != null) {
                NavigationChrome.applyBottomNavInsets(
                    bottomNav,
                    insets.left,
                    insets.right,
                    if (imeActive) 0 else insets.bottom
                )
                centerWrap.setPadding(
                    basePad + insets.left,
                    basePad,
                    basePad + insets.right,
                    basePad + baseBottomExtra
                )
            } else {
                val railBottom = if (imeActive) 0 else insets.bottom
                navRail?.let { NavigationChrome.applyNavRailInsets(it, insets.left, railBottom) }
                centerWrap.setPadding(
                    basePad,
                    basePad,
                    basePad + insets.right,
                    basePad + baseBottomExtra + railBottom
                )
            }
        }
        if (prevScrollY > 0) {
            scroll.post { scroll.scrollTo(0, prevScrollY) }
        }
        val focusTag = pendingFocusViewTag
        val fallbackTag = pendingFallbackFocusViewTag
        pendingFocusViewTag = null
        pendingFallbackFocusViewTag = null
        if (focusTag != null || fallbackTag != null) {
            val target = (focusTag?.let { shell.findViewWithTag<View>(it) })
                ?: (fallbackTag?.let { shell.findViewWithTag<View>(it) })
            if (target != null) {
                target.isFocusable = true
                target.isFocusableInTouchMode = true
                target.requestFocus()
                target.requestFocusFromTouch()
            }
            shell.post {
                if (target != null && target.isAttachedToWindow) {
                    target.isFocusable = true
                    target.isFocusableInTouchMode = true
                    target.requestFocus()
                    target.requestFocusFromTouch()
                }
            }
        }
    }

    private fun screenTitleFor(route: ScreenRoute, ctx: Context = this): String = when (route) {
        ScreenRoute.Dashboard -> ctx.getString(R.string.app_name)
        ScreenRoute.Checklist -> ctx.getString(R.string.tab_checklist)
        ScreenRoute.Inventory -> ctx.getString(R.string.tab_inventory)
        ScreenRoute.Maintenance -> ctx.getString(R.string.tab_maintenance)
        ScreenRoute.Categories -> ctx.getString(R.string.tab_categories)
        ScreenRoute.ReadinessOverview -> ctx.getString(R.string.readiness)
        is ScreenRoute.TaskDetail -> ctx.getString(R.string.task_detail_title)
        is ScreenRoute.InventoryDetail -> ctx.getString(R.string.inventory_detail_title)
        is ScreenRoute.MaintenanceDetail -> ctx.getString(R.string.maintenance_detail_title)
        ScreenRoute.ProgressStats -> ctx.getString(R.string.stats_screen_title)
        ScreenRoute.Search -> ctx.getString(R.string.nav_search)
        ScreenRoute.Settings -> ctx.getString(R.string.nav_settings)
        ScreenRoute.ReminderSettings -> ctx.getString(R.string.reminders_title)
        ScreenRoute.ThemeSettings -> ctx.getString(R.string.theme_screen_title)
        ScreenRoute.LanguageSettings -> ctx.getString(R.string.language_screen_title)
        ScreenRoute.PrivacyPolicy -> ctx.getString(R.string.privacy_policy_title)
        ScreenRoute.DataManagement -> ctx.getString(R.string.data_mgmt_title)
        ScreenRoute.AccessibilitySettings -> ctx.getString(R.string.a11y_settings_title)
        ScreenRoute.AccessibilityStatement -> ctx.getString(R.string.accessibility_title)
        ScreenRoute.About -> ctx.getString(R.string.about_title)
        ScreenRoute.Help -> ctx.getString(R.string.help_screen_title)
        else -> ctx.getString(R.string.app_name)
    }

    // --- ScreenActions ---

    override fun navigate(route: ScreenRoute) {
        if (route is ScreenRoute.Onboarding) onboardingPageIndex = 0
        state = state.copy(
            draftThemeMode = null,
            draftWinterThemeId = null,
            liveStatusMessage = null
        )
        nav.navigateTo(route)
        activeScrollView?.scrollTo(0, 0)
        renderCurrentScreen()
    }

    override fun openCategoryChecklist(category: ReadinessCategory) {
        state = state.copy(
            taskCategoryFilter = category,
            taskStatusFilter = TaskStatusFilter.ALL,
            draftThemeMode = null,
            draftWinterThemeId = null,
            liveStatusMessage = null
        )
        nav.navigateTo(ScreenRoute.Checklist)
        renderCurrentScreen()
    }

    override fun finishOnboarding(fromSettings: Boolean) {
        prefs.setOnboardingCompleted(true)
        if (fromSettings && nav.canGoBack()) {
            nav.popBack()
        } else {
            nav.resetTo(ScreenRoute.Dashboard)
            consumePendingDeepLink()
        }
        renderCurrentScreen()
    }

    override fun updateTaskFilters(query: String, category: ReadinessCategory?, status: TaskStatusFilter) {
        state = state.copy(taskQuery = query, taskCategoryFilter = category, taskStatusFilter = status)
    }

    private fun isDarkPalette(ctx: Context = currentUiContext()): Boolean =
        FrostTheme.resolve(ctx, state.themeMode, state.winterThemeId, currentVisualConfig()).isDark

    private fun captureDialogAnchor() {
        lastFocusedBeforeDialog = currentFocus ?: window?.decorView?.findFocus()
    }

    private fun restoreDialogAnchor() {
        val anchor = lastFocusedBeforeDialog
        lastFocusedBeforeDialog = null
        if (anchor != null && anchor.isAttachedToWindow && anchor.isFocusable) {
            anchor.post { anchor.requestFocus() }
        }
    }

    private fun announcePolite(message: String) {
        if (message.isBlank()) return
        rootFrame?.let { A11yHelper.announcePolite(it, message) }
    }

    override fun showAddTaskDialog(defaultCategory: ReadinessCategory?) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showTaskDialog(
            context = uiCtx,
            dialogContext = this,
            existing = null,
            supplies = state.supplies,
            maintenance = state.maintenance,
            submit = { draft, _, cb -> saveTaskAsync(draft, null, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            initialCategory = defaultCategory,
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    override fun showEditTaskDialog(task: WinterTask) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showTaskDialog(
            context = uiCtx,
            dialogContext = this,
            existing = task,
            supplies = state.supplies,
            maintenance = state.maintenance,
            submit = { draft, id, cb -> saveTaskAsync(draft, id, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    private fun saveTaskAsync(draft: TaskDraft, editingId: Long?, cb: (AppResult<WinterTask>) -> Unit) {
        val uiCtx = currentUiContext()
        executors.runIo(
            task = { repository.saveTask(draft, editingId) },
            onSuccess = { res -> cb(res) },
            onError = { cb(AppResult.Failure(uiCtx.getString(R.string.db_error_message))) }
        )
    }

    override fun toggleTaskDone(task: WinterTask) {
        val uiCtx = currentUiContext()
        val nextDone = !task.done
        if (nav.current is ScreenRoute.TaskDetail) {
            pendingFocusViewTag = ChecklistAndTaskScreens.TAG_TASK_DETAIL_TOGGLE
            pendingFallbackFocusViewTag = null
        } else {
            pendingFocusViewTag = "task_check_${task.id}"
            pendingFallbackFocusViewTag = ChecklistAndTaskScreens.TAG_CHECKLIST_COUNT
        }
        executors.runIo(
            task = { repository.setTaskDone(task.id, nextDone) },
            onSuccess = { res ->
                if (res is AppResult.Success) {
                    val label = LocaleHelper.displayTaskTitle(uiCtx, res.value)
                    val msg = uiCtx.getString(
                        if (res.value.done) R.string.a11y_task_completed_announce else R.string.a11y_task_reopened_announce,
                        label
                    )
                    announcePolite(msg)
                }
                loadAllDataAsync(reconcileReminders = true)
            }
        )
    }

    override fun deleteTask(task: WinterTask) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.confirmDelete(
            context = uiCtx,
            itemTitle = LocaleHelper.displayTaskTitle(uiCtx, task),
            dialogContext = this,
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        ) {
            executors.runIo(
                task = { repository.deleteTask(task.id) },
                onSuccess = {
                    if (nav.current is ScreenRoute.TaskDetail) nav.popBack()
                    loadAllDataAsync(reconcileReminders = true)
                }
            )
        }
    }

    override fun updateSupplyFilters(query: String, filter: SupplyFilter) {
        state = state.copy(supplyQuery = query, supplyFilter = filter)
    }

    override fun showAddSupplyDialog() {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showSupplyDialog(
            context = uiCtx,
            dialogContext = this,
            existing = null,
            submit = { draft, _, cb -> saveSupplyAsync(draft, null, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    override fun showEditSupplyDialog(item: SupplyItem) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showSupplyDialog(
            context = uiCtx,
            dialogContext = this,
            existing = item,
            submit = { draft, id, cb -> saveSupplyAsync(draft, id, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    private fun saveSupplyAsync(draft: SupplyDraft, editingId: Long?, cb: (AppResult<SupplyItem>) -> Unit) {
        val uiCtx = currentUiContext()
        executors.runIo(
            task = { repository.saveSupply(draft, editingId) },
            onSuccess = { res -> cb(res) },
            onError = { cb(AppResult.Failure(uiCtx.getString(R.string.db_error_message))) }
        )
    }

    override fun deleteSupply(item: SupplyItem) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.confirmDelete(
            context = uiCtx,
            itemTitle = item.title,
            dialogContext = this,
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        ) {
            executors.runIo(
                task = { repository.deleteSupply(item.id) },
                onSuccess = {
                    if (nav.current is ScreenRoute.InventoryDetail) nav.popBack()
                    loadAllDataAsync(reconcileReminders = true)
                }
            )
        }
    }

    override fun updateMaintenanceFilters(query: String, category: MaintenanceCategory?, filter: MaintenanceFilter) {
        state = state.copy(maintenanceQuery = query, maintenanceCategoryFilter = category, maintenanceFilter = filter)
    }

    override fun showAddMaintenanceDialog() {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showMaintenanceDialog(
            context = uiCtx,
            dialogContext = this,
            existing = null,
            submit = { draft, _, cb -> saveMaintAsync(draft, null, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    override fun showEditMaintenanceDialog(record: MaintenanceRecord) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.showMaintenanceDialog(
            context = uiCtx,
            dialogContext = this,
            existing = record,
            submit = { draft, id, cb -> saveMaintAsync(draft, id, cb) },
            onSaved = { loadAllDataAsync(reconcileReminders = true) },
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        )
    }

    private fun saveMaintAsync(draft: MaintenanceDraft, editingId: Long?, cb: (AppResult<MaintenanceRecord>) -> Unit) {
        val uiCtx = currentUiContext()
        executors.runIo(
            task = { repository.saveMaintenance(draft, editingId) },
            onSuccess = { res -> cb(res) },
            onError = { cb(AppResult.Failure(uiCtx.getString(R.string.db_error_message))) }
        )
    }

    override fun toggleMaintenanceDone(record: MaintenanceRecord) {
        val uiCtx = currentUiContext()
        val nextDone = !record.done
        if (nav.current is ScreenRoute.MaintenanceDetail) {
            pendingFocusViewTag = InventoryAndMaintenanceScreens.TAG_MAINT_DETAIL_TOGGLE
            pendingFallbackFocusViewTag = null
        } else {
            val leaves = when (state.maintenanceFilter) {
                MaintenanceFilter.PENDING -> nextDone
                MaintenanceFilter.COMPLETED -> !nextDone
                MaintenanceFilter.OVERDUE -> nextDone
                MaintenanceFilter.ALL -> false
            }
            if (leaves) {
                pendingFocusViewTag = InventoryAndMaintenanceScreens.TAG_MAINT_COUNT
                pendingFallbackFocusViewTag = null
            } else {
                pendingFocusViewTag = "maint_check_${record.id}"
                pendingFallbackFocusViewTag = InventoryAndMaintenanceScreens.TAG_MAINT_COUNT
            }
        }
        executors.runIo(
            task = { repository.setMaintenanceDone(record.id, nextDone) },
            onSuccess = { res ->
                if (res is AppResult.Success) {
                    val toggledMsg = uiCtx.getString(
                        if (res.value.updated.done) R.string.a11y_maint_completed_announce else R.string.a11y_maint_reopened_announce,
                        res.value.updated.title
                    )
                    announcePolite(toggledMsg)
                    if (res.value.nextScheduled?.dueDate != null) {
                        val formatted = LocaleHelper.formatDisplayDate(uiCtx, res.value.nextScheduled.dueDate)
                        Toast.makeText(
                            this,
                            uiCtx.getString(R.string.next_scheduled, formatted),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
                loadAllDataAsync(reconcileReminders = true)
            }
        )
    }

    override fun deleteMaintenance(record: MaintenanceRecord) {
        val uiCtx = currentUiContext()
        captureDialogAnchor()
        FormDialogs.confirmDelete(
            context = uiCtx,
            itemTitle = record.title,
            dialogContext = this,
            isDarkTheme = isDarkPalette(uiCtx),
            onDismiss = { restoreDialogAnchor() }
        ) {
            executors.runIo(
                task = { repository.deleteMaintenance(record.id) },
                onSuccess = {
                    if (nav.current is ScreenRoute.MaintenanceDetail) nav.popBack()
                    loadAllDataAsync(reconcileReminders = true)
                }
            )
        }
    }

    override fun updateGlobalSearchQuery(query: String) {
        state = state.copy(globalSearchQuery = query)
    }

    override fun setRemindersEnabled(enabled: Boolean) {
        reminderPrefs.setEnabled(enabled)
        state = state.copy(reminderSettings = reminderPrefs.load(), reminderBannerError = null)
        refreshRemindersNow()
    }

    override fun saveReminderTiming(upcomingDays: Int, expiryDays: Int, hour: Int, minute: Int) {
        reminderPrefs.setTiming(upcomingDays, expiryDays, hour, minute)
        state = state.copy(reminderSettings = reminderPrefs.load(), reminderBannerError = null)
        refreshRemindersNow()
    }

    override fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationHelper.hasRuntimePermission()) {
            reminderPrefs.markPermissionPrompted()
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
        }
    }

    override fun openSystemNotificationSettings() {
        try {
            startActivity(notificationHelper.buildAppNotificationSettingsIntent())
        } catch (_: Throwable) {
            // Safe fallback if system screen unavailable
        }
    }

    override fun refreshRemindersNow() {
        executors.runIo(
            task = { reminderReconciler.reconcile(allowNotifyNow = false) },
            onSuccess = { res ->
                state = state.copy(
                    activeReminderCount = res.activeItemCount,
                    reminderBannerError = if (res.errorOccurred) getString(R.string.reminders_failed) else null
                )
                renderCurrentScreen()
            },
            onError = {
                state = state.copy(reminderBannerError = getString(R.string.reminders_failed))
                renderCurrentScreen()
            }
        )
    }

    override fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode)
        state = state.copy(themeMode = mode, draftThemeMode = null)
        renderCurrentScreen()
    }

    override fun setWinterTheme(id: WinterThemeId) {
        prefs.setWinterThemeId(id)
        state = state.copy(winterThemeId = id, draftWinterThemeId = null)
        renderCurrentScreen()
    }

    override fun setDraftThemeMode(mode: ThemeMode) {
        state = state.copy(draftThemeMode = mode, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun setDraftWinterTheme(id: WinterThemeId) {
        state = state.copy(draftWinterThemeId = id, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun applyDraftTheme() {
        val uiCtx = currentUiContext()
        val nextMode = state.draftThemeMode ?: state.themeMode
        val nextTheme = state.draftWinterThemeId ?: state.winterThemeId
        prefs.setThemeMode(nextMode)
        prefs.setWinterThemeId(nextTheme)
        val modeLabel = uiCtx.getString(
            when (nextMode) {
                ThemeMode.SYSTEM -> R.string.theme_system
                ThemeMode.LIGHT -> R.string.theme_light
                ThemeMode.DARK -> R.string.theme_dark
                ThemeMode.HIGH_CONTRAST -> R.string.theme_high_contrast
            }
        )
        val msg = uiCtx.getString(
            R.string.theme_applied_announce,
            uiCtx.getString(nextTheme.titleRes),
            modeLabel
        )
        state = state.copy(
            themeMode = nextMode,
            winterThemeId = nextTheme,
            draftThemeMode = null,
            draftWinterThemeId = null,
            liveStatusMessage = msg
        )
        renderCurrentScreen()
        announcePolite(msg)
    }

    override fun cancelDraftTheme() {
        val uiCtx = currentUiContext()
        val msg = uiCtx.getString(R.string.theme_cancelled_announce)
        state = state.copy(
            draftThemeMode = null,
            draftWinterThemeId = null,
            liveStatusMessage = msg
        )
        renderCurrentScreen()
        announcePolite(msg)
    }

    override fun resetThemeToDefault() {
        val uiCtx = currentUiContext()
        prefs.setThemeMode(ThemeMode.SYSTEM)
        prefs.setWinterThemeId(WinterThemeId.RUSSIAN_WINTER_CLASSIC)
        val msg = uiCtx.getString(R.string.theme_reset_announce)
        state = state.copy(
            themeMode = ThemeMode.SYSTEM,
            winterThemeId = WinterThemeId.RUSSIAN_WINTER_CLASSIC,
            draftThemeMode = null,
            draftWinterThemeId = null,
            liveStatusMessage = msg
        )
        renderCurrentScreen()
        announcePolite(msg)
    }

    override fun setLocaleMode(mode: LocaleMode) {
        if (prefs.getLocaleMode() == mode) return
        prefs.setLocaleMode(mode)
        recreate()
    }

    override fun setCustomTextScalePercent(percent: Int?) {
        prefs.setCustomTextScalePercent(percent)
        val stored = prefs.getCustomTextScalePercent()
        val effectivePct = LocaleHelper.resolveEffectiveFontScalePercent(
            systemFontScale = systemBaseFontScale,
            customPercent = stored,
            respectLargerSystem = state.respectSystemLargerText
        )
        state = state.copy(customTextScalePercent = stored)
        val updatedCtx = currentUiContext()
        val msg = updatedCtx.getString(R.string.a11y_scale_updated_announce, effectivePct)
        state = state.copy(liveStatusMessage = msg)
        renderCurrentScreen()
        announcePolite(msg)
    }

    override fun setRespectSystemLargerText(respect: Boolean) {
        prefs.setRespectSystemLargerText(respect)
        state = state.copy(respectSystemLargerText = respect, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun setIncreasedReadability(enabled: Boolean) {
        prefs.setIncreasedReadability(enabled)
        state = state.copy(increasedReadability = enabled, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun setEnhancedFocusIndicators(enabled: Boolean) {
        prefs.setEnhancedFocusIndicators(enabled)
        state = state.copy(enhancedFocusIndicators = enabled, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun setSimplifiedLayout(enabled: Boolean) {
        prefs.setSimplifiedLayout(enabled)
        state = state.copy(simplifiedLayout = enabled, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun setReducedMotionMode(mode: ReducedMotionMode) {
        prefs.setReducedMotionMode(mode)
        state = state.copy(reducedMotionMode = mode, liveStatusMessage = null)
        renderCurrentScreen()
    }

    override fun resetAccessibilitySettings() {
        prefs.resetAccessibilityPreferences()
        state = state.copy(
            themeMode = prefs.getThemeMode(),
            draftThemeMode = null,
            customTextScalePercent = prefs.getCustomTextScalePercent(),
            respectSystemLargerText = prefs.isRespectSystemLargerText(),
            increasedReadability = prefs.isIncreasedReadability(),
            enhancedFocusIndicators = prefs.isEnhancedFocusIndicators(),
            simplifiedLayout = prefs.isSimplifiedLayout(),
            reducedMotionMode = prefs.getReducedMotionMode()
        )
        val updatedCtx = currentUiContext()
        val msg = updatedCtx.getString(R.string.a11y_reset_done)
        state = state.copy(liveStatusMessage = msg)
        renderCurrentScreen()
        announcePolite(msg)
    }

    // --- Data Management (SAF JSON export, validated restore, double-confirmed clear) ---

    override fun exportBackup() {
        val dialogTheme = if (isDarkPalette()) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
        AlertDialog.Builder(this, dialogTheme)
            .setTitle(R.string.data_mgmt_export_warning_title)
            .setMessage(R.string.data_mgmt_export_warning_body)
            .setPositiveButton(R.string.data_mgmt_continue) { _, _ -> launchSafExportPicker() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun launchSafExportPicker() {
        val fileName = "frostready-backup-${DateUtils.today()}.json"
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, fileName)
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, REQ_EXPORT_BACKUP)
        } catch (_: Throwable) {
            Toast.makeText(this, getString(R.string.data_mgmt_export_failed), Toast.LENGTH_LONG).show()
        }
    }

    private fun writeBackupToUri(uri: Uri) {
        executors.runIo(
            task = {
                val backupPrefs = BackupPreferences(
                    themeMode = prefs.getThemeMode(),
                    winterThemeId = prefs.getWinterThemeId(),
                    localeMode = prefs.getLocaleMode(),
                    onboardingCompleted = prefs.isOnboardingCompleted()
                )
                val backup = repository.createBackupSnapshot(backupPrefs, reminderPrefs.load())
                val jsonBytes = LocalBackupManager.toJson(backup).toByteArray(Charsets.UTF_8)
                val out = contentResolver.openOutputStream(uri, "wt")
                    ?: throw IllegalStateException("Cannot open output stream")
                out.use { stream ->
                    stream.write(jsonBytes)
                    stream.flush()
                }
            },
            onSuccess = {
                if (isFinishing || isDestroyed) return@runIo
                val dialogTheme = if (isDarkPalette()) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
                AlertDialog.Builder(this, dialogTheme)
                    .setTitle(R.string.data_mgmt_export_title)
                    .setMessage(R.string.data_mgmt_export_success)
                    .setPositiveButton(R.string.data_mgmt_share_btn) { _, _ -> shareExportedBackup(uri) }
                    .setNegativeButton(R.string.data_mgmt_done, null)
                    .show()
            },
            onError = {
                if (isFinishing || isDestroyed) return@runIo
                Toast.makeText(this, getString(R.string.data_mgmt_export_failed), Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun shareExportedBackup(uri: Uri) {
        Toast.makeText(this, getString(R.string.data_mgmt_share_warning), Toast.LENGTH_LONG).show()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(Intent.createChooser(sendIntent, getString(R.string.data_mgmt_share_chooser)))
        } catch (_: Throwable) {
            Toast.makeText(this, getString(R.string.open_link_failed), Toast.LENGTH_LONG).show()
        }
    }

    override fun importBackup() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain"))
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, REQ_IMPORT_BACKUP)
        } catch (_: Throwable) {
            Toast.makeText(this, getString(R.string.data_mgmt_restore_failed), Toast.LENGTH_LONG).show()
        }
    }

    private fun readBackupFromUri(uri: Uri) {
        executors.runIo(
            task = {
                val input = contentResolver.openInputStream(uri)
                    ?: return@runIo BackupParseResult.Error("UNREADABLE_FILE")
                val raw = input.use { stream ->
                    val buffer = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > FrostReadyBackup.MAX_IMPORT_BYTES) {
                            return@runIo BackupParseResult.Error("FILE_TOO_LARGE")
                        }
                        out.write(buffer, 0, read)
                    }
                    out.toString(Charsets.UTF_8.name())
                }
                LocalBackupManager.parseJson(raw)
            },
            onSuccess = { parseResult ->
                if (isFinishing || isDestroyed) return@runIo
                when (parseResult) {
                    is BackupParseResult.Error -> {
                        val dialogTheme = if (isDarkPalette()) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
                        AlertDialog.Builder(this, dialogTheme)
                            .setTitle(R.string.data_mgmt_restore_title)
                            .setMessage(getString(R.string.data_mgmt_restore_failed))
                            .setPositiveButton(android.R.string.ok, null)
                            .show()
                    }
                    is BackupParseResult.Success -> showRestorePreviewDialog(parseResult.backup)
                }
            },
            onError = {
                if (isFinishing || isDestroyed) return@runIo
                Toast.makeText(this, getString(R.string.data_mgmt_restore_failed), Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showRestorePreviewDialog(backup: FrostReadyBackup) {
        val dialogTheme = if (isDarkPalette()) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
        val msg = getString(
            R.string.data_mgmt_restore_preview_body,
            backup.tasks.size,
            backup.supplies.size,
            backup.maintenance.size,
            backup.activityLog.size
        )
        AlertDialog.Builder(this, dialogTheme)
            .setTitle(R.string.data_mgmt_restore_preview_title)
            .setMessage(msg)
            .setPositiveButton(R.string.data_mgmt_restore_merge) { _, _ -> applyRestore(backup, RestoreMode.MERGE) }
            .setNeutralButton(R.string.data_mgmt_restore_replace) { _, _ ->
                AlertDialog.Builder(this, dialogTheme)
                    .setTitle(R.string.data_mgmt_restore_replace_confirm_title)
                    .setMessage(R.string.data_mgmt_restore_replace_confirm_body)
                    .setPositiveButton(R.string.data_mgmt_restore_replace) { _, _ -> applyRestore(backup, RestoreMode.REPLACE) }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun applyRestore(backup: FrostReadyBackup, mode: RestoreMode) {
        executors.runIo(
            task = { repository.importBackup(backup, mode) },
            onSuccess = { result ->
                if (isFinishing || isDestroyed) return@runIo
                when (result) {
                    is AppResult.Success -> {
                        val s = result.value
                        if (mode == RestoreMode.REPLACE) {
                            backup.preferences?.let { pref ->
                                prefs.setThemeMode(pref.themeMode)
                                prefs.setWinterThemeId(pref.winterThemeId)
                                prefs.setLocaleMode(pref.localeMode)
                                prefs.setOnboardingCompleted(pref.onboardingCompleted)
                            }
                            backup.reminderSettings?.let { rem ->
                                reminderPrefs.setEnabled(rem.enabled)
                                reminderPrefs.setTiming(
                                    rem.upcomingDaysBefore,
                                    rem.expiryDaysBefore,
                                    rem.dailyCheckHour,
                                    rem.dailyCheckMinute
                                )
                            }
                        }
                        Toast.makeText(
                            this,
                            getString(
                                R.string.data_mgmt_restore_success,
                                s.tasksImported,
                                s.suppliesImported,
                                s.maintenanceImported,
                                s.skippedDuplicates
                            ),
                            Toast.LENGTH_LONG
                        ).show()
                        loadAllDataAsync(reconcileReminders = true)
                    }
                    is AppResult.Failure -> {
                        Toast.makeText(
                            this,
                            getString(R.string.data_mgmt_restore_failed),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onError = {
                if (isFinishing || isDestroyed) return@runIo
                Toast.makeText(this, getString(R.string.data_mgmt_restore_failed), Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun clearAllLocalData() {
        val dialogTheme = if (isDarkPalette()) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert
        AlertDialog.Builder(this, dialogTheme)
            .setTitle(R.string.data_mgmt_clear_confirm_1_title)
            .setMessage(R.string.data_mgmt_clear_confirm_1_body)
            .setPositiveButton(R.string.data_mgmt_continue) { _, _ ->
                AlertDialog.Builder(this, dialogTheme)
                    .setTitle(R.string.data_mgmt_clear_confirm_2_title)
                    .setMessage(R.string.data_mgmt_clear_confirm_2_body)
                    .setPositiveButton(R.string.data_mgmt_clear_confirm_btn) { _, _ -> performClearAllLocalData() }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun performClearAllLocalData() {
        executors.runIo(
            task = {
                val res = repository.clearAllData()
                try {
                    reminderReconciler.reconcile(allowNotifyNow = false)
                } catch (_: Throwable) {
                    // Best effort cancellation
                }
                res
            },
            onSuccess = {
                if (isFinishing || isDestroyed) return@runIo
                Toast.makeText(this, getString(R.string.data_mgmt_clear_done), Toast.LENGTH_LONG).show()
                loadAllDataAsync(reconcileReminders = false)
            },
            onError = {
                if (isFinishing || isDestroyed) return@runIo
                Toast.makeText(this, getString(R.string.db_error_message), Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun openExternalUri(uriString: String) {
        val lower = uriString.trim().lowercase(java.util.Locale.ROOT)
        if (!lower.startsWith("mailto:") && !lower.startsWith("tel:") && !lower.startsWith("https://")) {
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString.trim()))
            startActivity(intent)
        } catch (_: Throwable) {
            Toast.makeText(this, getString(R.string.open_link_failed), Toast.LENGTH_LONG).show()
        }
    }

    // --- System bars, insets, back handling & deep links ---

    private fun configureEdgeToEdge() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.TRANSPARENT
    }

    private fun applySystemBarAppearance(palette: FrostPalette, route: ScreenRoute, isWide: Boolean) {
        val topSurfaceColor = when (route) {
            ScreenRoute.Splash -> if (palette.isHighContrast) palette.background else palette.topBar
            is ScreenRoute.Onboarding -> palette.background
            else -> palette.topBar
        }
        val bottomSurfaceColor = when {
            route is ScreenRoute.Splash -> if (palette.isHighContrast) palette.background else palette.topBar
            route is ScreenRoute.Onboarding -> palette.background
            !isWide -> palette.navBar
            else -> palette.background
        }
        val darkStatusIcons = FrostTheme.prefersDarkSystemIcons(topSurfaceColor)
        val darkNavIcons = FrostTheme.prefersDarkSystemIcons(bottomSurfaceColor)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val controller = window.insetsController ?: return
            controller.setSystemBarsAppearance(
                if (darkStatusIcons) WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
            controller.setSystemBarsAppearance(
                if (darkNavIcons) WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        } else {
            @Suppress("DEPRECATION")
            var flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            if (darkStatusIcons) {
                @Suppress("DEPRECATION")
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
            if (darkNavIcons && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = flags
        }
    }

    private fun registerBackHandler() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val cb = OnBackInvokedCallback {
                if (nav.current is ScreenRoute.Onboarding && onboardingPageIndex > 0) {
                    onboardingPageIndex -= 1
                    renderCurrentScreen()
                } else if (nav.popBack()) {
                    state = state.copy(draftThemeMode = null, draftWinterThemeId = null, liveStatusMessage = null)
                    renderCurrentScreen()
                } else {
                    finish()
                }
            }
            backCallback = cb
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb)
        }
    }

    private fun extractDeepLink(intent: Intent?): Pair<String, Long?>? {
        val tab = intent?.getStringExtra(NotificationHelper.EXTRA_NAV_TAB) ?: return null
        val entityId = intent.getLongExtra(NotificationHelper.EXTRA_ENTITY_ID, -1L).takeIf { it > 0L }
        intent.removeExtra(NotificationHelper.EXTRA_NAV_TAB)
        intent.removeExtra(NotificationHelper.EXTRA_ENTITY_ID)
        return tab to entityId
    }

    private fun consumePendingDeepLink() {
        val (tab, entityId) = pendingDeepLink ?: return
        pendingDeepLink = null
        val target = when (tab) {
            "checklist" -> if (entityId != null) ScreenRoute.TaskDetail(entityId) else ScreenRoute.Checklist
            "supplies", "inventory" -> if (entityId != null) ScreenRoute.InventoryDetail(entityId) else ScreenRoute.Inventory
            "maintenance" -> if (entityId != null) ScreenRoute.MaintenanceDetail(entityId) else ScreenRoute.Maintenance
            else -> ScreenRoute.Dashboard
        }
        nav.navigateTo(target)
    }

    companion object {
        private const val MAX_SPLASH_MS = 5_000L
        private const val REQ_NOTIFICATIONS = 402
        private const val REQ_EXPORT_BACKUP = 403
        private const val REQ_IMPORT_BACKUP = 404
        private const val KEY_ROUTE = "state_route"
        private const val KEY_SPLASH_DEADLINE_ELAPSED_MS = "state_splash_deadline_elapsed_ms"
        private const val KEY_SPLASH_USER_TAPPED = "state_splash_user_tapped"
        private const val KEY_ONBOARDING_PAGE = "state_onboarding_page"
        private const val KEY_TASK_QUERY = "state_task_query"
        private const val KEY_SUPPLY_QUERY = "state_supply_query"
        private const val KEY_MAINT_QUERY = "state_maint_query"
        private const val KEY_GLOBAL_QUERY = "state_global_query"
    }
}
