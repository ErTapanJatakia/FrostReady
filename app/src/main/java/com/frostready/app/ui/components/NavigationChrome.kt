package com.frostready.app.ui.components

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.frostready.app.R
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.FrostTheme

data class NavDestination(
    val index: Int,
    val route: ScreenRoute,
    val labelRes: Int,
    val iconRes: Int
)

/**
 * Responsive navigation chrome: Top App Bar (with quick Search, Accessibility Settings,
 * and Settings actions), compact Bottom Navigation Bar, and wide-screen (>=600dp) NavigationRail.
 */
object NavigationChrome {

    val destinations: List<NavDestination> = listOf(
        NavDestination(0, ScreenRoute.Dashboard, R.string.tab_dashboard, R.drawable.ic_nav_home),
        NavDestination(1, ScreenRoute.Checklist, R.string.tab_checklist, R.drawable.ic_nav_checklist),
        NavDestination(2, ScreenRoute.Inventory, R.string.tab_inventory, R.drawable.ic_nav_supplies),
        NavDestination(3, ScreenRoute.Maintenance, R.string.tab_maintenance, R.drawable.ic_nav_maintenance),
        NavDestination(4, ScreenRoute.Categories, R.string.tab_categories, R.drawable.ic_nav_categories)
    )

    fun topBar(
        context: Context,
        palette: FrostPalette,
        title: String,
        subtitle: String? = null,
        showBack: Boolean,
        showSearchAction: Boolean,
        showSettingsAction: Boolean,
        onBack: () -> Unit,
        onSearch: () -> Unit,
        onSettings: () -> Unit,
        showAccessibilityAction: Boolean = false,
        onAccessibility: (() -> Unit)? = null
    ): LinearLayout {
        val barInk = if (palette.isHighContrast) palette.textPrimary else if (palette.isDark) palette.textPrimary else palette.onPrimary
        val barSub = if (palette.isHighContrast) palette.textSecondary else if (palette.isDark) palette.textSecondary else 0xFFD9ECFC.toInt()
        val largeScale = context.resources.configuration.fontScale >= 1.45f

        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(palette.topBar)
            minimumHeight = FrostTheme.dp(context, 60)
            setPadding(FrostTheme.dp(context, 8), FrostTheme.dp(context, 8), FrostTheme.dp(context, 8), FrostTheme.dp(context, 8))

            if (showBack) {
                addView(iconActionButton(context, palette, R.drawable.ic_action_back, barInk, context.getString(R.string.nav_back), onBack))
            } else {
                addView(LinearLayout(context).apply {
                    gravity = Gravity.CENTER
                    val padLogo = FrostTheme.dp(context, 4)
                    setPadding(padLogo, padLogo, padLogo, padLogo)
                    background = FrostTheme.roundedSurface(context, 0xFFEAF3FA.toInt(), null, 0, 10)
                    layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 38), FrostTheme.dp(context, 38)).apply {
                        marginStart = FrostTheme.dp(context, 8)
                        marginEnd = FrostTheme.dp(context, 10)
                    }
                    addView(ImageView(context).apply {
                        setImageResource(R.drawable.ic_frostready_logo)
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    })
                })
            }

            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = if (showBack) FrostTheme.dp(context, 4) else 0
                    marginEnd = FrostTheme.dp(context, 4)
                }
                addView(TextView(context).apply {
                    text = title
                    textSize = if (largeScale && showAccessibilityAction) 17f else 19f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(barInk)
                    maxLines = if (largeScale) 4 else 2
                    A11yHelper.setHeading(this)
                })
                if (!subtitle.isNullOrBlank()) {
                    addView(TextView(context).apply {
                        text = subtitle
                        textSize = 12f
                        setTextColor(barSub)
                        maxLines = if (largeScale) 4 else 2
                    })
                }
            })

            if (showSearchAction) {
                addView(iconActionButton(context, palette, R.drawable.ic_action_search, barInk, context.getString(R.string.nav_search), onSearch))
            }
            if (showAccessibilityAction && onAccessibility != null) {
                addView(iconActionButton(context, palette, R.drawable.ic_action_accessibility, barInk, context.getString(R.string.nav_accessibility), onAccessibility))
            }
            if (showSettingsAction) {
                addView(iconActionButton(context, palette, R.drawable.ic_action_settings, barInk, context.getString(R.string.nav_settings), onSettings))
            }
        }
    }

    private fun iconActionButton(
        context: Context,
        palette: FrostPalette,
        iconRes: Int,
        tintColor: Int,
        description: String,
        onClick: () -> Unit
    ): LinearLayout = LinearLayout(context).apply {
        gravity = Gravity.CENTER
        val size = FrostTheme.dp(context, 48)
        layoutParams = LinearLayout.LayoutParams(size, size)
        contentDescription = description
        background = FrostTheme.focusableButtonDrawable(
            context, palette, 0x00000000, null, 24, focusStrokeOverride = tintColor
        )
        A11yHelper.applyButtonSemantics(this)
        setOnClickListener { onClick() }
        addView(ImageView(context).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(tintColor)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 24), FrostTheme.dp(context, 24))
        })
    }

    fun bottomNavBar(
        context: Context,
        palette: FrostPalette,
        activeIndex: Int,
        onSelect: (ScreenRoute) -> Unit
    ): LinearLayout {
        val outer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.navBar)
        }
        outer.addView(View(context).apply {
            setBackgroundColor(palette.divider)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                FrostTheme.dp(context, if (palette.isHighContrast || palette.visualConfig.increasedReadability) 2 else 1)
            )
        })
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(FrostTheme.dp(context, 4), FrostTheme.dp(context, 6), FrostTheme.dp(context, 4), FrostTheme.dp(context, 6))
        }
        for (dest in destinations) {
            val selected = dest.index == activeIndex
            row.addView(navItem(context, palette, dest, selected, compact = true) { onSelect(dest.route) }.apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
        }
        outer.addView(row)
        return outer
    }

    fun applyTopBarInsets(topBar: LinearLayout, left: Int, top: Int, right: Int) {
        val ctx = topBar.context
        val base = FrostTheme.dp(ctx, 8)
        topBar.minimumHeight = FrostTheme.dp(ctx, 60) + top
        topBar.setPadding(base + left, base + top, base + right, base)
    }

    fun applyBottomNavInsets(bottomBar: LinearLayout, left: Int, right: Int, bottom: Int) {
        bottomBar.setPadding(left, 0, right, bottom)
    }

    fun navigationRail(
        context: Context,
        palette: FrostPalette,
        activeIndex: Int,
        onSelect: (ScreenRoute) -> Unit
    ): LinearLayout {
        val rail = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setBackgroundColor(palette.navBar)
            setPadding(FrostTheme.dp(context, 8), FrostTheme.dp(context, 12), FrostTheme.dp(context, 8), FrostTheme.dp(context, 12))
            layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 96), ViewGroup.LayoutParams.MATCH_PARENT)
        }
        for (dest in destinations) {
            val selected = dest.index == activeIndex
            rail.addView(navItem(context, palette, dest, selected, compact = false) { onSelect(dest.route) }.apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = FrostTheme.dp(context, 8)
                }
            })
        }
        return rail
    }

    fun applyNavRailInsets(rail: LinearLayout, left: Int, bottom: Int) {
        val ctx = rail.context
        val h = FrostTheme.dp(ctx, 8)
        val v = FrostTheme.dp(ctx, 12)
        rail.setPadding(h + left, v, h, v + bottom)
        val lp = rail.layoutParams
        val targetWidth = FrostTheme.dp(ctx, 96) + left
        if (lp != null && lp.width != targetWidth) {
            lp.width = targetWidth
            rail.layoutParams = lp
        }
    }

    private fun navItem(
        context: Context,
        palette: FrostPalette,
        dest: NavDestination,
        selected: Boolean,
        compact: Boolean,
        onClick: () -> Unit
    ): LinearLayout {
        val label = context.getString(dest.labelRes)
        val iconTint = when {
            selected && palette.isHighContrast -> palette.onPrimary
            selected -> palette.primary
            else -> palette.textSecondary
        }
        val textColor = when {
            selected -> palette.primary
            else -> palette.textSecondary
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            minimumWidth = FrostTheme.dp(context, 48)
            minimumHeight = FrostTheme.dp(context, if (compact) 56 else 64)
            setPadding(FrostTheme.dp(context, 4), FrostTheme.dp(context, 6), FrostTheme.dp(context, 4), FrostTheme.dp(context, 6))
            isSelected = selected
            contentDescription = if (selected && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                "$label, ${context.getString(R.string.selected_badge)}"
            } else {
                label
            }
            background = FrostTheme.focusableButtonDrawable(context, palette, 0x00000000, null, 14)
            A11yHelper.applyButtonSemantics(
                this,
                roleStateDescription = if (selected) context.getString(R.string.selected_badge) else null,
                selected = selected
            )
            setOnClickListener { onClick() }

            val pill = LinearLayout(context).apply {
                gravity = Gravity.CENTER
                if (selected) {
                    background = FrostTheme.roundedSurface(context, palette.navActivePill, null, 0, 16)
                }
                layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 52), FrostTheme.dp(context, 30))
                addView(ImageView(context).apply {
                    setImageResource(dest.iconRes)
                    imageTintList = ColorStateList.valueOf(iconTint)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 22), FrostTheme.dp(context, 22))
                })
            }
            addView(pill)

            addView(TextView(context).apply {
                text = label
                textSize = 11f
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(textColor)
                maxLines = 3
                gravity = Gravity.CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setPadding(0, FrostTheme.dp(context, 3), 0, 0)
            })
        }
    }
}
