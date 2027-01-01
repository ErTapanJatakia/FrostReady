package com.frostready.app.ui.components

import android.annotation.SuppressLint

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.frostready.app.R
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.FrostTheme

/**
 * Reusable accessible UI building blocks styled via [FrostPalette].
 * All interactive elements respect 48dp minimum touch targets and adaptive 200% font-scale reflow.
 */
object FrostUi {

    fun dp(context: Context, value: Int): Int = FrostTheme.dp(context, value)

    /** True when text scaling >= 145% on a compact handheld width (<520dp). */
    fun shouldStackPairs(context: Context): Boolean {
        val cfg = context.resources.configuration
        return cfg.fontScale >= 1.45f && cfg.screenWidthDp < 520
    }

    /** Multi-line wrapping container for status badges and pills so badges never clip off-screen at 200% scale. */
    fun wrappingBadgeRow(context: Context, hGapDp: Int = 6, vGapDp: Int = 4): ViewGroup =
        WrapLayout(context, dp(context, hGapDp), dp(context, vGapDp))

    /** Renders two sibling tiles/buttons side-by-side normally, stacking cleanly at large font scales. */
    fun responsivePair(
        context: Context,
        first: View,
        second: View,
        gapDp: Int = 8,
        bottomMarginDp: Int = 8
    ): LinearLayout {
        val stacked = shouldStackPairs(context)
        val gapPx = dp(context, gapDp)
        return LinearLayout(context).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(context, bottomMarginDp) }

            first.layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = gapPx
                }
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = gapPx / 2
                }
            }
            second.layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = gapPx / 2
                }
            }
            addView(first)
            addView(second)
        }
    }

    fun card(
        context: Context,
        palette: FrostPalette,
        fillColor: Int = palette.surface,
        strokeColor: Int = palette.outline,
        paddingDp: Int = 16,
        marginBottomDp: Int = 12,
        onClick: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val pad = dp(context, paddingDp)
        setPadding(pad, pad, pad, pad)
        background = if (onClick != null) {
            FrostTheme.focusableButtonDrawable(context, palette, fillColor, strokeColor, 16)
        } else {
            FrostTheme.roundedSurface(context, fillColor, strokeColor, palette.borderWidthDp, 16)
        }
        if (onClick != null) {
            isClickable = true
            isFocusable = true
            minimumHeight = dp(context, 48)
            A11yHelper.applyButtonSemantics(this)
            setOnClickListener { onClick() }
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(context, marginBottomDp)
        }
    }

    fun sectionTitle(
        context: Context,
        palette: FrostPalette,
        text: String,
        topMarginDp: Int = 8,
        bottomMarginDp: Int = 8
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 18f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(palette.textPrimary)
        isAllCaps = false
        setPadding(0, dp(context, topMarginDp), 0, dp(context, bottomMarginDp))
        setLineSpacing(0f, if (palette.visualConfig.increasedReadability) 1.32f else 1.15f)
        A11yHelper.setHeading(this)
    }

    fun bodyText(
        context: Context,
        palette: FrostPalette,
        text: String,
        color: Int = palette.textPrimary,
        sizeSp: Float = 15f,
        bold: Boolean = false,
        bottomPaddingDp: Int = 0
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = sizeSp
        if (bold || palette.visualConfig.increasedReadability && sizeSp >= 15f && color == palette.textPrimary) {
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
        setTextColor(color)
        setLineSpacing(0f, if (palette.visualConfig.increasedReadability) 1.38f else 1.25f)
        if (bottomPaddingDp > 0) setPadding(0, 0, 0, dp(context, bottomPaddingDp))
    }

    fun labelText(
        context: Context,
        palette: FrostPalette,
        text: String,
        color: Int = palette.textSecondary,
        sizeSp: Float = 13f
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = sizeSp
        setTextColor(color)
        setLineSpacing(0f, if (palette.visualConfig.increasedReadability) 1.35f else 1.2f)
    }

    fun badge(
        context: Context,
        palette: FrostPalette,
        text: String,
        bgColor: Int,
        fgColor: Int
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 12f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fgColor)
        setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4))
        background = FrostTheme.roundedSurface(
            context,
            bgColor,
            if (palette.isHighContrast || palette.visualConfig.increasedReadability) fgColor else null,
            if (palette.isHighContrast || palette.visualConfig.increasedReadability) 1 else 0,
            10
        )
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginEnd = dp(context, 6)
            bottomMargin = dp(context, 4)
        }
    }

    fun primaryButton(
        context: Context,
        palette: FrostPalette,
        text: String,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        this.text = text
        isAllCaps = false
        textSize = 15f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(stateColorList(palette.onPrimary, palette.disabledText))
        minimumHeight = dp(context, 48)
        setPadding(dp(context, 18), dp(context, 12), dp(context, 18), dp(context, 12))
        background = FrostTheme.focusableButtonDrawable(context, palette, palette.primary, null, 14)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    fun secondaryButton(
        context: Context,
        palette: FrostPalette,
        text: String,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(stateColorList(palette.onPrimaryContainer, palette.disabledText))
        minimumHeight = dp(context, 48)
        setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10))
        background = FrostTheme.focusableButtonDrawable(
            context,
            palette,
            palette.primaryContainer,
            if (palette.isHighContrast || palette.visualConfig.increasedReadability) palette.outline else null,
            12
        )
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    fun outlinedButton(
        context: Context,
        palette: FrostPalette,
        text: String,
        textColor: Int = palette.primary,
        strokeColor: Int = palette.outline,
        onClick: () -> Unit
    ): Button = Button(context).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(stateColorList(textColor, palette.disabledText))
        minimumHeight = dp(context, 48)
        setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10))
        background = FrostTheme.focusableButtonDrawable(context, palette, palette.surface, strokeColor, 12)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    fun dangerButton(
        context: Context,
        palette: FrostPalette,
        text: String,
        onClick: () -> Unit
    ): Button = outlinedButton(
        context = context,
        palette = palette,
        text = text,
        textColor = palette.error,
        strokeColor = palette.error,
        onClick = onClick
    )

    fun disabledButton(
        context: Context,
        palette: FrostPalette,
        text: String
    ): Button = Button(context).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(palette.disabledText)
        minimumHeight = dp(context, 48)
        setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10))
        background = FrostTheme.focusableButtonDrawable(context, palette, palette.primary, palette.outline, 12)
        A11yHelper.applyDisabledSemantics(this, context.getString(R.string.a11y_disabled_state))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    fun chip(
        context: Context,
        palette: FrostPalette,
        text: String,
        selected: Boolean,
        onClick: () -> Unit
    ): TextView = TextView(context).apply {
        this.text = text
        textSize = 13f
        setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
        setTextColor(if (selected) palette.onPrimary else palette.textPrimary)
        gravity = Gravity.CENTER
        minimumHeight = dp(context, 48)
        setPadding(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10))
        background = FrostTheme.focusableButtonDrawable(
            context,
            palette,
            if (selected) palette.primary else palette.surface,
            if (selected) palette.primary else palette.outline,
            24
        )
        contentDescription = if (selected && android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.R) {
            "$text, ${context.getString(R.string.selected_badge)}"
        } else {
            text
        }
        A11yHelper.applyButtonSemantics(
            this,
            roleStateDescription = if (selected) context.getString(R.string.selected_badge) else null,
            selected = selected
        )
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginEnd = dp(context, 8)
            bottomMargin = dp(context, 6)
        }
    }

    fun progressBar(
        context: Context,
        palette: FrostPalette,
        progress: Int,
        tintColor: Int = palette.primary,
        label: String? = null,
        detailSummary: String? = null
    ): ProgressBar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
        val clamped = progress.coerceIn(0, 100)
        max = 100
        this.progress = clamped
        progressTintList = ColorStateList.valueOf(tintColor)
        progressBackgroundTintList = ColorStateList.valueOf(
            if (palette.isHighContrast) palette.divider else palette.chartTrack
        )
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        contentDescription = when {
            !label.isNullOrBlank() && !detailSummary.isNullOrBlank() ->
                "$label: $clamped%. $detailSummary"
            !label.isNullOrBlank() -> context.getString(
                if (clamped >= 80) R.string.a11y_progress_target_met else R.string.a11y_progress_below_target,
                label,
                clamped
            )
            else -> context.getString(R.string.a11y_progress_desc, clamped)
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 10)
        ).apply {
            topMargin = dp(context, 6)
            bottomMargin = dp(context, 6)
        }
    }

    fun statTile(
        context: Context,
        palette: FrostPalette,
        label: String,
        value: String,
        accentColor: Int = palette.textPrimary,
        onClick: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val pad = dp(context, 12)
        setPadding(pad, pad, pad, pad)
        background = if (onClick != null) {
            FrostTheme.focusableButtonDrawable(context, palette, palette.surface, palette.outline, 14)
        } else {
            FrostTheme.roundedSurface(context, palette.surface, palette.outline, palette.borderWidthDp, 14)
        }
        if (onClick != null) {
            isClickable = true
            isFocusable = true
            minimumHeight = dp(context, 48)
            A11yHelper.applyButtonSemantics(this)
            setOnClickListener { onClick() }
        }
        contentDescription = "$label: $value"
        addView(TextView(context).apply {
            text = value
            textSize = 22f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(accentColor)
        })
        addView(TextView(context).apply {
            text = label
            textSize = 12f
            setTextColor(palette.textSecondary)
            setLineSpacing(0f, if (palette.visualConfig.increasedReadability) 1.3f else 1.15f)
        })
    }

    fun settingsRow(
        context: Context,
        palette: FrostPalette,
        iconRes: Int,
        title: String,
        subtitle: String? = null,
        onClick: () -> Unit
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(context, 60)
        setPadding(dp(context, 14), dp(context, 12), dp(context, 12), dp(context, 12))
        background = FrostTheme.focusableButtonDrawable(
            context,
            palette,
            palette.surface,
            palette.outline,
            14
        )
        A11yHelper.applyButtonSemantics(this)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(context, 8) }

        val isBrandMark = iconRes == R.drawable.ic_frostready_logo
        val iconBg = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(if (isBrandMark) 0xFFEAF3FA.toInt() else palette.primaryContainer)
                cornerRadius = dp(context, 10).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(dp(context, 40), dp(context, 40)).apply {
                marginEnd = dp(context, 12)
            }
            addView(ImageView(context).apply {
                setImageResource(iconRes)
                if (!isBrandMark) {
                    imageTintList = ColorStateList.valueOf(palette.onPrimaryContainer)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                val iconSize = if (isBrandMark) 30 else 22
                layoutParams = LinearLayout.LayoutParams(dp(context, iconSize), dp(context, iconSize))
            })
        }
        addView(iconBg)

        val textCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(bodyText(context, palette, title, sizeSp = 15f, bold = true))
            if (!subtitle.isNullOrBlank()) {
                addView(labelText(context, palette, subtitle, sizeSp = 13f))
            }
        }
        addView(textCol)

        addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_chevron_right)
            imageTintList = ColorStateList.valueOf(palette.textSecondary)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = LinearLayout.LayoutParams(dp(context, 22), dp(context, 22))
        })
    }

    fun divider(context: Context, palette: FrostPalette): View = View(context).apply {
        setBackgroundColor(palette.divider)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, if (palette.isHighContrast || palette.visualConfig.increasedReadability) 2 else 1)
        ).apply {
            topMargin = dp(context, 8)
            bottomMargin = dp(context, 8)
        }
    }

    fun searchInput(
        context: Context,
        palette: FrostPalette,
        hint: String,
        initialText: String
    ): EditText = EditText(context).apply {
        this.hint = hint
        setText(initialText)
        setSelection(initialText.length)
        setTextColor(palette.textPrimary)
        setHintTextColor(palette.textSecondary)
        textSize = 15f
        minimumHeight = dp(context, 48)
        setSingleLine(true)
        setPadding(dp(context, 14), dp(context, 10), dp(context, 14), dp(context, 10))
        contentDescription = hint
        background = FrostTheme.focusableInputDrawable(context, palette)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(context, 10) }
    }

    fun emptyCard(context: Context, palette: FrostPalette, message: String): LinearLayout =
        card(context, palette, fillColor = palette.surface, paddingDp = 24).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_info)
                imageTintList = ColorStateList.valueOf(palette.textSecondary)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                layoutParams = LinearLayout.LayoutParams(dp(context, 28), dp(context, 28)).apply {
                    bottomMargin = dp(context, 8)
                }
            })
            addView(bodyText(context, palette, message, color = palette.textSecondary, sizeSp = 15f).apply {
                gravity = Gravity.CENTER
            })
        }

    fun rowWrap(context: Context, gapDp: Int = 8): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(context, gapDp) }
    }

    fun spacer(context: Context, widthDp: Int = 0, heightDp: Int = 0): View = View(context).apply {
        setBackgroundColor(Color.TRANSPARENT)
        layoutParams = LinearLayout.LayoutParams(dp(context, widthDp), dp(context, heightDp))
    }

    fun stateColorList(enabledColor: Int, disabledColor: Int): ColorStateList = ColorStateList(
        arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
        intArrayOf(disabledColor, enabledColor)
    )
}

@SuppressLint("ViewConstructor") // Programmatic-only layout; gap parameters are supplied by its factory.
private class WrapLayout(
    context: Context,
    private val hGap: Int,
    private val vGap: Int
) : ViewGroup(context) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val maxWidth = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val hasBoundedWidth = widthMode != MeasureSpec.UNSPECIFIED && maxWidth > 0

        var lineWidth = 0
        var lineHeight = 0
        var totalHeight = paddingTop + paddingBottom
        var maxLineWidth = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue
            measureChild(child, widthMeasureSpec, heightMeasureSpec)
            val cw = child.measuredWidth
            val ch = child.measuredHeight

            val needed = if (lineWidth == 0) cw else lineWidth + hGap + cw
            if (hasBoundedWidth && needed > maxWidth && lineWidth > 0) {
                totalHeight += lineHeight + vGap
                maxLineWidth = maxOf(maxLineWidth, lineWidth)
                lineWidth = cw
                lineHeight = ch
            } else {
                lineWidth = needed
                lineHeight = maxOf(lineHeight, ch)
            }
        }
        if (lineHeight > 0) {
            totalHeight += lineHeight
            maxLineWidth = maxOf(maxLineWidth, lineWidth)
        }

        val resolvedWidth = if (widthMode == MeasureSpec.EXACTLY) {
            MeasureSpec.getSize(widthMeasureSpec)
        } else {
            resolveSize(maxLineWidth + paddingLeft + paddingRight, widthMeasureSpec)
        }
        val resolvedHeight = resolveSize(totalHeight, heightMeasureSpec)
        setMeasuredDimension(resolvedWidth, resolvedHeight)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val maxWidth = (r - l) - paddingLeft - paddingRight
        var x = paddingLeft
        var y = paddingTop
        var lineHeight = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue
            val cw = child.measuredWidth
            val ch = child.measuredHeight

            if (x > paddingLeft && x - paddingLeft + cw > maxWidth) {
                x = paddingLeft
                y += lineHeight + vGap
                lineHeight = 0
            }
            child.layout(x, y, x + cw, y + ch)
            x += cw + hGap
            lineHeight = maxOf(lineHeight, ch)
        }
    }
}
