package com.frostready.app.ui.components

import android.annotation.SuppressLint

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.FrostTheme

/**
 * Crisp circular readiness gauge drawn natively with theme-aware WCAG colors.
 */
@SuppressLint("ViewConstructor") // Programmatic-only chart; palette and value are required constructor inputs.
class ReadinessRingView(
    context: Context,
    private val palette: FrostPalette,
    private val percent: Int,
    private val hasActiveData: Boolean = true
) : View(context) {

    private val clamped = percent.coerceIn(0, 100)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = FrostTheme.dp(context, 10).toFloat()
        strokeCap = Paint.Cap.ROUND
        color = if (palette.isHighContrast) palette.divider else palette.chartTrack
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = FrostTheme.dp(context, 10).toFloat()
        strokeCap = Paint.Cap.ROUND
        color = when {
            clamped >= 80 -> palette.success
            clamped >= 40 -> palette.chartFill
            else -> palette.warning
        }
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        color = palette.textPrimary
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            24f,
            context.resources.displayMetrics
        )
    }
    private val arcRect = RectF()

    init {
        val size = FrostTheme.dp(context, 108)
        minimumWidth = size
        minimumHeight = size
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        val levelLabel = com.frostready.app.ui.ResourceLabels.readinessLevel(context, clamped, hasActiveData)
        contentDescription = context.getString(
            com.frostready.app.R.string.a11y_readiness_chart_full,
            clamped,
            levelLabel
        )
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = FrostTheme.dp(context, 108)
        setMeasuredDimension(
            resolveSize(size, widthMeasureSpec),
            resolveSize(size, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val stroke = trackPaint.strokeWidth
        val half = stroke / 2f + FrostTheme.dp(context, 4)
        val side = minOf(width, height).toFloat()
        val left = (width - side) / 2f + half
        val top = (height - side) / 2f + half
        val right = left + side - half * 2f
        val bottom = top + side - half * 2f
        arcRect.set(left, top, right, bottom)
        canvas.drawArc(arcRect, -90f, 360f, false, trackPaint)
        val sweep = 360f * (clamped / 100f)
        if (sweep > 0f) {
            canvas.drawArc(arcRect, -90f, sweep, false, progressPaint)
        }
        val text = "$clamped%"
        val textY = (height / 2f) - ((labelPaint.descent() + labelPaint.ascent()) / 2f)
        canvas.drawText(text, width / 2f, textY, labelPaint)
    }
}
