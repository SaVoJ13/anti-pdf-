package com.savoj.volumpdf.ui.reader

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * OD-2 (макет 06): явний індикатор стилю «• 14 pt» прямо на активній кнопці панелі, під іконкою — без 9-ї кнопки.
 * Розміри в dp навмисно (не sp): кнопка завширшки 45 dp на 360 dp, системний шрифт 200 % сюди не вміщується;
 * ті самі колір і розмір озвучує TalkBack і показує картка параметрів звичайним масштабованим текстом.
 */
class ToolStyleDrawable(
    private val colorArgb: Int?,
    private val label: String?,
    textColor: Int,
    private val density: Float
) : Drawable() {
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        textSize = 10f * density
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        style = Paint.Style.STROKE
        strokeWidth = density
    }

    override fun draw(canvas: Canvas) {
        val radius = 3.5f * density
        val gap = 3f * density
        val textWidth = label?.let { text.measureText(it) } ?: 0f
        val dotWidth = if (colorArgb != null) radius * 2 else 0f
        val width = dotWidth + textWidth + if (colorArgb != null && label != null) gap else 0f
        var x = bounds.exactCenterX() - width / 2f
        val baseline = bounds.bottom - 8f * density
        if (colorArgb != null) {
            dot.color = colorArgb or 0xFF000000.toInt()
            val cy = baseline - radius
            canvas.drawCircle(x + radius, cy, radius, dot)
            canvas.drawCircle(x + radius, cy, radius, ring) // чорна крапка видима на графіті
            x += dotWidth + gap
        }
        label?.let { canvas.drawText(it, x, baseline, text) }
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
