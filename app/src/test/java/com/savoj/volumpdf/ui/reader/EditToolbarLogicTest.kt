package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** D6 (рішення Власника 2026-12-03): нова нижня панель редагування — режими, вибір, повторне натискання, гумка. */
class EditToolbarLogicTest {

    private val fill = EditBarState()

    // --- склад панелі -----------------------------------------------------------------------------

    @Test
    fun `fill mode opens first with text and has the five approved tools in fixed order`() {
        assertEquals(EditMode.FILL, fill.mode)
        assertEquals(BarTool.TEXT, fill.active)
        assertEquals(
            listOf(BarTool.TEXT, BarTool.CHECK, BarTool.CROSS, BarTool.SIGNATURE, BarTool.SELECT),
            EditToolbarLogic.tools(EditMode.FILL)
        )
        assertEquals(
            listOf(BarTool.PEN, BarTool.HIGHLIGHTER, BarTool.ERASER, BarTool.SELECT),
            EditToolbarLogic.tools(EditMode.DRAW)
        )
    }

    @Test
    fun `signature is a separate button in fill mode`() {
        assertTrue(BarTool.SIGNATURE in EditToolbarLogic.tools(EditMode.FILL))
        assertEquals(PlaceTool.SIGNATURE, EditToolbarLogic.placeToolOf(BarTool.SIGNATURE))
    }

    @Test
    fun `every bar tool maps to an existing page tool`() {
        assertEquals(PlaceTool.INK, EditToolbarLogic.placeToolOf(BarTool.PEN))
        assertEquals(PlaceTool.INK, EditToolbarLogic.placeToolOf(BarTool.HIGHLIGHTER))
        assertEquals(PlaceTool.HAND, EditToolbarLogic.placeToolOf(BarTool.ERASER))
        assertEquals(PlaceTool.HAND, EditToolbarLogic.placeToolOf(BarTool.SELECT))
        assertEquals(PlaceTool.TEXT, EditToolbarLogic.placeToolOf(BarTool.TEXT))
        assertEquals(PlaceTool.CHECK, EditToolbarLogic.placeToolOf(BarTool.CHECK))
        assertEquals(PlaceTool.CROSS, EditToolbarLogic.placeToolOf(BarTool.CROSS))
    }

    // --- режими й пам'ять інструмента -------------------------------------------------------------

    @Test
    fun `mode toggle remembers the last tool of each mode`() {
        var s = EditToolbarLogic.select(fill, BarTool.CROSS)
        s = EditToolbarLogic.toggleMode(s)
        assertEquals(EditMode.DRAW, s.mode)
        assertEquals(BarTool.PEN, s.active)
        s = EditToolbarLogic.select(s, BarTool.HIGHLIGHTER)
        s = EditToolbarLogic.toggleMode(s)
        assertEquals(BarTool.CROSS, s.active)
        s = EditToolbarLogic.toggleMode(s)
        assertEquals(BarTool.HIGHLIGHTER, s.active)
    }

    @Test
    fun `select is shared and stays in the current mode`() {
        val draw = EditToolbarLogic.toggleMode(fill)
        val s = EditToolbarLogic.select(draw, BarTool.SELECT)
        assertEquals(EditMode.DRAW, s.mode)
        assertEquals(BarTool.SELECT, s.drawTool)
        assertEquals(BarTool.TEXT, s.fillTool)
    }

    @Test
    fun `page tool set from outside the bar keeps the bar consistent`() {
        // кнопка «ручка» у вікні тексту
        val pen = EditToolbarLogic.fromPlaceTool(fill, PlaceTool.INK)
        assertEquals(BarTool.PEN, pen.active)
        // хайлайтер не скидається на ручку тим самим інструментом сторінки
        val hl = EditToolbarLogic.select(fill, BarTool.HIGHLIGHTER)
        assertSame(hl, EditToolbarLogic.fromPlaceTool(hl, PlaceTool.INK))
        // готовий підпис
        assertEquals(BarTool.SIGNATURE, EditToolbarLogic.fromPlaceTool(pen, PlaceTool.SIGNATURE).active)
        assertEquals(EditMode.FILL, EditToolbarLogic.fromPlaceTool(pen, PlaceTool.SIGNATURE).mode)
        // після розміщення підпису/зображення — «Виділити»
        assertEquals(BarTool.SELECT, EditToolbarLogic.fromPlaceTool(fill, PlaceTool.HAND).active)
        assertEquals(BarTool.SELECT, EditToolbarLogic.fromPlaceTool(fill, PlaceTool.IMAGE).active)
        // гумка — теж «рука», не скидається
        val eraser = EditToolbarLogic.select(fill, BarTool.ERASER)
        assertSame(eraser, EditToolbarLogic.fromPlaceTool(eraser, PlaceTool.HAND))
        // QA Н-2: вставлене зображення скидає гумку на «Виділити», щоб його можна було тягнути
        assertEquals(BarTool.SELECT, EditToolbarLogic.fromPlaceTool(eraser, PlaceTool.IMAGE).active)
    }

    // --- натискання й картка ----------------------------------------------------------------------

    @Test
    fun `tap on an inactive tool selects it and closes the card`() {
        val r = EditToolbarLogic.onToolTap(fill, BarTool.CHECK, cardOpen = true, selectionHasOptions = false, signatureArmed = false)
        assertEquals(BarTool.CHECK, r.state.active)
        assertFalse(r.cardOpen)
        assertTrue(r.toolChanged)
        assertFalse(r.openSignature)
    }

    @Test
    fun `repeat tap on the active tool toggles its card`() {
        var open = false
        repeat(3) {
            val r = EditToolbarLogic.onToolTap(fill, BarTool.TEXT, open, false, false)
            assertEquals(!open, r.cardOpen)
            assertFalse(r.toolChanged)
            open = r.cardOpen
        }
        assertTrue(open)
    }

    @Test
    fun `eraser and select have no card of their own`() {
        listOf(BarTool.ERASER, BarTool.SELECT).forEach { tool ->
            val s = EditToolbarLogic.select(fill, tool)
            assertFalse(EditToolbarLogic.onToolTap(s, tool, false, false, false).cardOpen)
            assertTrue(EditToolbarLogic.toolSections(tool).isEmpty())
        }
    }

    @Test
    fun `repeat tap with a selected object opens the card for that object`() {
        val s = EditToolbarLogic.select(fill, BarTool.SELECT)
        assertTrue(EditToolbarLogic.onToolTap(s, BarTool.SELECT, false, selectionHasOptions = true, signatureArmed = false).cardOpen)
    }

    @Test
    fun `signature - first tap opens the sheet when nothing is ready, repeat tap always opens it`() {
        val first = EditToolbarLogic.onToolTap(fill, BarTool.SIGNATURE, false, false, signatureArmed = false)
        assertEquals(BarTool.SIGNATURE, first.state.active)
        assertTrue(first.openSignature)
        assertFalse(first.cardOpen)
        val armed = EditToolbarLogic.onToolTap(fill, BarTool.SIGNATURE, false, false, signatureArmed = true)
        assertFalse(armed.openSignature)
        val again = EditToolbarLogic.onToolTap(first.state, BarTool.SIGNATURE, false, false, signatureArmed = true)
        assertTrue(again.openSignature)
        assertFalse(again.cardOpen)
    }

    @Test
    fun `card sections follow the approved specification`() {
        assertEquals(
            listOf(CardSection.INK_TYPE, CardSection.SIZE, CardSection.STRAIGHTEN, CardSection.COLOR),
            EditToolbarLogic.toolSections(BarTool.PEN)
        )
        assertEquals(
            listOf(CardSection.SIZE, CardSection.STRAIGHTEN, CardSection.COLOR),
            EditToolbarLogic.toolSections(BarTool.HIGHLIGHTER)
        )
        assertEquals(
            listOf(CardSection.COLOR, CardSection.TEXT_BG, CardSection.SIZE),
            EditToolbarLogic.toolSections(BarTool.TEXT)
        )
        assertEquals(listOf(CardSection.SIZE, CardSection.COLOR), EditToolbarLogic.toolSections(BarTool.CHECK))
        assertEquals(listOf(CardSection.SIZE, CardSection.COLOR), EditToolbarLogic.toolSections(BarTool.CROSS))
        assertTrue(EditToolbarLogic.toolSections(BarTool.SIGNATURE).isEmpty())
    }

    @Test
    fun `selected object decides the card and image keeps its controls`() {
        val img = PendingMarkup("i", PlaceTool.IMAGE, 0, 0f, 0f, "", 100f, 0, aspect = 1f)
        assertEquals(listOf(CardSection.SIZE, CardSection.IMAGE_CONTROLS), EditToolbarLogic.sections(BarTool.SELECT, img))
        val hl = PendingMarkup("h", PlaceTool.INK, 0, 0f, 0f, "", 12f, 0x66FFEB3B)
        assertTrue(EditToolbarLogic.isHighlighter(hl))
        assertFalse(CardSection.INK_TYPE in EditToolbarLogic.sections(BarTool.SELECT, hl))
        val pen = hl.copy(color = 0xFF000000.toInt(), sizePt = 2f)
        assertTrue(CardSection.INK_TYPE in EditToolbarLogic.sections(BarTool.SELECT, pen))
        val sig = PendingMarkup("s", PlaceTool.SIGNATURE, 0, 0f, 0f, "", 120f, 0, aspect = 0.5f)
        assertEquals(listOf(CardSection.SIZE), EditToolbarLogic.sections(BarTool.SIGNATURE, sig))
    }

    @Test
    fun `card closes when edit mode ends or there is nothing to show`() {
        assertTrue(EditToolbarLogic.cardStillValid(true, true, listOf(CardSection.SIZE)))
        assertFalse(EditToolbarLogic.cardStillValid(true, false, listOf(CardSection.SIZE)))
        assertFalse(EditToolbarLogic.cardStillValid(true, true, emptyList()))
        assertFalse(EditToolbarLogic.cardStillValid(false, true, listOf(CardSection.SIZE)))
    }

    @Test
    fun `card is at most 400dp wide and never wider than the window`() {
        // щільність 3: 400 dp = 1200 px, поля по 8 dp = 24 px
        assertEquals(1200, EditToolbarLogic.cardWidthPx(availablePx = 2400, maxPx = 1200, marginPx = 24))
        assertEquals(1032, EditToolbarLogic.cardWidthPx(availablePx = 1080, maxPx = 1200, marginPx = 24))
        assertEquals(0, EditToolbarLogic.cardWidthPx(availablePx = 10, maxPx = 1200, marginPx = 24))
    }

    @Test
    fun `one row without scrolling gives 48dp per button from 384dp width`() {
        assertEquals(8, EditToolbarLogic.slotCount(EditMode.FILL))
        assertEquals(7, EditToolbarLogic.slotCount(EditMode.DRAW))
        assertTrue(EditToolbarLogic.slotWidthDp(384f, EditMode.FILL) >= 48f) // Galaxy S24 Ultra за замовчуванням
        assertTrue(EditToolbarLogic.slotWidthDp(384f, EditMode.DRAW) >= 48f)
        // на вужчих екранах (360 dp) кнопка 45 dp — відоме обмеження, див. DECISIONS.md (D6)
        assertEquals(45f, EditToolbarLogic.slotWidthDp(360f, EditMode.FILL), 0.01f)
    }

    @Test
    fun `hint is shown only once`() {
        assertTrue(EditToolbarLogic.shouldShowCardHint(alreadyShown = false))
        assertFalse(EditToolbarLogic.shouldShowCardHint(alreadyShown = true))
    }

    @Test
    fun `pen is opaque and highlighter is semi-transparent with its own colour`() {
        val pen = EditToolbarLogic.inkColor(BarTool.PEN, 0x00D32F2F, 0xFFFFEB3B.toInt())
        assertEquals(0xFFD32F2F.toInt(), pen)
        val hl = EditToolbarLogic.inkColor(BarTool.HIGHLIGHTER, 0xFFD32F2F.toInt(), 0xFFFFEB3B.toInt())
        assertEquals(0x66, hl ushr 24)
        assertEquals(0xFFEB3B, hl and 0xFFFFFF)
        assertEquals(9, EditToolbarLogic.HIGHLIGHTER_PALETTE.toSet().size)
    }

    // --- гумка ------------------------------------------------------------------------------------

    private fun strokeTarget(id: String, xy: FloatArray, half: Float = 1f): HitTarget {
        var l = Float.MAX_VALUE; var t = Float.MAX_VALUE; var r = -Float.MAX_VALUE; var b = -Float.MAX_VALUE
        for (i in xy.indices step 2) {
            l = minOf(l, xy[i]); r = maxOf(r, xy[i]); t = minOf(t, xy[i + 1]); b = maxOf(b, xy[i + 1])
        }
        return HitTarget(id, RectPx(l - half, t - half, r + half, b + half), xy, half)
    }

    @Test
    fun `eraser touch on a stroke hits it, touch beside misses`() {
        val line = strokeTarget("a", floatArrayOf(0f, 100f, 200f, 100f))
        assertEquals(setOf("a"), InkEraser.hits(listOf(line), setOf("a"), 50f, 105f, 50f, 105f, 12f))
        assertTrue(InkEraser.hits(listOf(line), setOf("a"), 50f, 140f, 50f, 140f, 12f).isEmpty())
    }

    @Test
    fun `fast swipe across a thin stroke is not skipped`() {
        val vertical = strokeTarget("v", floatArrayOf(100f, 0f, 100f, 400f), half = 0.5f)
        // між подіями руху палець перескочив зі x=0 на x=300: точки самих подій штриха не торкаються
        assertEquals(setOf("v"), InkEraser.hits(listOf(vertical), setOf("v"), 0f, 200f, 300f, 200f, 12f))
    }

    @Test
    fun `eraser ignores everything that is not an ink stroke`() {
        val textRect = HitTarget("t", RectPx(0f, 0f, 200f, 50f))
        val strokeNotAllowed = strokeTarget("x", floatArrayOf(0f, 20f, 200f, 20f))
        assertTrue(InkEraser.hits(listOf(textRect, strokeNotAllowed), setOf("y"), 50f, 20f, 60f, 20f, 12f).isEmpty())
    }

    @Test
    fun `one erase gesture is one undo step and undo returns the stroke`() {
        val ink1 = PendingMarkup("p1", PlaceTool.INK, 0, 0f, 0f, "", 2f, 0xFF000000.toInt(), ink = InkPoints(floatArrayOf(0f, 0f, 10f, 10f)))
        val ink2 = ink1.copy(id = "p2")
        val text = PendingMarkup("t", PlaceTool.TEXT, 0, 0f, 0f, "Hi", 14f, 0xFF000000.toInt())
        var s = PlaceEditor.initial(emptyList())
        listOf(ink1, ink2, text).forEach { s = PlaceEditor.add(s, it) }
        s = PlaceEditor.select(s, "p1")
        val steps = s.history.size
        val erased = PlaceEditor.eraseInk(s, setOf("p1", "p2", "t"))
        assertEquals(listOf("t"), erased.items.map { it.id }) // текст гумка не чіпає
        assertNull(erased.selectedId)
        assertEquals(steps + 1, erased.history.size)
        val back = PlaceEditor.undo(erased)
        assertEquals(listOf("p1", "p2", "t"), back.items.map { it.id })
        assertEquals(listOf("t"), PlaceEditor.redo(back).items.map { it.id })
    }

    @Test
    fun `erasing nothing changes nothing`() {
        val s = PlaceEditor.add(PlaceEditor.initial(emptyList()), PendingMarkup("c", PlaceTool.CHECK, 0, 1f, 1f, "", 16f, 0))
        assertSame(s, PlaceEditor.eraseInk(s, setOf("c")))
        assertSame(s, PlaceEditor.eraseInk(s, emptySet()))
    }
}
