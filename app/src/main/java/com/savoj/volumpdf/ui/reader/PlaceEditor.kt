package com.savoj.volumpdf.ui.reader

import com.savoj.volumpdf.core.pdf.MarkupLayout

/** Розмір видимої області сторінки, pt (простір PageViewPoint). */
data class PageSizePt(val widthPt: Float, val heightPt: Float)

/** Прямокутник у пікселях (без Android-класів, щоб тестувати на JVM). */
data class RectPx(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun inflate(d: Float) = RectPx(left - d, top - d, right + d, bottom + d)

    fun contains(x: Float, y: Float): Boolean = x >= left && x <= right && y >= top && y <= bottom

    /** Відстань від точки до прямокутника; 0 — усередині. */
    fun distanceTo(x: Float, y: Float): Float {
        val dx = maxOf(left - x, 0f, x - right)
        val dy = maxOf(top - y, 0f, y - bottom)
        return Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
    }
}

/**
 * Ціль для hit-test у пікселях. [polylinePx] (x0,y0,x1,y1,…) — для штриха: дотик вимірюється відстанню до ламаної
 * мінус половина товщини [halfWidthPx], а не до прямокутника.
 */
class HitTarget(
    val id: String,
    val rect: RectPx,
    val polylinePx: FloatArray? = null,
    val halfWidthPx: Float = 0f
)

/** Вибір об'єкта під пальцем. Зона дотику — межі об'єкта (штрих: відстань до ламаної) плюс [SLOP_DP]. */
object PlaceHitTest {
    const val SLOP_DP = 24f

    /**
     * id найближчого об'єкта, чия зона дотику (межі + [slopPx]) містить (x, y); null — дотик повз усе.
     * Якщо кілька — той, до чиїх меж ближче; за рівності — верхній (пізніший у списку).
     */
    fun hit(targets: List<HitTarget>, x: Float, y: Float, slopPx: Float): String? {
        var best: String? = null
        var bestDist = Float.MAX_VALUE
        for (t in targets) {
            val line = t.polylinePx
            val d: Float
            if (line != null) {
                d = (PolylineMath.distance(line, x, y) - t.halfWidthPx).coerceAtLeast(0f)
                if (d > slopPx) continue
            } else {
                if (!t.rect.inflate(slopPx).contains(x, y)) continue
                d = t.rect.distanceTo(x, y)
            }
            if (d <= bestDist) {
                bestDist = d
                best = t.id
            }
        }
        return best
    }
}

/** Стан редактора незбережених об'єктів: список, виділення й історія скасування (лише в пам'яті). */
data class PlaceEditorState(
    val items: List<PendingMarkup> = emptyList(),
    val selectedId: String? = null,
    /** Знімки списку до кожної дії; найстаріший першим. */
    val history: List<List<PendingMarkup>> = emptyList(),
    /** Ключ останньої змінювальної дії; однакові поспіль (розмір/колір того ж об'єкта) — один крок скасування. */
    val lastEditKey: String? = null,
    /** Знімки списку, скасовані undo; найближчий до повтору — останній. Будь-яка нова дія його очищує. */
    val redoStack: List<List<PendingMarkup>> = emptyList()
) {
    val canUndo: Boolean get() = history.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val selected: PendingMarkup? get() = selectedId?.let { id -> items.firstOrNull { it.id == id } }
}

/** Чисті переходи стану: додавання, рух, зміна, видалення, скасування, скидання. */
object PlaceEditor {
    /** Глибина історії (вимога ≥ 20). */
    const val MAX_HISTORY = 50

    /** Початковий стан із відновлених об'єктів (без виділення й без історії). */
    fun initial(items: List<PendingMarkup>) = PlaceEditorState(items = items)

    /** Після успішного збереження чи відкидання: нічого, ні виділення, ні історії. */
    fun reset() = PlaceEditorState()

    fun add(s: PlaceEditorState, item: PendingMarkup): PlaceEditorState =
        commit(s, s.items + item, key = null, selectedId = s.selectedId)

    fun select(s: PlaceEditorState, id: String?): PlaceEditorState {
        val valid = id?.takeIf { wanted -> s.items.any { it.id == wanted } }
        return if (valid == s.selectedId && s.lastEditKey == null) s else s.copy(selectedId = valid, lastEditKey = null)
    }

    /**
     * Переносить опорну точку (штрих — цілком); [page] — розмір сторінки об'єкта для клампів (null — невідомий).
     * Клампи залежать від типу об'єкта: [PlaceMarkupLogic.clampedAnchor].
     */
    fun move(s: PlaceEditorState, id: String, x: Float, y: Float, page: PageSizePt?): PlaceEditorState =
        update(s, id, key = null) { item ->
            val (cx, cy) = PlaceMarkupLogic.clampedAnchor(item, x, y, page)
            PlaceMarkupLogic.withAnchor(item, cx, cy)
        }

    /** Переносить об'єкт на іншу сторінку та нову опорну точку. */
    fun move(s: PlaceEditorState, id: String, targetPageIndex: Int, x: Float, y: Float, page: PageSizePt?): PlaceEditorState =
        update(s, id, key = null) { item ->
            val updated = if (item.pageIndex != targetPageIndex) item.copy(pageIndex = targetPageIndex) else item
            val (cx, cy) = PlaceMarkupLogic.clampedAnchor(updated, x, y, page)
            PlaceMarkupLogic.withAnchor(updated, cx, cy)
        }

    fun setSize(s: PlaceEditorState, id: String, sizePt: Float, page: PageSizePt? = null): PlaceEditorState =
        update(s, id, key = "size:$id") { item ->
            val clamped = PlaceMarkupLogic.clampSize(item.tool, sizePt, item.x, item.y, item.aspect, page)
            item.copy(sizePt = clamped)
        }

    fun setSizeAndPosition(s: PlaceEditorState, id: String, sizePt: Float, x: Float, y: Float, page: PageSizePt? = null): PlaceEditorState =
        update(s, id, key = "sizePos:$id") { item ->
            val clampedSize = PlaceMarkupLogic.clampSize(item.tool, sizePt, 0f, 0f, item.aspect, page)
            if (item.tool == PlaceTool.TEXT) {
                val resized = item.copy(sizePt = clampedSize)
                val (cx, cy) = PlaceMarkupLogic.clampedAnchor(resized, x, y, page)
                return@update resized.copy(x = cx, y = cy)
            }
            val clampedHeight = clampedSize * item.aspect
            val newX = if (page != null) {
                x.coerceIn(0f, (page.widthPt - clampedSize).coerceAtLeast(0f))
            } else x.coerceAtLeast(0f)
            val newY = if (page != null) {
                y.coerceIn(0f, (page.heightPt - clampedHeight).coerceAtLeast(0f))
            } else y.coerceAtLeast(0f)
            item.copy(sizePt = clampedSize, x = newX, y = newY)
        }

    /**
     * Повертає зображення на [deltaDeg] градусів (+90 або -90) з нормалізацією кута 0..270.
     * При повороті на 90°/270° пропорції інвертуються (aspect = 1/aspect), розмір та положення підлаштовуються,
     * зберігаючи центр об'єкта та залишаючись строго в межах сторінки [page].
     */
    fun rotate(s: PlaceEditorState, id: String, deltaDeg: Int, page: PageSizePt? = null): PlaceEditorState =
        update(s, id, key = null) { item ->
            if (item.tool != PlaceTool.IMAGE) return@update item
            val rawAngle = (item.rotationDeg + deltaDeg) % 360
            val newRot = if (rawAngle < 0) rawAngle + 360 else rawAngle
            val isOrthogonal = Math.abs(deltaDeg) % 180 != 0
            val newAspect = if (isOrthogonal && item.aspect > 0f) 1f / item.aspect else item.aspect
            val cx = item.x + item.sizePt / 2f
            val cy = item.y + (item.sizePt * item.aspect) / 2f

            val candWidth = if (isOrthogonal) item.sizePt * item.aspect else item.sizePt
            val clampedWidth = PlaceMarkupLogic.clampSize(item.tool, candWidth, 0f, 0f, newAspect, page)
            val clampedHeight = clampedWidth * newAspect

            val newX = if (page != null) {
                val maxX = (page.widthPt - clampedWidth).coerceAtLeast(0f)
                (cx - clampedWidth / 2f).coerceIn(0f, maxX)
            } else {
                (cx - clampedWidth / 2f).coerceAtLeast(0f)
            }

            val newY = if (page != null) {
                val maxY = (page.heightPt - clampedHeight).coerceAtLeast(0f)
                (cy - clampedHeight / 2f).coerceIn(0f, maxY)
            } else {
                (cy - clampedHeight / 2f).coerceAtLeast(0f)
            }

            item.copy(
                rotationDeg = newRot,
                aspect = newAspect,
                sizePt = clampedWidth,
                x = newX,
                y = newY
            )
        }

    /** Розміщує зображення на всю сторінку, зберігаючи пропорції та центруючи. */
    fun fitToPage(s: PlaceEditorState, id: String, page: PageSizePt): PlaceEditorState =
        update(s, id, key = null) { item ->
            if (item.tool != PlaceTool.IMAGE) return@update item
            val width = if (item.aspect > 0f) {
                minOf(page.widthPt, page.heightPt / item.aspect)
            } else {
                page.widthPt
            }
            val clampedWidth = PlaceMarkupLogic.clampSize(item.tool, width, 0f, 0f, item.aspect, page)
            val clampedHeight = clampedWidth * item.aspect
            val newX = ((page.widthPt - clampedWidth) / 2f).coerceAtLeast(0f)
            val newY = ((page.heightPt - clampedHeight) / 2f).coerceAtLeast(0f)
            item.copy(sizePt = clampedWidth, x = newX, y = newY)
        }

    fun setColor(s: PlaceEditorState, id: String, color: Int): PlaceEditorState =
        update(s, id, key = "color:$id") { it.copy(color = PlaceMarkupLogic.recolor(it, color)) }

    /** Колір фону для текстового об'єкта (`0` = без фону / прозорий). */
    fun setBgColor(s: PlaceEditorState, id: String, bgColor: Int): PlaceEditorState =
        update(s, id, key = "bgColor:$id") {
            if (it.tool == PlaceTool.TEXT) it.copy(bgColor = bgColor) else it
        }

    /** Пресет штриха: товщина й альфа (хайлайтер); колір (RGB) лишається. Окремий крок скасування. */
    fun setInkStyle(s: PlaceEditorState, id: String, widthPt: Float, alpha: Int): PlaceEditorState =
        update(s, id, key = null) {
            if (it.tool != PlaceTool.INK) it
            else it.copy(
                sizePt = PlaceMarkupLogic.clampSize(PlaceTool.INK, widthPt),
                color = ((alpha and 0xFF) shl 24) or (it.color and 0x00FFFFFF)
            )
        }

    /** Нове значення тексту для текстового об'єкта; для ✓/✗ — без змін. Перевірку тексту робить викликач. */
    fun setText(s: PlaceEditorState, id: String, text: String, rawText: String? = null): PlaceEditorState =
        update(s, id, key = null) {
            if (it.tool == PlaceTool.TEXT) it.copy(text = text, rawText = rawText ?: it.rawText) else it
        }

    /** ✓ ↔ ✗; для тексту — без змін. */
    fun toggleMarkKind(s: PlaceEditorState, id: String): PlaceEditorState =
        update(s, id, key = null) {
            when (it.tool) {
                PlaceTool.CHECK -> it.copy(tool = PlaceTool.CROSS)
                PlaceTool.CROSS -> it.copy(tool = PlaceTool.CHECK)
                else -> it
            }
        }

    fun delete(s: PlaceEditorState, id: String): PlaceEditorState {
        if (s.items.none { it.id == id }) return s
        return commit(s, s.items.filterNot { it.id == id }, key = null, selectedId = null)
    }

    /**
     * Гумка (D6, п. E): видаляє штрихи [ids] одним кроком скасування (один жест — одне «Скасувати»).
     * Видаляються ЛИШЕ штрихи ([PlaceTool.INK]); текст, ✓, ✗, підпис, зображення лишаються навіть якщо їхній id передано.
     */
    fun eraseInk(s: PlaceEditorState, ids: Collection<String>): PlaceEditorState {
        val wanted = ids.toSet()
        val kept = s.items.filterNot { it.tool == PlaceTool.INK && it.id in wanted }
        if (kept.size == s.items.size) return s
        val selected = s.selectedId?.takeIf { id -> kept.any { it.id == id } }
        return commit(s, kept, key = null, selectedId = selected)
    }

    /** Повертає список до стану перед останньою дією; зникле виділення знімається. */
    fun undo(s: PlaceEditorState): PlaceEditorState {
        val prev = s.history.lastOrNull() ?: return s
        val selected = s.selectedId?.takeIf { id -> prev.any { it.id == id } }
        return PlaceEditorState(
            items = prev, selectedId = selected, history = s.history.dropLast(1), lastEditKey = null,
            redoStack = s.redoStack + listOf(s.items)
        )
    }

    /** Повертає щойно скасований стан; зникле виділення знімається. */
    fun redo(s: PlaceEditorState): PlaceEditorState {
        val next = s.redoStack.lastOrNull() ?: return s
        val selected = s.selectedId?.takeIf { id -> next.any { it.id == id } }
        return PlaceEditorState(
            items = next, selectedId = selected, history = (s.history + listOf(s.items)).takeLast(MAX_HISTORY),
            lastEditKey = null, redoStack = s.redoStack.dropLast(1)
        )
    }

    private fun update(
        s: PlaceEditorState, id: String, key: String?, transform: (PendingMarkup) -> PendingMarkup
    ): PlaceEditorState {
        val old = s.items.firstOrNull { it.id == id } ?: return s
        val new = transform(old)
        if (new == old) return s
        return commit(s, s.items.map { if (it.id == id) new else it }, key, s.selectedId)
    }

    private fun commit(s: PlaceEditorState, items: List<PendingMarkup>, key: String?, selectedId: String?): PlaceEditorState {
        val coalesce = key != null && key == s.lastEditKey && s.history.isNotEmpty()
        val history = if (coalesce) s.history else (s.history + listOf(s.items)).takeLast(MAX_HISTORY)
        return PlaceEditorState(items = items, selectedId = selectedId, history = history, lastEditKey = key)
    }
}

/** Межі об'єктів у пікселях — для малювання рамки й для зони дотику (одні й ті самі числа). */
object PlaceBounds {
    /**
     * Точки штриха в пікселях: опорна точка (перша точка штриха) лежить у ([originX], [originY]), решта — зі зсувом
     * (точка − опорна) × [zoom].
     */
    fun inkPointsPx(item: PendingMarkup, originX: Float, originY: Float, zoom: Float): FloatArray {
        val xy = item.ink?.xy ?: return FloatArray(0)
        return FloatArray(xy.size) { i ->
            if (i % 2 == 0) originX + (xy[i] - item.x) * zoom else originY + (xy[i] - item.y) * zoom
        }
    }

    /** Нижче бази: Roboto descent ≈ 0.21 em. */
    const val TEXT_DESCENT_RATIO = 0.22f

    /**
     * Межі об'єкта в пікселях за положенням опорної точки ([originX], [originY]) і масштабом [zoom].
     * [lineWidthPx] — ширина рядка тексту в пікселях, виміряна тим самим Paint, що малює текст.
     */
    fun boundsPx(
        item: PendingMarkup, originX: Float, originY: Float, zoom: Float, lineWidthPx: (String) -> Float
    ): RectPx = when (item.tool) {
        PlaceTool.INK -> {
            val pts = inkPointsPx(item, originX, originY, zoom)
            val half = item.sizePt * zoom / 2f
            var l = originX
            var t = originY
            var r = originX
            var b = originY
            if (pts.size >= 2) {
                l = pts[0]; r = pts[0]; t = pts[1]; b = pts[1]
                var i = 2
                while (i + 1 < pts.size) {
                    if (pts[i] < l) l = pts[i]
                    if (pts[i] > r) r = pts[i]
                    if (pts[i + 1] < t) t = pts[i + 1]
                    if (pts[i + 1] > b) b = pts[i + 1]
                    i += 2
                }
            }
            RectPx(l - half, t - half, r + half, b + half)
        }
        PlaceTool.SIGNATURE, PlaceTool.IMAGE ->
            RectPx(originX, originY, originX + item.sizePt * zoom, originY + item.sizePt * item.aspect * zoom)
        PlaceTool.HAND -> RectPx(originX, originY, originX, originY)
        PlaceTool.CHECK, PlaceTool.CROSS -> {
            val half = item.sizePt * zoom / 2f + MarkupOverlayMath.strokePx(item.sizePt, zoom) / 2f
            RectPx(originX - half, originY - half, originX + half, originY + half)
        }
        PlaceTool.TEXT -> {
            val fs = item.sizePt * zoom
            val lines = item.text.replace("\r", "").split('\n')
            val width = lines.maxOf { if (it.isEmpty()) 0f else lineWidthPx(it) }
            val height = (MarkupLayout.TEXT_ASCENT_RATIO + TEXT_DESCENT_RATIO +
                (lines.size - 1) * MarkupLayout.TEXT_LINE_HEIGHT_RATIO) * fs
            RectPx(originX, originY, originX + width, originY + height)
        }
    }
}
