package com.savoj.volumpdf.ui.reader

/**
 * D6 (рішення Власника 2026-12-03): нижня панель режиму «Редагувати» — два режими, один ряд іконок без прокрутки.
 * «Заповнення»: Текст · Галочка · Хрестик · Підпис · Виділити. «Малювання»: Ручка · Хайлайтер · Гумка · Виділити.
 * Ліворуч — перемикач режиму, праворуч — «Скасувати», «Повторити». Чиста логіка без Android: які кнопки видно,
 * що робить натискання, яку картку параметрів показати. Формат збереження й ядро не змінюються: інструменти
 * панелі лише вибирають наявні [PlaceTool] (ручка й хайлайтер — це [PlaceTool.INK] з різними товщиною й альфою).
 */
enum class EditMode { FILL, DRAW }

enum class BarTool { TEXT, CHECK, CROSS, SIGNATURE, SELECT, PEN, HIGHLIGHTER, ERASER }

/** Секції картки параметрів (у порядку показу). */
enum class CardSection { INK_TYPE, SIZE, STRAIGHTEN, COLOR, TEXT_BG, IMAGE_CONTROLS }

/** Стан панелі: режим і останній інструмент кожного режиму (пам'ятається в межах сеансу). */
data class EditBarState(
    val mode: EditMode = EditMode.FILL,
    val fillTool: BarTool = BarTool.TEXT,
    val drawTool: BarTool = BarTool.PEN
) {
    val active: BarTool get() = if (mode == EditMode.FILL) fillTool else drawTool
}

/** Що показує індикатор на активній кнопці (OD-2): колір і/або розмір; `null` — цього параметра інструмент не має. */
data class StyleBadge(val colorArgb: Int?, val sizePt: Float?)

object EditToolbarLogic {
    val FILL_TOOLS: List<BarTool> = listOf(BarTool.TEXT, BarTool.CHECK, BarTool.CROSS, BarTool.SIGNATURE, BarTool.SELECT)
    val DRAW_TOOLS: List<BarTool> = listOf(BarTool.PEN, BarTool.HIGHLIGHTER, BarTool.ERASER, BarTool.SELECT)

    fun tools(mode: EditMode): List<BarTool> = if (mode == EditMode.FILL) FILL_TOOLS else DRAW_TOOLS

    fun other(mode: EditMode): EditMode = if (mode == EditMode.FILL) EditMode.DRAW else EditMode.FILL

    /** Інструмент сторінки, який вмикає кнопка панелі. Гумка й «Виділити» нічого не ставлять ([PlaceTool.HAND]). */
    fun placeToolOf(tool: BarTool): PlaceTool = when (tool) {
        BarTool.TEXT -> PlaceTool.TEXT
        BarTool.CHECK -> PlaceTool.CHECK
        BarTool.CROSS -> PlaceTool.CROSS
        BarTool.SIGNATURE -> PlaceTool.SIGNATURE
        BarTool.PEN, BarTool.HIGHLIGHTER -> PlaceTool.INK
        BarTool.SELECT, BarTool.ERASER -> PlaceTool.HAND
    }

    /** Перемикач режиму: активним стає останній інструмент іншого режиму. */
    fun toggleMode(s: EditBarState): EditBarState = s.copy(mode = other(s.mode))

    /** Вибір інструмента (у режимі, до якого він належить; «Виділити» — у поточному режимі). */
    fun select(s: EditBarState, tool: BarTool): EditBarState = when {
        tool == BarTool.SELECT ->
            if (s.mode == EditMode.FILL) s.copy(fillTool = tool) else s.copy(drawTool = tool)
        tool in FILL_TOOLS -> s.copy(mode = EditMode.FILL, fillTool = tool)
        else -> s.copy(mode = EditMode.DRAW, drawTool = tool)
    }

    /**
     * Інструмент сторінки встановлено ззовні панелі (кнопка у вікні тексту, готовий підпис, вставлене зображення,
     * старий збережений стан): узгоджуємо панель. Штрих — ручка, якщо активний не хайлайтер; «рука» — «Виділити»
     * (гумку не скидає); зображення панель не має — «Виділити».
     */
    fun fromPlaceTool(s: EditBarState, tool: PlaceTool): EditBarState = when (tool) {
        PlaceTool.TEXT -> select(s, BarTool.TEXT)
        PlaceTool.CHECK -> select(s, BarTool.CHECK)
        PlaceTool.CROSS -> select(s, BarTool.CROSS)
        PlaceTool.SIGNATURE -> select(s, BarTool.SIGNATURE)
        PlaceTool.INK -> if (s.mode == EditMode.DRAW && s.drawTool == BarTool.HIGHLIGHTER) s else select(s, BarTool.PEN)
        PlaceTool.HAND -> if (s.active == BarTool.ERASER || s.active == BarTool.SELECT) s else select(s, BarTool.SELECT)
        PlaceTool.IMAGE -> select(s, BarTool.SELECT)
    }

    /** Чи має сам інструмент картку параметрів (без виділеного об'єкта). Підпис відкриває свою шторку. */
    fun hasOwnCard(tool: BarTool): Boolean = when (tool) {
        BarTool.SELECT, BarTool.ERASER, BarTool.SIGNATURE -> false
        else -> true
    }

    data class TapResult(
        val state: EditBarState,
        val cardOpen: Boolean,
        /** Відкрити шторку підпису (збережені підписи / намалювати). */
        val openSignature: Boolean,
        /** Інструмент змінився (для тактильного відгуку й зняття підказки). */
        val toolChanged: Boolean
    )

    /**
     * Натискання на інструмент. Неактивний → вибрати (картка закривається). Активний → картка відкривається/
     * закривається, якщо є що налаштовувати: виділений об'єкт ([selectionHasOptions]) або сам інструмент.
     * Підпис: перше натискання вибирає й, якщо підпису ще немає ([signatureArmed] = false), відкриває шторку;
     * повторне — завжди відкриває шторку (вибрати інший збережений чи намалювати новий).
     */
    fun onToolTap(
        s: EditBarState, tapped: BarTool, cardOpen: Boolean, selectionHasOptions: Boolean, signatureArmed: Boolean
    ): TapResult {
        if (tapped != s.active) {
            val next = select(s, tapped)
            return TapResult(next, false, tapped == BarTool.SIGNATURE && !signatureArmed, true)
        }
        if (tapped == BarTool.SIGNATURE && !selectionHasOptions) return TapResult(s, false, true, false)
        val canOpen = selectionHasOptions || hasOwnCard(tapped)
        return TapResult(s, if (canOpen) !cardOpen else false, false, false)
    }

    /** Секції картки для інструмента (без виділення). */
    fun toolSections(tool: BarTool): List<CardSection> = when (tool) {
        BarTool.PEN -> listOf(CardSection.INK_TYPE, CardSection.SIZE, CardSection.STRAIGHTEN, CardSection.COLOR)
        BarTool.HIGHLIGHTER -> listOf(CardSection.SIZE, CardSection.STRAIGHTEN, CardSection.COLOR)
        BarTool.TEXT -> listOf(CardSection.COLOR, CardSection.TEXT_BG, CardSection.SIZE)
        BarTool.CHECK, BarTool.CROSS -> listOf(CardSection.SIZE, CardSection.COLOR)
        BarTool.SIGNATURE, BarTool.SELECT, BarTool.ERASER -> emptyList()
    }

    /** Секції картки для виділеного об'єкта; [highlighterStroke] — штрих напівпрозорий (хайлайтер). */
    fun selectionSections(selected: PlaceTool, highlighterStroke: Boolean): List<CardSection> = when (selected) {
        PlaceTool.TEXT -> listOf(CardSection.COLOR, CardSection.TEXT_BG, CardSection.SIZE)
        PlaceTool.CHECK, PlaceTool.CROSS -> listOf(CardSection.SIZE, CardSection.COLOR)
        PlaceTool.INK ->
            if (highlighterStroke) listOf(CardSection.SIZE, CardSection.COLOR)
            else listOf(CardSection.INK_TYPE, CardSection.SIZE, CardSection.COLOR)
        PlaceTool.SIGNATURE -> listOf(CardSection.SIZE)
        PlaceTool.IMAGE -> listOf(CardSection.SIZE, CardSection.IMAGE_CONTROLS)
        PlaceTool.HAND -> emptyList()
    }

    /** Що показує картка: виділений об'єкт має пріоритет над інструментом. */
    fun sections(active: BarTool, selected: PendingMarkup?): List<CardSection> =
        if (selected != null) selectionSections(selected.tool, isHighlighter(selected)) else toolSections(active)

    fun isHighlighter(item: PendingMarkup): Boolean = item.tool == PlaceTool.INK && (item.color ushr 24) < 0xFF

    /**
     * Індикатор показує рівно те, що змінює картка: виділений об'єкт має пріоритет над інструментом.
     * Зображення — без індикатора (його «розмір» — не кегль і не товщина).
     */
    fun styleBadge(active: BarTool, selected: PendingMarkup?, toolColor: Int, toolSize: (PlaceTool) -> Float): StyleBadge? {
        val sections = sections(active, selected)
        val target = selected?.tool ?: placeToolOf(active)
        if (target == PlaceTool.IMAGE) return null
        val color = if (CardSection.COLOR in sections) selected?.color ?: toolColor else null
        val size = if (CardSection.SIZE in sections) selected?.sizePt ?: toolSize(target) else null
        return if (color == null && size == null) null else StyleBadge(color, size)
    }

    /** Картка лишається відкритою лише в режимі редагування й поки їй є що показати. */
    fun cardStillValid(cardOpen: Boolean, placeModeActive: Boolean, sections: List<CardSection>): Boolean =
        cardOpen && placeModeActive && sections.isNotEmpty()

    /** Ширина картки: не ширше [maxPx] (400 dp) і не ширше доступного вікна з полями. */
    fun cardWidthPx(availablePx: Int, maxPx: Int, marginPx: Int): Int =
        minOf(maxPx, availablePx - 2 * marginPx).coerceAtLeast(0)

    /** Кнопок у ряду: перемикач режиму + інструменти режиму + «Скасувати» + «Повторити». */
    fun slotCount(mode: EditMode): Int = tools(mode).size + 3

    /** Ширина однієї кнопки (dp) при рівному розподілі ряду шириною [barWidthDp] (без прокрутки). */
    fun slotWidthDp(barWidthDp: Float, mode: EditMode): Float = barWidthDp / slotCount(mode)

    /** Одноразова підказка «натисніть ще раз»: лише при першому вході в редагування. */
    fun shouldShowCardHint(alreadyShown: Boolean): Boolean = !alreadyShown

    /** Альфа нових штрихів хайлайтера (як [InkPreset.HIGHLIGHTER]). */
    val HIGHLIGHTER_ALPHA: Int = InkPreset.HIGHLIGHTER.alpha
    const val DEFAULT_HIGHLIGHTER_WIDTH_PT = 12f
    val DEFAULT_HIGHLIGHTER_COLOR: Int = 0xFFFFEB3B.toInt()

    /** Кольори хайлайтера (показуються непрозорими; штрих малюється з альфою [HIGHLIGHTER_ALPHA]). */
    val HIGHLIGHTER_PALETTE: IntArray = intArrayOf(
        0xFFFFEB3B.toInt(), 0xFF76FF03.toInt(), 0xFF00E5FF.toInt(), 0xFFFF4081.toInt(), 0xFFFFA726.toInt(),
        0xFFB388FF.toInt(), 0xFF2979FF.toInt(), 0xFFFF1744.toInt(), 0xFF9E9E9E.toInt()
    )

    /** Колір нового штриха: ручка/маркер непрозорі, хайлайтер — з альфою [HIGHLIGHTER_ALPHA]. */
    fun inkColor(tool: BarTool, penRgb: Int, highlighterRgb: Int): Int =
        if (tool == BarTool.HIGHLIGHTER) ((HIGHLIGHTER_ALPHA and 0xFF) shl 24) or (highlighterRgb and 0xFFFFFF)
        else 0xFF000000.toInt() or (penRgb and 0xFFFFFF)
}

/**
 * Гумка (D6, п. E): дотик або протягування по штриху (ручка, маркер, хайлайтер) видаляє ВЕСЬ штрих. Лише незбережена
 * розмітка цього сеансу; текст, ✓, ✗, підпис, зображення гумка не чіпає. Без Android: цілі в пікселях — [HitTarget].
 */
object InkEraser {
    /** Радіус гумки, dp. */
    const val RADIUS_DP = 12f

    /**
     * id штрихів, яких торкається відрізок руху пальця від (x0, y0) до (x1, y1) з радіусом [radiusPx].
     * Відрізок перевіряється точками з кроком не більше [radiusPx] / 2, щоб швидкий рух не «перестрибнув» тонкий штрих.
     * Враховуються лише цілі з ламаною (штрихи); [inkIds] — дозволені id (лише INK).
     */
    fun hits(
        targets: List<HitTarget>, inkIds: Set<String>,
        x0: Float, y0: Float, x1: Float, y1: Float, radiusPx: Float
    ): Set<String> {
        val r = radiusPx.coerceAtLeast(1f)
        val len = Math.hypot((x1 - x0).toDouble(), (y1 - y0).toDouble()).toFloat()
        val steps = maxOf(1, kotlin.math.ceil(len / (r / 2f)).toInt())
        val out = LinkedHashSet<String>()
        for (t in targets) {
            if (t.id !in inkIds) continue
            val line = t.polylinePx ?: continue
            if (!t.rect.inflate(r).let { rect -> segmentNearRect(rect, x0, y0, x1, y1) }) continue
            for (i in 0..steps) {
                val f = i.toFloat() / steps
                val px = x0 + (x1 - x0) * f
                val py = y0 + (y1 - y0) * f
                if (PolylineMath.distance(line, px, py) - t.halfWidthPx <= r) {
                    out += t.id
                    break
                }
            }
        }
        return out
    }

    /** Швидка перевірка: охоплювальний прямокутник відрізка перетинає [rect]. */
    private fun segmentNearRect(rect: RectPx, x0: Float, y0: Float, x1: Float, y1: Float): Boolean =
        maxOf(x0, x1) >= rect.left && minOf(x0, x1) <= rect.right &&
            maxOf(y0, y1) >= rect.top && minOf(y0, y1) <= rect.bottom
}
