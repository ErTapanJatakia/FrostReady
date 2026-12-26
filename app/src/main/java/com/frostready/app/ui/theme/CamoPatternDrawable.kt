package com.frostready.app.ui.theme

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * Subtle, tasteful geometric winter-textile background pattern for the 4 camouflage themes.
 * Keeps contrast gentle so foreground cards and text remain effortlessly legible.
 */
class CamoPatternDrawable(
    private val baseColor: Int,
    private val patchColorA: Int,
    private val patchColorB: Int,
    private val style: CanvasPatternStyle
) : Drawable() {

    private val paintBase = Paint().apply { color = baseColor }
    private val paintA = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = patchColorA }
    private val paintB = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = patchColorB }
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        canvas.drawRect(bounds, paintBase)
        if (w <= 0f || h <= 0f || style == CanvasPatternStyle.NONE) return

        val tile = 220f
        var row = 0
        var y = 0f
        while (y < h + tile) {
            var col = 0
            var x = 0f
            while (x < w + tile) {
                val shiftX = if (row % 2 == 1) tile * 0.45f else 0f
                when (style) {
                    CanvasPatternStyle.ARCTIC_DIGITAL_CAMO -> drawDigitalTile(canvas, x - shiftX, y, tile)
                    CanvasPatternStyle.SNOW_CAMO,
                    CanvasPatternStyle.WOODLAND_WINTER_CAMO,
                    CanvasPatternStyle.MILITARY_ARCTIC_CAMO -> drawOrganicTile(canvas, x - shiftX, y, tile, (row + col) % 2 == 0)
                    CanvasPatternStyle.NONE -> Unit
                }
                x += tile
                col++
            }
            y += tile
            row++
        }
    }

    private fun drawDigitalTile(canvas: Canvas, ox: Float, oy: Float, tile: Float) {
        val cell = tile / 6f
        canvas.drawRect(ox, oy + cell, ox + cell * 2f, oy + cell * 2f, paintA)
        canvas.drawRect(ox + cell, oy + cell * 2f, ox + cell * 3f, oy + cell * 3f, paintA)
        canvas.drawRect(ox + cell * 4f, oy, ox + cell * 6f, oy + cell, paintB)
        canvas.drawRect(ox + cell * 3f, oy + cell, ox + cell * 5f, oy + cell * 2f, paintB)
        canvas.drawRect(ox + cell * 2f, oy + cell * 4f, ox + cell * 5f, oy + cell * 5f, paintA)
        canvas.drawRect(ox + cell * 4f, oy + cell * 3f, ox + cell * 5f, oy + cell * 6f, paintB)
    }

    private fun drawOrganicTile(canvas: Canvas, ox: Float, oy: Float, tile: Float, flip: Boolean) {
        path.reset()
        if (flip) {
            path.moveTo(ox + tile * 0.1f, oy + tile * 0.25f)
            path.lineTo(ox + tile * 0.42f, oy + tile * 0.12f)
            path.lineTo(ox + tile * 0.62f, oy + tile * 0.36f)
            path.lineTo(ox + tile * 0.34f, oy + tile * 0.56f)
            path.lineTo(ox + tile * 0.08f, oy + tile * 0.48f)
        } else {
            path.moveTo(ox + tile * 0.15f, oy + tile * 0.20f)
            path.lineTo(ox + tile * 0.55f, oy + tile * 0.16f)
            path.lineTo(ox + tile * 0.48f, oy + tile * 0.44f)
            path.lineTo(ox + tile * 0.18f, oy + tile * 0.52f)
        }
        path.close()
        canvas.drawPath(path, paintA)

        path.reset()
        path.moveTo(ox + tile * 0.58f, oy + tile * 0.55f)
        path.lineTo(ox + tile * 0.90f, oy + tile * 0.48f)
        path.lineTo(ox + tile * 0.96f, oy + tile * 0.78f)
        path.lineTo(ox + tile * 0.72f, oy + tile * 0.92f)
        path.lineTo(ox + tile * 0.52f, oy + tile * 0.74f)
        path.close()
        canvas.drawPath(path, paintB)
    }

    override fun setAlpha(alpha: Int) {
        paintA.alpha = alpha
        paintB.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paintA.colorFilter = colorFilter
        paintB.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
