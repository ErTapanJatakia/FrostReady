package com.frostready.app.ui.components

import android.content.Context

/**
 * Window-size decisions shared by the app shell and automated responsive-layout tests.
 *
 * Use smallestScreenWidthDp for the expanded navigation decision: a phone rotated to
 * landscape may have a wide current window but remains a compact-handset form factor.
 */
object ResponsiveLayout {
    const val EXPANDED_SMALLEST_WIDTH_DP = 600
    const val NAV_RAIL_WIDTH_DP = 97 // 96dp rail plus 1dp divider
    const val CONTENT_MAX_WIDTH_DP = 720
    const val CONTENT_HORIZONTAL_PADDING_DP = 32

    fun isExpanded(context: Context): Boolean {
        val config = context.resources.configuration
        // A tablet in split-screen may have a compact app window despite its device class.
        return config.smallestScreenWidthDp >= EXPANDED_SMALLEST_WIDTH_DP &&
            config.screenWidthDp >= EXPANDED_SMALLEST_WIDTH_DP
    }

    /**
     * Maximum content width after accounting for the navigation rail and the 16dp
     * horizontal padding on each side of the content container.
     */
    fun contentWidthDp(context: Context): Int {
        val config = context.resources.configuration
        val railWidth = if (isExpanded(context)) NAV_RAIL_WIDTH_DP else 0
        val available = config.screenWidthDp - railWidth - CONTENT_HORIZONTAL_PADDING_DP
        return available.coerceAtLeast(1).coerceAtMost(CONTENT_MAX_WIDTH_DP)
    }
}
