package com.savoj.volumpdf.ui.reader

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.savoj.volumpdf.R
import com.savoj.volumpdf.core.pdf.MarkupLayout

/**
 * Малює незбережені ✓/✗, текст, штрихи й підписи над PdfView (положення — щокадру з моста) і, у режимі
 * редагування, виділяє та переносить їх. Дотик перехоплюється ЛИШЕ коли DOWN потрапив на доданий об'єкт
 * (✓/✗/підпис/текст — межі + 24 dp, штрих — відстань до ламаної ≤ 24 dp); інакше [onTouchEvent] повертає false,
 * і жест іде у PdfView (скрол, зум, подвійний тап, тап для нового об'єкта). Другий палець під час перетягування
 * ігнорується. Коли активний інструмент «Малювати» ([drawingEnabled]), оверлей забирає кожен дотик (один палець
 * чи S Pen = один штрих); прокрутку й зум тоді дає інструмент «Рука».
 */
class MarkupOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    interface EditListener {
        /** Тап по об'єкту (без перетягування). */
        fun onItemTapped(id: String)

        /** Перетягування завершено: нова опорна точка в pt (ще без кламп сторінки — їх робить редактор). */
        fun onItemMoved(id: String, x: Float, y: Float)

        /** Перенесення об'єкта на іншу сторінку. */
        fun onItemMoved(id: String, pageIndex: Int, x: Float, y: Float) {
            onItemMoved(id, x, y)
        }

        /** Перенесення об'єкта нижче за існуючий документ (викликає додавання нової сторінки). */
        fun onItemMovedBelowDocument(id: String, x: Float, y: Float) {}

        /** Зміна розміру об'єкта (зображення чи підпису) у pt. */
        fun onItemSizeChanged(id: String, newSizePt: Float) {}

        /** Зміна розміру та положення об'єкта (наприклад, при масштабуванні щипком двома пальцями). */
        fun onItemSizeAndPositionChanged(id: String, newSizePt: Float, x: Float, y: Float) {
            onItemSizeChanged(id, newSizePt)
            onItemMoved(id, x, y)
        }

        /** Зворотне повернення об'єкта в початкову позицію при відпусканні за межами дозволеної області сторінки. */
        fun onItemDragSnappedBack(id: String) {}

        /**
         * Завершено штрих (від дотику до відпускання). [xy] — точки в просторі сторінки [pageIndex] (сторінка
         * першої точки), pt, плоский масив пар; відсікання надлишку й перевірку «на сторінці» робить виклик.
         */
        fun onInkDrawn(pageIndex: Int, xy: FloatArray)

        /** Зміна тексту або розміру вікна з текстом (ресайз маркерів). */
        fun onItemTextChanged(id: String, newText: String, rawText: String? = null)

        /** D6: гумка стерла штрихи [ids] за один жест (від дотику до відпускання). Лише штрихи ([PlaceTool.INK]). */
        fun onInkErased(ids: Set<String>) {}
    }

    var bridge: PdfViewerBridge? = null
        set(value) {
            field?.removeViewportListener(viewportListener)
            field = value
            if (isAttachedToWindow) value?.addViewportListener(viewportListener)
            invalidate()
        }

    var items: List<PendingMarkup> = emptyList()
        set(value) {
            field = value
            // Гумка: після жесту стан редактора вже без стертих штрихів — сховані id більше не потрібні.
            if (erasePointerId < 0 && erasedLive.isNotEmpty()) erasedLive.clear()
            invalidate()
        }

    var selectedId: String? = null
        set(value) {
            field = value
            invalidate()
        }

    /** true — режим «Поставити»: об'єкти можна виділяти й переносити. */
    var editingEnabled: Boolean = false
        set(value) {
            field = value
            if (!value) {
                cancelGesture()
                cancelStroke()
                cancelErase()
            }
        }

    /** true — інструмент «Малювати»: кожен дотик малює штрих. */
    var drawingEnabled: Boolean = false
        set(value) {
            if (field && !value) cancelStroke()
            field = value
            invalidate()
        }

    /**
     * D6: інструмент «Гумка» — кожен дотик і протягування стирає штрихи під пальцем (цілком). Інші об'єкти не чіпає,
     * не виділяє й не рухає; документ не прокручується одним пальцем (як і при малюванні).
     */
    var erasingEnabled: Boolean = false
        set(value) {
            if (field && !value) cancelErase()
            field = value
            invalidate()
        }

    /** Колір (ARGB) і товщина (pt) штриха, що малюється зараз. */
    var inkColor: Int = 0xFFD32F2F.toInt()
    var inkWidthPt: Float = PlaceMarkupLogic.DEFAULT_INK_WIDTH_PT

    /** Картинки підписів за id об'єкта. */
    var signatureBitmaps: ((String) -> Bitmap?)? = null

    /** Постачальник загальної кількості сторінок у документі для перенесення об'єктів. */
    var pageCountProvider: (() -> Int)? = null

    var editListener: EditListener? = null

    /** Рамка виділеного об'єкта в пікселях цього в'ю (щокадру); [busy] — іде перетягування/зміна розміру/щипок. */
    fun interface SelectionFrameListener {
        fun onFrame(has: Boolean, left: Float, top: Float, right: Float, bottom: Float, busy: Boolean)
    }

    var selectionFrameListener: SelectionFrameListener? = null

    private val viewportListener: (Viewport) -> Unit = { invalidate() }

    private val density = resources.displayMetrics.density
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // D2: у PDF ширина рядка = сума горизонтальних просувів шрифту при розмірі в pt без кернінгу й
    // без округлення; тому лінійний текст, субпіксельне позиціонування та вимкнений кернінг.
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG).apply {
        style = Paint.Style.FILL
        typeface = loadTypeface()
        isLinearText = true
        isSubpixelText = true
        fontFeatureSettings = "'kern' 0, 'liga' 0"
    }

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = FRAME_COLOR
        pathEffect = DashPathEffect(floatArrayOf(8f * density, 5f * density), 0f)
    }
    private val frameHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f * density
        color = 0xCCFFFFFF.toInt()
    }
    private val path = Path()
    private val rectF = RectF()
    private val rectHandle = RectF()

    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val handleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = FRAME_COLOR
    }
    private val handleGripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * density
        strokeCap = Paint.Cap.ROUND
        color = FRAME_COLOR
    }
    private val handleHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x263949AB.toInt()
    }

    private val belowPagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = FRAME_COLOR
        pathEffect = DashPathEffect(floatArrayOf(8f * density, 6f * density), 0f)
    }
    private val belowPageFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x1A3949AB.toInt()
    }
    private val belowPageTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = FRAME_COLOR
        textSize = 14f * density
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    /** Стан ресайзу вікна тексту або зображення/підпису за маркери. */
    private var isResizing = false
    private var isScalingTextSize = false
    private var resizeCornerDirX = 1f
    private var resizeCornerDirY = 1f
    private var resizeStartSizePt = 14f
    private var resizeStartSpanPx = 100f
    private var resizeId: String? = null
    private var startWidthPt = 0f
    private var originalText = ""
    private var dragText: String? = null
    private var dragSizePt: Float? = null

    /** Стан масштабування щипком двома пальцями. */
    private var isPinching = false
    private var pinchStartDist = 0f
    private var pinchStartSizePt = 0f
    private var pinchStartX = 0f
    private var pinchStartY = 0f
    private var pinchAspect = 0f

    /** Прапорець перетягування за межі сторінки (для захисту від крашу та візуальної індикації меж). */
    private var isOutsideAllowedBounds = false
    private var canFitOnTargetPage = true
    private var startPageIndex = 0

    private val pageSafeGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = 0x663949AB.toInt()
        pathEffect = DashPathEffect(floatArrayOf(10f * density, 6f * density), 0f)
    }
    private val pageOutsideGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        color = 0x99E53935.toInt()
        pathEffect = DashPathEffect(floatArrayOf(8f * density, 5f * density), 0f)
    }
    private val safeBoundsRectF = RectF()

    private fun loadTypeface(): Typeface = try {
        Typeface.createFromAsset(context.assets, MarkupLayout.FONT_ASSET_PATH)
    } catch (_: Exception) {
        Typeface.DEFAULT
    }

    // --- положення об'єктів у пікселях цього в'ю --------------------------------------------------

    /** Нове положення під час перетягування (pt); null — не перетягуємо. */
    private var dragId: String? = null
    private var dragPageIndex: Int? = null
    private var dragX = 0f
    private var dragY = 0f
    private var isDragBelowDocument = false

    /** Опорна точка об'єкта в пікселях цього в'ю з урахуванням перетягування; null — сторінка ще не розкладена. */
    private fun originPx(item: PendingMarkup, offset: IntArray): Pair<Float, Float>? {
        val b = bridge ?: return null
        val useDrag = (item.id == dragId && moved) || (isPinching && item.id == (dragId ?: selectedId))
        val pIndex = if (useDrag && dragPageIndex != null) dragPageIndex!! else item.pageIndex
        val x = if (useDrag) dragX else item.x
        val y = if (useDrag) dragY else item.y
        val p = b.pageToView(PageViewPoint(pIndex, x, y)) ?: return null
        return Pair(p.x + offset[0], p.y + offset[1])
    }

    /** Ширина рядка в пікселях — тим самим Paint і розміром, що й малювання. */
    private fun lineWidthPx(sizePt: Float, zoom: Float): (String) -> Float {
        textPaint.textSize = MarkupOverlayMath.ptToPx(sizePt, zoom)
        return { line -> textPaint.measureText(line) }
    }

    /** Межі всіх об'єктів у пікселях: одне джерело для рамки виділення й зони дотику (штрих — ще й ламана). */
    private fun targetsNow(): List<HitTarget> {
        val b = bridge ?: return emptyList()
        val offset = b.offsetTo(this) ?: return emptyList()
        val zoom = b.zoom
        val out = ArrayList<HitTarget>(items.size)
        for (item in items) {
            val o = originPx(item, offset) ?: continue
            val rect = PlaceBounds.boundsPx(item, o.first, o.second, zoom, lineWidthPx(item.sizePt, zoom))
            if (item.tool == PlaceTool.INK) {
                out += HitTarget(
                    item.id, rect, PlaceBounds.inkPointsPx(item, o.first, o.second, zoom), item.sizePt * zoom / 2f
                )
            } else {
                out += HitTarget(item.id, rect)
            }
        }
        return out
    }

    // --- дотик ------------------------------------------------------------------------------------

    private var gestureActive = false
    private var activePointerId = -1
    private var moved = false
    private var downX = 0f
    private var downY = 0f
    private var startX = 0f
    private var startY = 0f
    private var startZoom = 1f

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!editingEnabled) return false
        if (erasingEnabled) return onEraseTouch(event)
        if (drawingEnabled) return onDrawTouch(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // Перевірка натискання на маркери зміни ширини або масштабування кеглю для виділеного тексту
                val sel = selectedId?.let { id -> items.firstOrNull { it.id == id } }
                if (sel != null && sel.tool == PlaceTool.TEXT) {
                    val b = bridge
                    val zoom = b?.zoom?.takeIf { it > 0f } ?: 1f
                    val offset = b?.offsetTo(this)
                    if (offset != null) {
                        val o = originPx(sel, offset)
                        if (o != null) {
                            val r = PlaceBounds.boundsPx(sel, o.first, o.second, zoom, lineWidthPx(sel.sizePt, zoom))
                            val pad = 4f * density
                            val hx = r.right + pad
                            val hy = (r.top + r.bottom) / 2f
                            val brX = r.right + pad; val brY = r.bottom + pad
                            val blX = r.left - pad; val blY = r.bottom + pad
                            val trX = r.right + pad; val trY = r.top - pad
                            val slop = 28f * density
                            val distRight = Math.hypot((event.x - hx).toDouble(), (event.y - hy).toDouble()).toFloat()
                            val distBR = Math.hypot((event.x - brX).toDouble(), (event.y - brY).toDouble()).toFloat()
                            val distBL = Math.hypot((event.x - blX).toDouble(), (event.y - blY).toDouble()).toFloat()
                            val distTR = Math.hypot((event.x - trX).toDouble(), (event.y - trY).toDouble()).toFloat()
                            val hitRight = distRight <= slop
                            val hitBR = distBR <= slop
                            val hitBL = distBL <= slop
                            val hitTR = distTR <= slop
                            if (hitRight || hitBR || hitBL || hitTR) {
                                gestureActive = true
                                isResizing = true
                                resizeId = sel.id
                                activePointerId = event.getPointerId(0)
                                downX = event.x
                                downY = event.y
                                startZoom = zoom
                                startWidthPt = (r.right - r.left).coerceAtLeast(16f * density) / zoom
                                originalText = sel.rawText ?: PlaceMarkupLogic.unwrapText(sel.text)
                                val minCornerDist = minOf(distBR, distBL, distTR)
                                val hasMultipleWords = originalText.trim().contains(' ')
                                isScalingTextSize = (hitBR || hitBL || hitTR) && (minCornerDist <= distRight + 6f * density || !hasMultipleWords) || !hasMultipleWords
                                resizeCornerDirX = if (hitBL && distBL < distBR && distBL < distTR) -1f else 1f
                                resizeCornerDirY = if (hitTR && distTR < distBR && distTR < distBL) -1f else 1f
                                resizeStartSizePt = sel.sizePt
                                resizeStartSpanPx = (r.right - r.left).coerceAtLeast(48f * density)
                                dragText = sel.text
                                dragSizePt = sel.sizePt
                                parent?.requestDisallowInterceptTouchEvent(true)
                                return true
                            }
                        }
                    }
                }
                // Перевірка натискання на маркери розміру для зображення або підпису
                if (sel != null && (sel.tool == PlaceTool.IMAGE || sel.tool == PlaceTool.SIGNATURE)) {
                    val b = bridge
                    val zoom = b?.zoom?.takeIf { it > 0f } ?: 1f
                    val offset = b?.offsetTo(this)
                    if (offset != null) {
                        val o = originPx(sel, offset)
                        if (o != null) {
                            val r = PlaceBounds.boundsPx(sel, o.first, o.second, zoom, lineWidthPx(sel.sizePt, zoom))
                            val pad = 6f * density
                            val brX = r.right + pad
                            val brY = r.bottom + pad
                            val blX = r.left - pad
                            val blY = r.bottom + pad
                            val trX = r.right + pad
                            val trY = r.top - pad
                            val slop = 28f * density
                            val hitBR = Math.hypot((event.x - brX).toDouble(), (event.y - brY).toDouble()) <= slop
                            val hitBL = Math.hypot((event.x - blX).toDouble(), (event.y - blY).toDouble()) <= slop
                            val hitTR = Math.hypot((event.x - trX).toDouble(), (event.y - trY).toDouble()) <= slop
                            if (hitBR || hitBL || hitTR) {
                                gestureActive = true
                                isResizing = true
                                resizeId = sel.id
                                activePointerId = event.getPointerId(0)
                                downX = event.x
                                downY = event.y
                                startZoom = zoom
                                startWidthPt = sel.sizePt
                                dragSizePt = sel.sizePt
                                parent?.requestDisallowInterceptTouchEvent(true)
                                return true
                            }
                        }
                    }
                }

                val id = PlaceHitTest.hit(targetsNow(), event.x, event.y, PlaceHitTest.SLOP_DP * density)
                    ?: return false // повз об'єкти: жест іде у PdfView
                val item = items.firstOrNull { it.id == id } ?: return false
                gestureActive = true
                activePointerId = event.getPointerId(0)
                moved = false
                downX = event.x
                downY = event.y
                startX = item.x
                startY = item.y
                startPageIndex = item.pageIndex
                startZoom = bridge?.zoom?.takeIf { it > 0f } ?: 1f
                dragId = id
                dragPageIndex = item.pageIndex
                isDragBelowDocument = false
                isOutsideAllowedBounds = false
                canFitOnTargetPage = true
                dragX = item.x
                dragY = item.y
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!gestureActive) return false
                val idx = event.findPointerIndex(activePointerId)
                if (idx < 0) return true
                if (isPinching && event.pointerCount >= 2) {
                    val targetId = dragId ?: selectedId
                    val sel = targetId?.let { id -> items.firstOrNull { it.id == id } }
                    if (sel != null) {
                        val p0X = event.getX(0); val p0Y = event.getY(0)
                        val p1X = event.getX(1); val p1Y = event.getY(1)
                        val currentDist = Math.hypot((p1X - p0X).toDouble(), (p1Y - p0Y).toDouble()).toFloat()
                        if (pinchStartDist > 10f) {
                            val scale = currentDist / pinchStartDist
                            val targetSizePt = pinchStartSizePt * scale
                            val page = bridge?.pageSizePt(dragPageIndex ?: sel.pageIndex)
                            val minS = PlaceMarkupLogic.sizeMin(sel.tool)
                            val maxS = PlaceMarkupLogic.sizeMax(sel.tool)
                            if (sel.tool == PlaceTool.TEXT) {
                                val clampedSize = PlaceBarLogic.scaleTextSizeByBoxRatio(
                                    pinchStartSizePt, 100f, 100f * scale, minS, maxS
                                )
                                val resized = sel.copy(sizePt = clampedSize)
                                val (newX, newY) = PlaceMarkupLogic.clampedAnchor(resized, pinchStartX, pinchStartY, page)
                                dragSizePt = clampedSize
                                dragX = newX
                                dragY = newY
                                invalidate()
                            } else {
                                val maxW = if (page != null) page.widthPt else maxS
                                val maxH = if (page != null && sel.aspect > 0f) page.heightPt / sel.aspect else maxS
                                val clampedSize = targetSizePt.coerceIn(minS, minOf(maxS, maxW, maxH))

                                val cx = pinchStartX + pinchStartSizePt / 2f
                                val cy = pinchStartY + (pinchStartSizePt * sel.aspect) / 2f
                                val maxX = if (page != null) (page.widthPt - clampedSize).coerceAtLeast(0f) else 1000f
                                val maxY = if (page != null) (page.heightPt - clampedSize * sel.aspect).coerceAtLeast(0f) else 1000f
                                val newX = (cx - clampedSize / 2f).coerceIn(0f, maxX)
                                val newY = (cy - (clampedSize * sel.aspect) / 2f).coerceIn(0f, maxY)

                                dragSizePt = clampedSize
                                dragX = newX
                                dragY = newY
                                invalidate()
                            }
                        }
                    }
                    return true
                }
                if (isResizing) {
                    val sel = items.firstOrNull { it.id == resizeId }
                    if (sel != null) {
                        if (sel.tool == PlaceTool.IMAGE || sel.tool == PlaceTool.SIGNATURE) {
                            val dxPx = event.getX(idx) - downX
                            val dxPt = dxPx / startZoom
                            val page = bridge?.pageSizePt(sel.pageIndex)
                            val minWidthPt = PlaceMarkupLogic.sizeMin(sel.tool)
                            val maxWidthFromX = if (page != null) (page.widthPt - sel.x).coerceAtLeast(minWidthPt) else 1000f
                            val maxWidthFromY = if (page != null && sel.aspect > 0f) {
                                ((page.heightPt - sel.y) / sel.aspect).coerceAtLeast(minWidthPt)
                            } else 1000f
                            val maxAllowedWidthPt = minOf(maxWidthFromX, maxWidthFromY, PlaceMarkupLogic.sizeMax(sel.tool))
                            val targetWidthPt = (startWidthPt + dxPt).coerceIn(minWidthPt, maxAllowedWidthPt)
                            dragSizePt = targetWidthPt
                            invalidate()
                            return true
                        }
                        if (isScalingTextSize) {
                            val dxPx = (event.getX(idx) - downX) * resizeCornerDirX
                            val dyPx = (event.getY(idx) - downY) * resizeCornerDirY
                            val currentSpanPx = (resizeStartSpanPx + dxPx + dyPx * 0.75f).coerceAtLeast(16f)
                            val newSizePt = PlaceBarLogic.scaleTextSizeByBoxRatio(
                                resizeStartSizePt,
                                resizeStartSpanPx,
                                currentSpanPx,
                                PlaceMarkupLogic.sizeMin(PlaceTool.TEXT),
                                PlaceMarkupLogic.sizeMax(PlaceTool.TEXT)
                            )
                            val page = bridge?.pageSizePt(sel.pageIndex)
                            val maxWidthPt = if (page != null) {
                                (page.widthPt - PlaceMarkupLogic.PAGE_EDGE_MARGIN_PT - sel.x).coerceAtLeast(PlaceMarkupLogic.MIN_TEXT_LINE_WIDTH_PT)
                            } else 2000f
                            val measure: (String) -> Float = { str ->
                                textPaint.textSize = MarkupOverlayMath.ptToPx(newSizePt, startZoom)
                                textPaint.measureText(str) / startZoom
                            }
                            dragSizePt = newSizePt
                            dragText = PlaceMarkupLogic.wrapTextToWidth(originalText, maxWidthPt, newSizePt, measure)
                            invalidate()
                            return true
                        }
                        val dxPx = event.getX(idx) - downX
                        val dxPt = dxPx / startZoom
                        val page = bridge?.pageSizePt(sel.pageIndex)
                        val minWidthPt = PlaceMarkupLogic.MIN_TEXT_LINE_WIDTH_PT
                        val maxWidthPt = if (page != null) {
                            (page.widthPt - PlaceMarkupLogic.PAGE_EDGE_MARGIN_PT - sel.x).coerceAtLeast(minWidthPt)
                        } else {
                            2000f
                        }
                        val targetWidthPt = (startWidthPt + dxPt).coerceIn(minWidthPt, maxWidthPt)
                        val measure: (String) -> Float = { str ->
                            textPaint.textSize = MarkupOverlayMath.ptToPx(sel.sizePt, startZoom)
                            textPaint.measureText(str) / startZoom
                        }
                        val newWrapped = PlaceMarkupLogic.wrapTextToWidth(
                            originalText, targetWidthPt, sel.sizePt, measure
                        )
                        dragText = newWrapped
                        invalidate()
                    }
                    return true
                }
                if (dragId == null) return true // другий палець або кінець жесту: ігноруємо
                val dx = event.getX(idx) - downX
                val dy = event.getY(idx) - downY
                if (!moved && Math.hypot(dx.toDouble(), dy.toDouble()) > touchSlop) moved = true
                if (moved) {
                    val item = items.firstOrNull { it.id == dragId }
                    if (item != null) {
                        val b = bridge
                        val offset = b?.offsetTo(this)
                        val touchX = event.getX(idx)
                        val touchY = event.getY(idx)
                        val pdfX = touchX - (offset?.get(0) ?: 0)
                        val pdfY = touchY - (offset?.get(1) ?: 0)
                        val totalPages = pageCountProvider?.invoke() ?: 0

                        var below = false
                        if (totalPages > 0 && b != null) {
                            val lastIdx = totalPages - 1
                            val lastOrigin = b.pageToView(PageViewPoint(lastIdx, 0f, 0f))
                            val lastSize = b.pageSizePt(lastIdx)
                            if (lastOrigin != null && lastSize != null) {
                                val lastBottomPx = lastOrigin.y + (offset?.get(1) ?: 0) + lastSize.heightPt * b.zoom
                                if (touchY > lastBottomPx + 15f * density) {
                                    below = true
                                }
                            }
                        }
                        isDragBelowDocument = below

                        if (below) {
                            dragPageIndex = totalPages
                            dragX = 36f
                            dragY = 40f
                            isOutsideAllowedBounds = false
                            canFitOnTargetPage = true
                        } else if (item.tool == PlaceTool.IMAGE || item.tool == PlaceTool.SIGNATURE || item.tool == PlaceTool.TEXT) {
                            val activeSize = dragSizePt ?: item.sizePt
                            val activeItem = item.copy(sizePt = activeSize)
                            val zoomNow = b?.zoom?.takeIf { it > 0f } ?: startZoom
                            val measureTextPt: ((String) -> Float)? = if (activeItem.tool == PlaceTool.TEXT) {
                                { str ->
                                    textPaint.textSize = MarkupOverlayMath.ptToPx(activeItem.sizePt, zoomNow)
                                    textPaint.measureText(str) / zoomNow
                                }
                            } else {
                                null
                            }
                            val (itemW, itemH) = if (activeItem.tool == PlaceTool.TEXT) {
                                PlaceMarkupLogic.textBlockSizePt(activeItem, measureTextPt)
                            } else {
                                Pair(activeItem.sizePt, activeItem.sizePt * activeItem.aspect)
                            }
                            val startOriginView = b?.pageToView(PageViewPoint(startPageIndex, startX, startY))
                            if (b != null && startOriginView != null) {
                                val candViewX = startOriginView.x + dx
                                val candViewY = startOriginView.y + dy
                                val centerViewX = candViewX + (itemW * zoomNow) / 2f
                                val centerViewY = candViewY + (itemH * zoomNow) / 2f
                                val hitPage = try {
                                    b.viewToPage(centerViewX, centerViewY)
                                } catch (_: Throwable) {
                                    null
                                }
                                val targetIdx = if (hitPage != null && hitPage.pageIndex in 0 until totalPages) {
                                    hitPage.pageIndex
                                } else {
                                    (dragPageIndex ?: startPageIndex).coerceIn(0, (totalPages - 1).coerceAtLeast(0))
                                }
                                dragPageIndex = targetIdx
                                val rawPagePt = b.viewToPageSpace(targetIdx, candViewX, candViewY)
                                val targetPageSize = b.pageSizePt(targetIdx)
                                if (rawPagePt != null) {
                                    val placed = PlaceMarkupLogic.resolveDragPlacement(
                                        activeItem.copy(pageIndex = targetIdx),
                                        rawPagePt.x,
                                        rawPagePt.y,
                                        targetPageSize,
                                        measureTextPt
                                    )
                                    dragX = placed.x
                                    dragY = placed.y
                                    isOutsideAllowedBounds = placed.isOutsideBounds
                                    canFitOnTargetPage = placed.canFitOnPage
                                } else {
                                    isOutsideAllowedBounds = true
                                    canFitOnTargetPage = false
                                }
                            } else {
                                val fallbackIdx = dragPageIndex ?: item.pageIndex
                                val targetPageSize = b?.pageSizePt(fallbackIdx)
                                val placed = PlaceMarkupLogic.resolveDragPlacement(
                                    activeItem.copy(pageIndex = fallbackIdx),
                                    startX + dx / zoomNow,
                                    startY + dy / zoomNow,
                                    targetPageSize,
                                    measureTextPt
                                )
                                dragX = placed.x
                                dragY = placed.y
                                isOutsideAllowedBounds = placed.isOutsideBounds
                                canFitOnTargetPage = placed.canFitOnPage
                            }
                        } else {
                            val targetPoint = try {
                                b?.viewToPage(pdfX, pdfY)
                            } catch (_: Throwable) {
                                null
                            }
                            if (targetPoint != null && targetPoint.pageIndex in 0 until totalPages) {
                                dragPageIndex = targetPoint.pageIndex
                                val targetPage = b?.pageSizePt(targetPoint.pageIndex)
                                val c = PlaceMarkupLogic.clampedAnchor(item.copy(pageIndex = targetPoint.pageIndex), targetPoint.x, targetPoint.y, targetPage)
                                dragX = c.first
                                dragY = c.second
                                isOutsideAllowedBounds = false
                                canFitOnTargetPage = true
                            } else {
                                isOutsideAllowedBounds = true
                                canFitOnTargetPage = true
                                val currPageIdx = dragPageIndex ?: item.pageIndex
                                val page = b?.pageSizePt(currPageIdx)
                                val c = PlaceMarkupLogic.clampedAnchor(item.copy(pageIndex = currPageIdx), startX + dx / startZoom, startY + dy / startZoom, page)
                                dragX = c.first
                                dragY = c.second
                            }
                        }
                    }
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (gestureActive && event.pointerCount >= 2) {
                    val targetId = dragId ?: selectedId
                    val sel = targetId?.let { id -> items.firstOrNull { it.id == id } }
                    if (sel != null && (sel.tool == PlaceTool.IMAGE || sel.tool == PlaceTool.SIGNATURE || sel.tool == PlaceTool.TEXT)) {
                        isPinching = true
                        isResizing = false
                        isScalingTextSize = false
                        val p0X = event.getX(0); val p0Y = event.getY(0)
                        val p1X = event.getX(1); val p1Y = event.getY(1)
                        pinchStartDist = Math.hypot((p1X - p0X).toDouble(), (p1Y - p0Y).toDouble()).toFloat().coerceAtLeast(10f)
                        pinchStartSizePt = dragSizePt ?: sel.sizePt
                        pinchStartX = if (dragId != null) dragX else sel.x
                        pinchStartY = if (dragId != null) dragY else sel.y
                        pinchAspect = sel.aspect
                        parent?.requestDisallowInterceptTouchEvent(true)
                        return true
                    }
                }
                return gestureActive
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (!gestureActive) return false
                if (isPinching) {
                    isPinching = false
                    val targetId = dragId ?: selectedId
                    val sel = targetId?.let { id -> items.firstOrNull { it.id == id } }
                    val finalSize = dragSizePt
                    val finalX = dragX
                    val finalY = dragY
                    dragSizePt = null
                    val upIdx = event.actionIndex
                    val remIdx = if (upIdx == 0) 1 else 0
                    if (remIdx < event.pointerCount) {
                        activePointerId = event.getPointerId(remIdx)
                        downX = event.getX(remIdx)
                        downY = event.getY(remIdx)
                        startX = finalX
                        startY = finalY
                        startPageIndex = dragPageIndex ?: sel?.pageIndex ?: startPageIndex
                        moved = false
                    }
                    invalidate()
                    if (sel != null && finalSize != null) {
                        editListener?.onItemSizeAndPositionChanged(sel.id, finalSize, finalX, finalY)
                    }
                    return true
                }
                if (event.getPointerId(event.actionIndex) == activePointerId) {
                    if (isResizing) finishResize(commit = true) else finishGesture(commit = true)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!gestureActive) return false
                if (isPinching) {
                    isPinching = false
                    val targetId = dragId ?: selectedId
                    val sel = targetId?.let { id -> items.firstOrNull { it.id == id } }
                    val finalSize = dragSizePt
                    val finalX = dragX
                    val finalY = dragY
                    dragSizePt = null
                    val upIdx = event.actionIndex
                    val remIdx = if (upIdx == 0) 1 else 0
                    if (remIdx < event.pointerCount) {
                        activePointerId = event.getPointerId(remIdx)
                        downX = event.getX(remIdx)
                        downY = event.getY(remIdx)
                        startX = finalX
                        startY = finalY
                        startPageIndex = dragPageIndex ?: sel?.pageIndex ?: startPageIndex
                        moved = false
                    }
                    invalidate()
                    if (sel != null && finalSize != null) {
                        editListener?.onItemSizeAndPositionChanged(sel.id, finalSize, finalX, finalY)
                    }
                } else if (event.getPointerId(event.actionIndex) == activePointerId) {
                    if (isResizing) finishResize(commit = true) else finishGesture(commit = true)
                }
                endGesture()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (!gestureActive) return false
                cancelGesture()
                return true
            }
        }
        return gestureActive
    }

    private fun finishResize(commit: Boolean) {
        val id = resizeId ?: return
        val sel = items.firstOrNull { it.id == id }
        if (sel != null && (sel.tool == PlaceTool.IMAGE || sel.tool == PlaceTool.SIGNATURE)) {
            val sizeToCommit = dragSizePt
            isResizing = false
            isScalingTextSize = false
            resizeId = null
            dragSizePt = null
            invalidate()
            if (commit && sizeToCommit != null) {
                editListener?.onItemSizeChanged(id, sizeToCommit)
            }
            return
        }
        val textToCommit = dragText
        val sizeToCommit = if (isScalingTextSize) dragSizePt else null
        val raw = originalText
        isResizing = false
        isScalingTextSize = false
        resizeId = null
        dragText = null
        dragSizePt = null
        invalidate()
        if (commit) {
            if (sizeToCommit != null) {
                editListener?.onItemSizeChanged(id, sizeToCommit)
            }
            if (textToCommit != null) {
                editListener?.onItemTextChanged(id, textToCommit, raw)
            }
        }
    }

    private fun finishGesture(commit: Boolean) {
        val id = dragId ?: return
        val wasMoved = moved
        val x = dragX
        val y = dragY
        val targetPage = dragPageIndex
        val below = isDragBelowDocument
        val canFit = canFitOnTargetPage
        dragId = null
        dragPageIndex = null
        isDragBelowDocument = false
        isOutsideAllowedBounds = false
        canFitOnTargetPage = true
        moved = false
        invalidate()
        if (!commit) return
        if (wasMoved) {
            if (!canFit && !below) {
                // Зображення не може бути розміщене в межах цільової сторінки: повертаємо в початкову позицію
                editListener?.onItemMoved(id, startPageIndex, startX, startY)
                editListener?.onItemDragSnappedBack(id)
            } else if (below) {
                editListener?.onItemMovedBelowDocument(id, x, y)
            } else if (targetPage != null) {
                editListener?.onItemMoved(id, targetPage, x, y)
            } else {
                editListener?.onItemMoved(id, x, y)
            }
        } else {
            editListener?.onItemTapped(id)
            performClick()
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun endGesture() {
        gestureActive = false
        isResizing = false
        isScalingTextSize = false
        isPinching = false
        resizeId = null
        dragText = null
        dragSizePt = null
        dragPageIndex = null
        isDragBelowDocument = false
        isOutsideAllowedBounds = false
        canFitOnTargetPage = true
        activePointerId = -1
        dragId = null
        moved = false
    }

    private fun cancelGesture() {
        isResizing = false
        isScalingTextSize = false
        isPinching = false
        resizeId = null
        dragText = null
        dragSizePt = null
        dragPageIndex = null
        isDragBelowDocument = false
        isOutsideAllowedBounds = false
        canFitOnTargetPage = true
        dragId = null
        moved = false
        gestureActive = false
        activePointerId = -1
        invalidate()
    }

    // --- малювання штриха пальцем / S Pen ---------------------------------------------------------

    private var liveXy = FloatArray(256)
    private var liveCount = 0
    private var drawPointerId = -1

    private fun addLivePoint(x: Float, y: Float) {
        if (liveCount > 0) {
            val dx = x - liveXy[(liveCount - 1) * 2]
            val dy = y - liveXy[(liveCount - 1) * 2 + 1]
            if (dx * dx + dy * dy < MIN_LIVE_STEP_PX * MIN_LIVE_STEP_PX) return
        }
        if ((liveCount + 1) * 2 > liveXy.size) liveXy = liveXy.copyOf(liveXy.size * 2)
        liveXy[liveCount * 2] = x
        liveXy[liveCount * 2 + 1] = y
        liveCount++
    }

    private fun onDrawTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (event.getToolType(0) == MotionEvent.TOOL_TYPE_ERASER) return false
                liveCount = 0
                drawPointerId = event.getPointerId(0)
                addLivePoint(event.x, event.y)
                parent?.requestDisallowInterceptTouchEvent(true)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (drawPointerId < 0) return false
                val idx = event.findPointerIndex(drawPointerId)
                if (idx < 0) return true
                for (h in 0 until event.historySize) addLivePoint(event.getHistoricalX(idx, h), event.getHistoricalY(idx, h))
                addLivePoint(event.getX(idx), event.getY(idx))
                invalidate()
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> return drawPointerId >= 0 // другий палець ігноруємо
            MotionEvent.ACTION_POINTER_UP -> {
                if (drawPointerId >= 0 && event.getPointerId(event.actionIndex) == drawPointerId) {
                    val idx = event.actionIndex
                    addLivePoint(event.getX(idx), event.getY(idx))
                    finishStroke()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (drawPointerId < 0) return false
                val idx = event.findPointerIndex(drawPointerId)
                if (idx >= 0) addLivePoint(event.getX(idx), event.getY(idx))
                finishStroke()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (drawPointerId < 0) return false
                cancelStroke()
                return true
            }
        }
        return drawPointerId >= 0
    }

    // --- гумка (D6, п. E) -------------------------------------------------------------------------

    /** Стерті в поточному жесті штрихи: ховаються одразу, у стан редактора йдуть одним кроком при відпусканні. */
    private val erasedLive = LinkedHashSet<String>()
    private var erasePointerId = -1
    private var eraseLastX = 0f
    private var eraseLastY = 0f
    private var eraseShowX = Float.NaN
    private var eraseShowY = Float.NaN

    private val eraserPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = 0x99757575.toInt()
    }

    private fun eraseAlong(x0: Float, y0: Float, x1: Float, y1: Float) {
        val inkIds = items.filter { it.tool == PlaceTool.INK && it.id !in erasedLive }.map { it.id }.toSet()
        if (inkIds.isEmpty()) return
        val hit = InkEraser.hits(targetsNow(), inkIds, x0, y0, x1, y1, InkEraser.RADIUS_DP * density)
        if (hit.isNotEmpty()) {
            erasedLive += hit
            invalidate()
        }
    }

    private fun onEraseTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                erasedLive.clear()
                erasePointerId = event.getPointerId(0)
                eraseLastX = event.x
                eraseLastY = event.y
                eraseShowX = event.x
                eraseShowY = event.y
                parent?.requestDisallowInterceptTouchEvent(true)
                eraseAlong(event.x, event.y, event.x, event.y)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (erasePointerId < 0) return false
                val idx = event.findPointerIndex(erasePointerId)
                if (idx < 0) return true
                for (h in 0 until event.historySize) {
                    val hx = event.getHistoricalX(idx, h)
                    val hy = event.getHistoricalY(idx, h)
                    eraseAlong(eraseLastX, eraseLastY, hx, hy)
                    eraseLastX = hx
                    eraseLastY = hy
                }
                val x = event.getX(idx)
                val y = event.getY(idx)
                eraseAlong(eraseLastX, eraseLastY, x, y)
                eraseLastX = x
                eraseLastY = y
                eraseShowX = x
                eraseShowY = y
                invalidate()
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> return erasePointerId >= 0 // другий палець ігноруємо
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                if (erasePointerId < 0) return false
                if (event.actionMasked == MotionEvent.ACTION_POINTER_UP &&
                    event.getPointerId(event.actionIndex) != erasePointerId) return true
                finishErase()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (erasePointerId < 0) return false
                cancelErase()
                return true
            }
        }
        return erasePointerId >= 0
    }

    private fun finishErase() {
        val ids = LinkedHashSet(erasedLive)
        erasePointerId = -1
        eraseShowX = Float.NaN
        eraseShowY = Float.NaN
        // Стерті лишаються схованими, доки стан редактора не прийде без них (items сеттер очищує набір).
        if (ids.isNotEmpty()) editListener?.onInkErased(ids) else erasedLive.clear()
        invalidate()
    }

    private fun cancelErase() {
        erasedLive.clear()
        erasePointerId = -1
        eraseShowX = Float.NaN
        eraseShowY = Float.NaN
        invalidate()
    }

    private fun cancelStroke() {
        liveCount = 0
        drawPointerId = -1
        invalidate()
    }

    /** Перетворює зібрані точки на простір сторінки першої точки й віддає слухачу. */
    private fun finishStroke() {
        val count = liveCount
        val xy = liveXy.copyOf(count * 2)
        liveCount = 0
        drawPointerId = -1
        invalidate()
        val b = bridge ?: return
        if (count == 0) return
        val offset = b.offsetTo(this) ?: return
        // Координати PdfView = координати оверлея мінус зсув початку PdfView відносно оверлея.
        val viewXy = FloatArray(xy.size) { i -> xy[i] - offset[i % 2] }
        val first = b.viewToPage(viewXy[0], viewXy[1]) ?: return // перша точка не на сторінці: штрих не додається
        val pageXy = b.viewToPageSpace(first.pageIndex, viewXy) ?: return
        editListener?.onInkDrawn(first.pageIndex, pageXy)
    }

    override fun onDetachedFromWindow() {
        bridge?.removeViewportListener(viewportListener)
        super.onDetachedFromWindow()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        bridge?.addViewportListener(viewportListener)
    }

    // --- малювання --------------------------------------------------------------------------------

    override fun onDraw(canvas: Canvas) {
        val b = bridge ?: return
        val list = items
        val live = liveCount > 0
        if (list.isEmpty() && !live) return
        val offset = b.offsetTo(this) ?: return
        val zoom = b.zoom
        for (item in list) {
            if (item.id in erasedLive) continue // стерто гумкою в поточному жесті
            val o = originPx(item, offset) ?: continue
            val activeItem = if ((isResizing && item.id == resizeId) || (isPinching && item.id == (dragId ?: selectedId))) {
                var cur = item
                if (dragText != null) cur = cur.copy(text = dragText!!)
                if (dragSizePt != null) cur = cur.copy(sizePt = dragSizePt!!)
                cur
            } else {
                item
            }
            when (activeItem.tool) {
                PlaceTool.CHECK, PlaceTool.CROSS -> drawMark(canvas, activeItem, o.first, o.second, zoom)
                PlaceTool.TEXT -> drawText(canvas, activeItem, o.first, o.second, zoom)
                PlaceTool.INK -> drawInk(canvas, activeItem, o.first, o.second, zoom)
                PlaceTool.SIGNATURE, PlaceTool.IMAGE -> drawSignature(canvas, activeItem, o.first, o.second, zoom)
                PlaceTool.HAND -> Unit
            }
        }
        if (live) drawLiveStroke(canvas, zoom)
        if (erasingEnabled && !eraseShowX.isNaN()) {
            canvas.drawCircle(eraseShowX, eraseShowY, InkEraser.RADIUS_DP * density, eraserPaint)
        }

        // Візуальні межі сторінки безпечного перетягування (DEF-03)
        if (moved && dragId != null) {
            val currPageIdx = dragPageIndex ?: startPageIndex
            val pagePt = b.pageSizePt(currPageIdx)
            if (pagePt != null) {
                val tl = b.pageToView(PageViewPoint(currPageIdx, 0f, 0f))
                val br = b.pageToView(PageViewPoint(currPageIdx, pagePt.widthPt, pagePt.heightPt))
                if (tl != null && br != null) {
                    safeBoundsRectF.set(
                        tl.x + offset[0],
                        tl.y + offset[1],
                        br.x + offset[0],
                        br.y + offset[1]
                    )
                    val guidePaint = if (isOutsideAllowedBounds) pageOutsideGuidePaint else pageSafeGuidePaint
                    canvas.drawRect(safeBoundsRectF, guidePaint)
                }
            }
        }

        val sel = selectedId?.let { id -> list.firstOrNull { it.id == id } }
        if (sel == null) selectionFrameListener?.onFrame(false, 0f, 0f, 0f, 0f, false)
        if (sel != null) {
            val activeSel = if ((isResizing && sel.id == resizeId) || (isPinching && sel.id == (dragId ?: selectedId))) {
                var cur = sel
                if (dragText != null) cur = cur.copy(text = dragText!!)
                if (dragSizePt != null) cur = cur.copy(sizePt = dragSizePt!!)
                cur
            } else {
                sel
            }
            val o = originPx(activeSel, offset)
            if (o != null) {
                val r = PlaceBounds.boundsPx(activeSel, o.first, o.second, zoom, lineWidthPx(activeSel.sizePt, zoom))
                val pad = 4f * density
                rectF.set(r.left - pad, r.top - pad, r.right + pad, r.bottom + pad)
                selectionFrameListener?.onFrame(
                    true, rectF.left, rectF.top, rectF.right, rectF.bottom,
                    (gestureActive && moved) || isResizing || isPinching
                )
                canvas.drawRoundRect(rectF, 4f * density, 4f * density, frameHaloPaint)
                canvas.drawRoundRect(rectF, 4f * density, 4f * density, framePaint)

                // Маркери зміни ширини та масштабування кеглю для текстового об'єкта
                if (activeSel.tool == PlaceTool.TEXT) {
                    val hx = rectF.right
                    val hy = (rectF.top + rectF.bottom) / 2f

                    // Правий маркер ширини (вертикальна пігулка з насічками)
                    val pillW = 6f * density
                    val pillH = 22f * density
                    rectHandle.set(hx - pillW / 2f, hy - pillH / 2f, hx + pillW / 2f, hy + pillH / 2f)
                    canvas.drawRoundRect(rectHandle, pillW / 2f, pillW / 2f, handleHaloPaint)
                    canvas.drawRoundRect(rectHandle, pillW / 2f, pillW / 2f, handlePaint)
                    canvas.drawRoundRect(rectHandle, pillW / 2f, pillW / 2f, handleStrokePaint)
                    canvas.drawLine(hx - 1.2f * density, hy - 4.5f * density, hx - 1.2f * density, hy + 4.5f * density, handleGripPaint)
                    canvas.drawLine(hx + 1.2f * density, hy - 4.5f * density, hx + 1.2f * density, hy + 4.5f * density, handleGripPaint)

                    // Кутові маркери масштабування розміру тексту (кружечки)
                    val cornerR = 5.5f * density
                    val textCorners = arrayOf(
                        Pair(rectF.right, rectF.bottom),
                        Pair(rectF.left, rectF.bottom),
                        Pair(rectF.right, rectF.top)
                    )
                    for (c in textCorners) {
                        canvas.drawCircle(c.first, c.second, cornerR + 2f * density, handleHaloPaint)
                        canvas.drawCircle(c.first, c.second, cornerR, handlePaint)
                        canvas.drawCircle(c.first, c.second, cornerR, handleStrokePaint)
                    }
                }

                // Кутові маркери масштабування для зображення або підпису
                if (activeSel.tool == PlaceTool.IMAGE || activeSel.tool == PlaceTool.SIGNATURE) {
                    val cornerR = 5.5f * density
                    val corners = arrayOf(
                        Pair(rectF.right, rectF.bottom),
                        Pair(rectF.left, rectF.bottom),
                        Pair(rectF.right, rectF.top),
                        Pair(rectF.left, rectF.top)
                    )
                    for (c in corners) {
                        canvas.drawCircle(c.first, c.second, cornerR + 2f * density, handleHaloPaint)
                        canvas.drawCircle(c.first, c.second, cornerR, handlePaint)
                        canvas.drawCircle(c.first, c.second, cornerR, handleStrokePaint)
                    }
                }
            }
        }
        if (isDragBelowDocument) {
            val boxW = 280f * density
            val boxH = 52f * density
            val cx = width / 2f
            val cy = height - 60f * density
            val rBox = RectF(cx - boxW / 2f, cy - boxH / 2f, cx + boxW / 2f, cy + boxH / 2f)
            canvas.drawRoundRect(rBox, 16f * density, 16f * density, belowPageFillPaint)
            canvas.drawRoundRect(rBox, 16f * density, 16f * density, belowPagePaint)
            canvas.drawText(
                context.getString(R.string.place_drag_to_new_page_hint),
                cx,
                cy + 5f * density,
                belowPageTextPaint
            )
        }
        // Перерахунок у кожному кадрі, поки є об'єкти (як у спайку, режим frame).
        postInvalidateOnAnimation()
    }

    private fun drawMark(canvas: Canvas, item: PendingMarkup, cx: Float, cy: Float, zoom: Float) {
        strokePaint.color = item.color
        strokePaint.strokeWidth = MarkupOverlayMath.strokePx(item.sizePt, zoom)
        for (line in MarkupOverlayMath.markPolylinesPx(item.tool == PlaceTool.CHECK, cx, cy, item.sizePt, zoom)) {
            path.rewind()
            path.moveTo(line[0], line[1])
            var i = 2
            while (i < line.size) {
                path.lineTo(line[i], line[i + 1]); i += 2
            }
            canvas.drawPath(path, strokePaint)
        }
    }

    private fun drawText(canvas: Canvas, item: PendingMarkup, x: Float, y: Float, zoom: Float) {
        val fs = MarkupOverlayMath.ptToPx(item.sizePt, zoom)
        textPaint.color = item.color
        textPaint.textSize = fs
        val hasBg = (item.bgColor ushr 24) != 0
        if (hasBg) {
            textBgFillPaint.color = item.bgColor
        }
        val ascentPx = MarkupLayout.TEXT_ASCENT_RATIO * fs
        val descentPx = PlaceBounds.TEXT_DESCENT_RATIO * fs
        for (line in MarkupOverlayMath.textLinesPx(item.text, x, y, item.sizePt, zoom)) {
            if (line.text.isNotEmpty()) {
                if (hasBg) {
                    val w = textPaint.measureText(line.text)
                    canvas.drawRect(
                        line.x,
                        line.baselineY - ascentPx,
                        line.x + w,
                        line.baselineY + descentPx,
                        textBgFillPaint
                    )
                }
                canvas.drawText(line.text, line.x, line.baselineY, textPaint)
            }
        }
    }

    private val textBgFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private fun drawInk(canvas: Canvas, item: PendingMarkup, ox: Float, oy: Float, zoom: Float) {
        val pts = PlaceBounds.inkPointsPx(item, ox, oy, zoom)
        if (pts.size < 2) return
        buildInkPath(pts, zoom)
        strokePaint.color = item.color
        strokePaint.strokeWidth = item.sizePt * zoom
        canvas.drawPath(path, strokePaint)
    }

    /**
     * Контур штриха — той самий, що малює двигун (MarkupDrawing.tracePath): moveTo(p0); для кожної наступної точки
     * квадратична крива з контролем у попередній точці до середини відрізка; наприкінці lineTo(остання).
     * Одна точка — відрізок 0,1 pt (з круглими кінцями це крапка).
     */
    private fun buildInkPath(pts: FloatArray, zoom: Float) {
        path.rewind()
        val n = pts.size / 2
        if (n == 0) return
        if (n == 1) {
            path.moveTo(pts[0], pts[1])
            path.lineTo(pts[0] + 0.1f * zoom, pts[1] + 0.1f * zoom)
            return
        }
        path.moveTo(pts[0], pts[1])
        var prevX = pts[0]
        var prevY = pts[1]
        for (i in 1 until n - 1) {
            val cx = pts[i * 2]
            val cy = pts[i * 2 + 1]
            path.quadTo(prevX, prevY, (prevX + cx) / 2f, (prevY + cy) / 2f)
            prevX = cx
            prevY = cy
        }
        path.lineTo(pts[(n - 1) * 2], pts[(n - 1) * 2 + 1])
    }

    private fun drawLiveStroke(canvas: Canvas, zoom: Float) {
        buildInkPath(liveXy.copyOf(liveCount * 2), zoom)
        strokePaint.color = inkColor
        strokePaint.strokeWidth = inkWidthPt * zoom
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSignature(canvas: Canvas, item: PendingMarkup, x: Float, y: Float, zoom: Float) {
        val bitmap = signatureBitmaps?.invoke(item.id) ?: return
        val w = item.sizePt * zoom
        val h = item.sizePt * item.aspect * zoom
        rectF.set(x, y, x + w, y + h)
        canvas.drawBitmap(bitmap, null, rectF, bitmapPaint)
    }

    private companion object {
        const val FRAME_COLOR = 0xFF3949AB.toInt()
        /** Дотики ближчі за це (px) до попередньої точки живого штриха пропускаємо. */
        const val MIN_LIVE_STEP_PX = 0.5f
    }
}
