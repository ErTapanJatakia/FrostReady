package com.frostready.app.ui.theme

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import com.frostready.app.core.ThemeMode
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Runtime accessibility display options affecting typography, outlines, focus stroke width,
 * and decorative pattern suppression.
 */
data class FrostVisualConfig(
    val increasedReadability: Boolean = false,
    val enhancedFocusIndicators: Boolean = true,
    val simplifiedLayout: Boolean = false
)

/**
 * Complete theme design system tokens covering primary, secondary, surfaces,
 * text, disabled, focus, charts, dialogs, dividers, status colors, and optional
 * tasteful winter-camouflage canvas pattern.
 */
data class FrostPalette(
    val isDark: Boolean,
    val isHighContrast: Boolean,
    val background: Int,
    val surface: Int,
    val surfaceVariant: Int,
    val surfaceElevated: Int,
    val topBar: Int,
    val navBar: Int,
    val navActivePill: Int,
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val secondary: Int,
    val onSecondary: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val disabledText: Int,
    val disabledContainer: Int,
    val outline: Int,
    val focusStroke: Int,
    val divider: Int,
    val chartTrack: Int,
    val chartFill: Int,
    val chartSecondary: Int,
    val dialogBackground: Int,
    val success: Int,
    val successContainer: Int,
    val onSuccessContainer: Int,
    val warning: Int,
    val warningContainer: Int,
    val onWarningContainer: Int,
    val error: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    val ripple: Int,
    val borderWidthDp: Int,
    val patternStyle: CanvasPatternStyle = CanvasPatternStyle.NONE,
    val camoColorA: Int = Color.TRANSPARENT,
    val camoColorB: Int = Color.TRANSPARENT,
    val visualConfig: FrostVisualConfig = FrostVisualConfig()
)

object FrostTheme {

    val HighContrast = FrostPalette(
        isDark = true,
        isHighContrast = true,
        background = Color.parseColor("#000000"),
        surface = Color.parseColor("#000000"),
        surfaceVariant = Color.parseColor("#141414"),
        surfaceElevated = Color.parseColor("#0A0A0A"),
        topBar = Color.parseColor("#000000"),
        navBar = Color.parseColor("#000000"),
        navActivePill = Color.parseColor("#FFD60A"),
        primary = Color.parseColor("#FFD60A"),
        onPrimary = Color.parseColor("#000000"),
        primaryContainer = Color.parseColor("#1F1A00"),
        onPrimaryContainer = Color.parseColor("#FFE866"),
        secondary = Color.parseColor("#4CE0FF"),
        onSecondary = Color.parseColor("#000000"),
        textPrimary = Color.parseColor("#FFFFFF"),
        textSecondary = Color.parseColor("#F0F0F0"),
        disabledText = Color.parseColor("#B5B5B5"),
        disabledContainer = Color.parseColor("#1C1C1C"),
        outline = Color.parseColor("#FFFFFF"),
        focusStroke = Color.parseColor("#4CE0FF"),
        divider = Color.parseColor("#B8B8B8"),
        chartTrack = Color.parseColor("#333333"),
        chartFill = Color.parseColor("#FFD60A"),
        chartSecondary = Color.parseColor("#4CE0FF"),
        dialogBackground = Color.parseColor("#000000"),
        success = Color.parseColor("#5CFFA1"),
        successContainer = Color.parseColor("#002B12"),
        onSuccessContainer = Color.parseColor("#9EFFC7"),
        warning = Color.parseColor("#FFD60A"),
        warningContainer = Color.parseColor("#2B2100"),
        onWarningContainer = Color.parseColor("#FFF099"),
        error = Color.parseColor("#FF7A7A"),
        errorContainer = Color.parseColor("#360000"),
        onErrorContainer = Color.parseColor("#FFC7C7"),
        ripple = Color.parseColor("#44FFD60A"),
        borderWidthDp = 2
    )

    fun resolve(
        context: Context,
        mode: ThemeMode,
        themeId: WinterThemeId = WinterThemeId.RUSSIAN_WINTER_CLASSIC,
        visualConfig: FrostVisualConfig = FrostVisualConfig()
    ): FrostPalette {
        if (mode == ThemeMode.HIGH_CONTRAST) {
            return HighContrast.copy(
                borderWidthDp = if (visualConfig.increasedReadability) 3 else HighContrast.borderWidthDp,
                visualConfig = visualConfig
            )
        }
        val isDark = when (mode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.HIGH_CONTRAST -> true
            ThemeMode.SYSTEM -> {
                val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                nightMask == Configuration.UI_MODE_NIGHT_YES
            }
        }
        val base = WinterThemeCatalog.buildPalette(themeId, isDark, isHighContrast = false)
        return applyVisualConfig(base, visualConfig)
    }

    fun applyVisualConfig(palette: FrostPalette, visualConfig: FrostVisualConfig): FrostPalette {
        if (palette.isHighContrast) {
            return palette.copy(
                borderWidthDp = if (visualConfig.increasedReadability) 3 else palette.borderWidthDp,
                visualConfig = visualConfig
            )
        }
        var updated = palette.copy(
            patternStyle = if (visualConfig.simplifiedLayout) CanvasPatternStyle.NONE else palette.patternStyle,
            visualConfig = visualConfig
        )
        if (visualConfig.increasedReadability) {
            val strengthenedSecondary = mixColor(updated.textSecondary, updated.textPrimary, 0.45f)
            val strengthenedOutline = if (updated.isDark) {
                mixColor(updated.outline, updated.textSecondary, 0.45f)
            } else {
                mixColor(updated.outline, updated.textPrimary, 0.38f)
            }
            updated = updated.copy(
                textSecondary = strengthenedSecondary,
                outline = strengthenedOutline,
                divider = strengthenedOutline,
                borderWidthDp = maxOf(updated.borderWidthDp, 2)
            )
        }
        return updated
    }

    fun focusStrokeWidthDp(palette: FrostPalette): Int = when {
        palette.isHighContrast && palette.visualConfig.enhancedFocusIndicators -> 4
        palette.isHighContrast -> 3
        palette.visualConfig.enhancedFocusIndicators -> 3
        else -> 2
    }

    fun canvasBackground(palette: FrostPalette): Drawable =
        if (palette.patternStyle != CanvasPatternStyle.NONE &&
            !palette.isHighContrast &&
            !palette.visualConfig.simplifiedLayout
        ) {
            CamoPatternDrawable(palette.background, palette.camoColorA, palette.camoColorB, palette.patternStyle)
        } else {
            ColorDrawable(palette.background)
        }

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun roundedSurface(
        context: Context,
        fillColor: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1,
        radiusDp: Int = 16
    ): GradientDrawable = GradientDrawable().apply {
        setColor(fillColor)
        cornerRadius = dp(context, radiusDp).toFloat()
        if (strokeColor != null && strokeWidthDp > 0) {
            setStroke(dp(context, strokeWidthDp), strokeColor)
        }
    }

    fun rippleRounded(
        context: Context,
        fillColor: Int,
        rippleColor: Int,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1,
        radiusDp: Int = 14
    ): RippleDrawable {
        val content = roundedSurface(context, fillColor, strokeColor, strokeWidthDp, radiusDp)
        val mask = roundedSurface(context, Color.WHITE, null, 0, radiusDp)
        return RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask)
    }

    fun focusableButtonDrawable(
        context: Context,
        palette: FrostPalette,
        fillColor: Int,
        strokeColor: Int? = null,
        radiusDp: Int = 14,
        focusStrokeOverride: Int? = null
    ): StateListDrawable = StateListDrawable().apply {
        val disabled = roundedSurface(context, palette.disabledContainer, palette.outline, 1, radiusDp)
        val focusedFill = if (palette.visualConfig.enhancedFocusIndicators && fillColor == Color.TRANSPARENT) {
            palette.ripple
        } else {
            fillColor
        }
        val focused = roundedSurface(
            context,
            focusedFill,
            focusStrokeOverride ?: palette.focusStroke,
            focusStrokeWidthDp(palette),
            radiusDp
        )
        val normal = rippleRounded(
            context,
            fillColor,
            palette.ripple,
            strokeColor,
            palette.borderWidthDp,
            radiusDp
        )
        addState(intArrayOf(-android.R.attr.state_enabled), disabled)
        addState(intArrayOf(android.R.attr.state_focused), focused)
        addState(intArrayOf(), normal)
    }

    /** Input/dropdown background with a distinct high-visibility focus border for keyboard and switch users. */
    fun focusableInputDrawable(
        context: Context,
        palette: FrostPalette,
        fillColor: Int = palette.surface,
        radiusDp: Int = 14
    ): StateListDrawable = StateListDrawable().apply {
        val focused = roundedSurface(
            context,
            fillColor,
            palette.focusStroke,
            focusStrokeWidthDp(palette),
            radiusDp
        )
        val normal = roundedSurface(
            context,
            fillColor,
            palette.outline,
            palette.borderWidthDp,
            radiusDp
        )
        addState(intArrayOf(android.R.attr.state_focused), focused)
        addState(intArrayOf(), normal)
    }

    /** Computes WCAG 2.2 relative luminance contrast ratio between two opaque ARGB colors. */
    fun contrastRatio(foreground: Int, background: Int): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    /** Returns true when light-colored surfaces need dark status/navigation bar icons for readability. */
    fun prefersDarkSystemIcons(backgroundColor: Int): Boolean =
        relativeLuminance(backgroundColor) > 0.35

    fun relativeLuminance(color: Int): Double {
        fun channel(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(Color.red(color)) +
            0.7152 * channel(Color.green(color)) +
            0.0722 * channel(Color.blue(color))
    }

    private fun mixColor(from: Int, to: Int, fraction: Float): Int {
        val f = fraction.coerceIn(0f, 1f)
        val inv = 1f - f
        val r = (Color.red(from) * inv + Color.red(to) * f).roundToInt().coerceIn(0, 255)
        val g = (Color.green(from) * inv + Color.green(to) * f).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(from) * inv + Color.blue(to) * f).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
