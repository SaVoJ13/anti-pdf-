package com.savoj.volumpdf.ui.reader

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

private const val STATE_SUPER = "super"
// Формат 2: точки в пікселях опорного розміру. Ключі формату 1 ("counts"/"xy", частки 0..1) свідомо інші:
// старий збережений стан просто не знаходиться й ігнорується.
private const val STATE_REF = "v2_ref"
private const val STATE_COUNTS = "v2_counts"
private const val STATE_XY = "v2_xy"
/** Межа для збереження стану (≈ 160 КБ у Bundle); довший розпис після завершення процесу не відновлюється. */
private const val MAX_SAVED_POINTS = 20_000

/**
 * Спеціалізоване полотно для створення підпису (рукописний розпис пальцем або стилусом).
 * Штрихи й геометрія — у [SignatureStrokes]: при зміні розміру поля (поворот екрана) підпис масштабується
 * однаково по обох осях і центрується, пропорції не змінюються. Bitmap генерується за поточним розміром.
 * Надає метод експорту [getTransparentSignatureBitmap] з прозорим фоном та авто-обрізкою країв.
 */
class SignaturePadView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val model = SignatureStrokes()
    /** Кеш контурів завершених штрихів у пікселях поточного розміру. */
    private val paths = mutableListOf<Path>()
    private var currentPath: Path? = null
    private var lastX = 0f
    private var lastY = 0f
    /** Остання точка поточного контуру в пікселях поля (для дописування без перебудови, Н-8 QA). */
    private var pathX = 0f
    private var pathY = 0f
    /** Де фактично закінчується [currentPath]; хвіст до [pathX], [pathY] малюється окремо (Н-9 QA). */
    private var tailX = 0f
    private var tailY = 0f

    /** Колір пера: ним показано й експортовано весь намальований підпис. */
    var strokeColor: Int = Color.BLACK
        set(value) { field = value; invalidate() }
    var strokeWidthPx: Float = 5f
    /** Повідомляє, чи поле порожнє (щоб сховати підказку, коли вже є підпис). */
    var onEmptyChanged: ((Boolean) -> Unit)? = null

    private val paint = Paint().apply {
        isAntiAlias = true
        isDither = true
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    /** Контур штриха з точок поля (x, y підряд). */
    private fun buildPath(xy: FloatArray): Path {
        val path = Path()
        if (xy.size < 2) return path
        var lx = xy[0]
        var ly = xy[1]
        path.moveTo(lx, ly)
        var i = 2
        while (i + 1 < xy.size) {
            val x = xy[i]
            val y = xy[i + 1]
            path.quadTo(lx, ly, (lx + x) / 2f, (ly + y) / 2f)
            lx = x
            ly = y
            i += 2
        }
        path.lineTo(lx, ly)
        return path
    }

    private fun rebuildPaths() {
        paths.clear()
        for (i in 0 until model.strokeCount) paths.add(buildPath(model.toView(model.stroke(i), width, height)))
        rebuildCurrent()
    }

    private fun rebuildCurrent() {
        val xy = model.currentStroke()
        if (xy == null || xy.size < 2) {
            currentPath = null
            return
        }
        val view = model.toView(xy, width, height)
        // Без завершального lineTo: контур дописується далі в ACTION_MOVE.
        val path = Path()
        var lx = view[0]
        var ly = view[1]
        path.moveTo(lx, ly)
        var i = 2
        while (i + 1 < view.size) {
            path.quadTo(lx, ly, (lx + view[i]) / 2f, (ly + view[i + 1]) / 2f)
            lx = view[i]
            ly = view[i + 1]
            i += 2
        }
        pathX = lx
        pathY = ly
        val n = view.size
        tailX = if (n >= 4) (view[n - 4] + lx) / 2f else lx
        tailY = if (n >= 4) (view[n - 3] + ly) / 2f else ly
        currentPath = path
    }

    /** Дописує в поточний контур останню додану точку (O(1) на рух пальця). */
    private fun appendLastToCurrent() {
        val p = currentPath ?: return rebuildCurrent()
        val last = model.currentLast() ?: return
        val f = model.fitFor(width, height)
        val x = f.x(last[0])
        val y = f.y(last[1])
        tailX = (pathX + x) / 2f
        tailY = (pathY + y) / 2f
        p.quadTo(pathX, pathY, tailX, tailY)
        pathX = x
        pathY = y
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        model.onResize(w, h)
        rebuildPaths()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        paint.color = strokeColor
        paint.strokeWidth = strokeWidthPx
        for (p in paths) canvas.drawPath(p, paint)
        currentPath?.let {
            if (!it.isEmpty) canvas.drawPath(it, paint)
            // Хвіст до пальця (як завершальний lineTo у buildPath); при одній точці — крапка (круглий кінець).
            canvas.drawLine(tailX, tailY, pathX, pathY, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        parent?.requestDisallowInterceptTouchEvent(true)

        val x = event.x
        val y = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val rebase = model.refWidth != width || model.refHeight != height
                if (!model.beginStroke(x, y, width, height)) return true
                // Поле іншого розміру, ніж там, де малювали: усе намальоване переведено в цей розмір.
                if (rebase) rebuildPaths() else rebuildCurrent()
                onEmptyChanged?.invoke(false)
                lastX = x
                lastY = y
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!model.hasCurrent) return true
                val dx = abs(x - lastX)
                val dy = abs(y - lastY)
                if (dx >= 2f || dy >= 2f) {
                    if (model.addPoint(x, y, width, height)) appendLastToCurrent()
                    lastX = x
                    lastY = y
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!model.hasCurrent) return true
                model.addPoint(x, y, width, height)
                model.endStroke()
                currentPath = null
                paths.add(buildPath(model.toView(model.stroke(model.strokeCount - 1), width, height)))
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                model.cancelStroke()
                currentPath = null
                onEmptyChanged?.invoke(model.isEmpty())
                invalidate()
                return true
            }
        }

        return super.onTouchEvent(event)
    }

    fun isEmpty(): Boolean = model.isEmpty()

    /** Намальоване переживає завершення процесу (поворот і так не перестворює вікно). */
    override fun onSaveInstanceState(): Parcelable {
        val state = Bundle()
        state.putParcelable(STATE_SUPER, super.onSaveInstanceState())
        model.toState(MAX_SAVED_POINTS)?.let { s ->
            state.putIntArray(STATE_REF, intArrayOf(s.refWidth, s.refHeight))
            state.putIntArray(STATE_COUNTS, s.counts)
            state.putFloatArray(STATE_XY, s.xy)
        }
        return state
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is Bundle) {
            super.onRestoreInstanceState(state)
            return
        }
        @Suppress("DEPRECATION")
        super.onRestoreInstanceState(state.getParcelable(STATE_SUPER))
        val ref = state.getIntArray(STATE_REF) ?: return
        val counts = state.getIntArray(STATE_COUNTS) ?: return
        val xy = state.getFloatArray(STATE_XY) ?: return
        if (ref.size != 2) return
        if (!model.restore(SignatureStrokes.State(ref[0], ref[1], counts, xy))) return
        if (width > 0 && height > 0) rebuildPaths()
        invalidate()
        onEmptyChanged?.invoke(model.isEmpty())
    }

    fun clear() {
        model.clear()
        model.onResize(width, height)
        paths.clear()
        currentPath = null
        invalidate()
        onEmptyChanged?.invoke(true)
    }

    /**
     * Створює чистий Bitmap підпису на прозорому фоні (ARGB_8888)
     * із автоматичною обрізкою порожніх полів довкола штрихів. Розмір — поточний розмір полотна.
     */
    fun getTransparentSignatureBitmap(paddingPx: Int = 20): Bitmap? {
        if (model.strokeCount == 0 || width <= 0 || height <= 0) return null

        val fullBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(fullBitmap)

        val renderPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            color = strokeColor
            strokeWidth = strokeWidthPx
        }

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE

        for (i in 0 until model.strokeCount) {
            val xy = model.toView(model.stroke(i), width, height)
            canvas.drawPath(buildPath(xy), renderPaint)
            var k = 0
            while (k + 1 < xy.size) {
                val px = xy[k]
                val py = xy[k + 1]
                if (px < minX) minX = px
                if (px > maxX) maxX = px
                if (py < minY) minY = py
                if (py > maxY) maxY = py
                k += 2
            }
        }

        if (minX > maxX || minY > maxY) {
            return fullBitmap
        }

        val cropLeft = maxOf(0, (minX - paddingPx - strokeWidthPx).toInt())
        val cropTop = maxOf(0, (minY - paddingPx - strokeWidthPx).toInt())
        val cropRight = minOf(width, (maxX + paddingPx + strokeWidthPx).toInt())
        val cropBottom = minOf(height, (maxY + paddingPx + strokeWidthPx).toInt())

        val cropWidth = maxOf(1, cropRight - cropLeft)
        val cropHeight = maxOf(1, cropBottom - cropTop)

        val croppedBitmap = Bitmap.createBitmap(fullBitmap, cropLeft, cropTop, cropWidth, cropHeight)
        if (croppedBitmap != fullBitmap) {
            fullBitmap.recycle()
        }
        return croppedBitmap
    }
}
