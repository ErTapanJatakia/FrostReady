package com.frostready.app.ui.components

import android.os.Build
import android.view.View
import android.view.WindowInsets

data class SafeInsets(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0,
    val imeBottom: Int = 0
)

/**
 * Extracts unified safe WindowInsets across API 23-35+ combining status/navigation bars,
 * display cutouts, and soft keyboard (IME) insets for gesture and 3-button navigation modes.
 */
object WindowInsetsHelper {

    fun extractSafeInsets(insets: WindowInsets): SafeInsets {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val barsAndCutout = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsets.Type.ime())
            return SafeInsets(
                left = barsAndCutout.left,
                top = barsAndCutout.top,
                right = barsAndCutout.right,
                bottom = barsAndCutout.bottom,
                imeBottom = ime.bottom
            )
        }
        @Suppress("DEPRECATION")
        val sysLeft = insets.systemWindowInsetLeft
        @Suppress("DEPRECATION")
        val sysTop = insets.systemWindowInsetTop
        @Suppress("DEPRECATION")
        val sysRight = insets.systemWindowInsetRight
        @Suppress("DEPRECATION")
        val sysBottom = insets.systemWindowInsetBottom

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val cutout = insets.displayCutout
            return SafeInsets(
                left = maxOf(sysLeft, cutout?.safeInsetLeft ?: 0),
                top = maxOf(sysTop, cutout?.safeInsetTop ?: 0),
                right = maxOf(sysRight, cutout?.safeInsetRight ?: 0),
                bottom = maxOf(sysBottom, cutout?.safeInsetBottom ?: 0),
                imeBottom = sysBottom
            )
        }
        return SafeInsets(
            left = sysLeft,
            top = sysTop,
            right = sysRight,
            bottom = sysBottom,
            imeBottom = sysBottom
        )
    }

    fun attach(root: View, onApply: (SafeInsets) -> Unit) {
        root.setOnApplyWindowInsetsListener { _, insets ->
            onApply(extractSafeInsets(insets))
            insets
        }
        root.requestApplyInsets()
    }
}
