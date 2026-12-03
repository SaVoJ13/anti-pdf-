package com.savoj.volumpdf.ui.reader

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.net.Uri
import com.savoj.volumpdf.core.pdf.MarkupLayout
import com.savoj.volumpdf.core.pdf.PdfBoxMarkupEngine
import com.savoj.volumpdf.core.pdf.model.PageMarkup
import com.savoj.volumpdf.core.pdf.model.PdfOperationResult
import com.tom_roush.pdfbox.contentstream.operator.Operator
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.cos.COSNumber
import com.tom_roush.pdfbox.pdfparser.PDFStreamParser
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.Mockito
import java.io.File

/**
 * D6, фаза 1 — захисна сітка перед новою панеллю редагування. Для КОЖНОГО типу розмітки (текст, ✓, ✗, ручка,
 * маркер, хайлайтер, підпис, зображення): створити → виділити → перемістити → змінити розмір/колір → видалити →
 * скасувати/повторити → зберегти в PDF справжнім двигуном [PdfBoxMarkupEngine] і перевірити результат у файлі.
 * Шлях збереження той самий, що в ReaderActivity.buildSaveRequest: [PlaceMarkupLogic.toPageMarkups] → [SaveLogic.request]
 * → `applyEdits`. Тести лише читають поточну поведінку; код продукту не змінюється.
 */
class EditorRegressionTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var ctx: Context
    private lateinit var engine: PdfBoxMarkupEngine

    private val pageSize = PageSizePt(PAGE_W, PAGE_H)
    private val red = 0xFFD32F2F.toInt()
    private val blue = 0xFF1976D2.toInt()

    @Before
    fun setUp() {
        ctx = Mockito.mock(Context::class.java)
        val assets = Mockito.mock(AssetManager::class.java)
        Mockito.`when`(ctx.applicationContext).thenReturn(ctx)
        Mockito.`when`(ctx.assets).thenReturn(assets)
        Mockito.`when`(ctx.cacheDir).thenReturn(tmp.root)
        Mockito.doAnswer { inv ->
            val path = inv.getArgument<String>(0)
            if (path == MarkupLayout.FONT_ASSET_PATH) fontFile().inputStream()
            else pdfboxAsset(path) ?: throw java.io.FileNotFoundException(path)
        }.`when`(assets).open(Mockito.anyString())
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(ctx)
        engine = PdfBoxMarkupEngine { fontFile().inputStream() }
    }

    // ================================================================================================
    // Спільний сценарій редагування: однаковий для всіх типів
    // ================================================================================================

    /**
     * Створити → виділити → перемістити → розмір → колір (якщо тип має колір) → undo кожного кроку → redo →
     * видалити → undo повертає. Повертає стан після всіх кроків (об'єкт на місці, змінений).
     */
    private fun editFlow(item: PendingMarkup, newSize: Float, recolor: Boolean): PlaceEditorState {
        val id = item.id
        var s = PlaceEditor.add(PlaceEditor.initial(emptyList()), item)
        assertEquals(1, s.items.size)
        assertTrue(s.canUndo)

        // виділити
        s = PlaceEditor.select(s, id)
        assertEquals(id, s.selectedId)
        assertEquals(item.tool, s.selected?.tool)

        // перемістити
        val beforeMove = s.items.single()
        s = PlaceEditor.move(s, id, beforeMove.x + 30f, beforeMove.y + 40f, pageSize)
        val moved = s.items.single()
        assertEquals("рух ${item.tool}", beforeMove.x + 30f, moved.x, 0.01f)
        assertEquals("рух ${item.tool}", beforeMove.y + 40f, moved.y, 0.01f)
        if (item.tool == PlaceTool.INK) {
            // штрих рухається цілком: перша точка = опорна
            assertEquals(moved.x, moved.ink!!.xy[0], 0.01f)
            assertEquals(beforeMove.ink!!.xy[2] + 30f, moved.ink!!.xy[2], 0.01f)
        }

        // розмір
        s = PlaceEditor.setSize(s, id, newSize, pageSize)
        assertEquals("розмір ${item.tool}", newSize, s.items.single().sizePt, 0.01f)

        // колір
        if (recolor) {
            s = PlaceEditor.setColor(s, id, blue)
            assertEquals(blue and 0xFFFFFF, s.items.single().color and 0xFFFFFF)
            assertEquals("альфа (маркер/хайлайтер) зберігається", item.color ushr 24, s.items.single().color ushr 24)
        }
        val edited = s.items.single()
        val steps = s.history.size

        // undo кожного кроку повертає попередній стан, redo — знову змінений
        var u = s
        repeat(steps) { u = PlaceEditor.undo(u) }
        assertTrue("усе скасовано: ${item.tool}", u.items.isEmpty())
        assertFalse(u.canUndo)
        var r = u
        repeat(steps) { r = PlaceEditor.redo(r) }
        assertEquals(edited, r.items.single())
        assertFalse(r.canRedo)

        // видалити (з виділеного) і скасувати видалення
        s = PlaceEditor.select(r, id)
        val deleted = PlaceEditor.delete(s, id)
        assertTrue(deleted.items.isEmpty())
        assertNull(deleted.selectedId)
        val restored = PlaceEditor.undo(deleted)
        assertEquals(edited, restored.items.single())
        val redeleted = PlaceEditor.redo(restored)
        assertTrue(redeleted.items.isEmpty())
        return restored
    }

    // ================================================================================================
    // Тип за типом
    // ================================================================================================

    @Test
    fun `text - create, select, move, resize, recolor, background, delete, undo-redo, saved to PDF`() {
        val created = (PlaceMarkupLogic.textFromTap(
            "t1", 0, 60f, 80f, "Hello regress", 14f, red, unsupported = "", page = pageSize
        ) as TextCheck.Ok).markup
        var s = editFlow(created, newSize = 20f, recolor = true)
        s = PlaceEditor.setBgColor(s, "t1", 0xFFFFEE58.toInt())
        assertEquals(0xFFFFEE58.toInt(), s.items.single().bgColor)
        assertEquals(0, PlaceEditor.undo(s).items.single().bgColor)

        val doc = save(s.items)
        PDDocument.load(doc).use { pdf ->
            assertTrue(PDFTextStripper().getText(pdf).contains("Hello regress"))
            val page = pdf.getPage(0)
            // фон тексту: прямокутник-зображення під кожним рядком (1 рядок) + сам текст
            assertEquals(1, imageCtms(page).size)
            assertTrue(textOps(page) >= 1)
            val fill = textFillRgb(page)
            assertNotNull(fill)
            assertRgb(blue, fill!!)
            // QA Н-1: розмір шрифту й положення після руху/зміни розміру доходять до PDF
            val first = textPositions(pdf).first()
            val item = s.items.single()
            assertEquals(20f, first.fontSizeInPt, 0.5f)
            assertEquals(item.x, first.xDirAdj, 1f)
            assertEquals(item.y + MarkupLayout.TEXT_ASCENT_RATIO * 20f, first.yDirAdj, 1f)
        }
    }

    @Test
    fun `check mark - full edit flow and saved as one polyline of 3 points`() {
        val created = PlaceMarkupLogic.markFromTap("c1", PlaceTool.CHECK, 0, 100f, 100f, 16f, red)
        val s = editFlow(created, newSize = 24f, recolor = true)
        // ✓ ↔ ✗ із виділення — окремий крок скасування
        val toggled = PlaceEditor.toggleMarkKind(s, "c1")
        assertEquals(PlaceTool.CROSS, toggled.items.single().tool)
        assertEquals(PlaceTool.CHECK, PlaceEditor.undo(toggled).items.single().tool)

        PDDocument.load(save(s.items)).use { pdf ->
            val strokes = strokes(pdf.getPage(0))
            assertEquals(1, strokes.size)
            assertEquals(3, strokes[0].vertices.size)
            assertRgb(blue, strokes[0].rgb)
            assertEquals(MarkupLayout.MARK_STROKE_RATIO * 24f, strokes[0].width, 0.01f)
            // центр позначки: (100+30, 100+40) у видимих координатах; PDF y догори
            val xs = strokes[0].vertices.map { it.first }
            assertTrue(xs.min() > 130f - 12f && xs.max() < 130f + 12f)
        }
    }

    @Test
    fun `cross mark - full edit flow and saved as two lines`() {
        val created = PlaceMarkupLogic.markFromTap("x1", PlaceTool.CROSS, 0, 200f, 300f, 16f, red)
        val s = editFlow(created, newSize = 30f, recolor = true)
        PDDocument.load(save(s.items)).use { pdf ->
            val strokes = strokes(pdf.getPage(0))
            assertEquals(2, strokes.size)
            strokes.forEach {
                assertRgb(blue, it.rgb)
                assertEquals(2, it.vertices.size)
                assertEquals(MarkupLayout.MARK_STROKE_RATIO * 30f, it.width, 0.01f) // QA Н-1: товщина ✗
                // центр ✗ після руху: (230, 340) видимих → PDF y = 800 − 340
                it.vertices.forEach { (vx, vy) ->
                    assertTrue(vx in 230f - 15f..230f + 15f)
                    assertTrue(vy in PAGE_H - 340f - 15f..PAGE_H - 340f + 15f)
                }
            }
        }
    }

    @Test
    fun `pen stroke - full edit flow, opaque, width kept in PDF`() {
        val created = ink("p1", InkPreset.PEN)
        val s = editFlow(created, newSize = 3f, recolor = true)
        PDDocument.load(save(s.items)).use { pdf ->
            val st = strokes(pdf.getPage(0)).single()
            assertEquals(3f, st.width, 0.01f)
            assertRgb(blue, st.rgb)
            assertEquals(1f, st.alpha, 0.01f)
            // QA Н-1: положення ручки після руху (+30, +40): перша точка (130, 440) → PDF (130, 800 − 440)
            assertEquals(130f, st.vertices.first().first, 0.5f)
            assertEquals(PAGE_H - 440f, st.vertices.first().second, 0.5f)
        }
    }

    @Test
    fun `marker stroke - full edit flow, opaque wide stroke`() {
        val created = ink("m1", InkPreset.MARKER)
        assertEquals(5f, created.sizePt, 0f)
        val s = editFlow(created, newSize = 8f, recolor = true)
        PDDocument.load(save(s.items)).use { pdf ->
            val st = strokes(pdf.getPage(0)).single()
            assertEquals(8f, st.width, 0.01f)
            assertEquals(1f, st.alpha, 0.01f)
            assertRgb(blue, st.rgb) // QA Н-1: колір маркера
        }
    }

    @Test
    fun `highlighter stroke - full edit flow, semi-transparent in PDF`() {
        val created = ink("h1", InkPreset.HIGHLIGHTER)
        assertEquals(0x66, created.color ushr 24)
        val s = editFlow(created, newSize = 16f, recolor = true)
        PDDocument.load(save(s.items)).use { pdf ->
            val st = strokes(pdf.getPage(0)).single()
            assertEquals(16f, st.width, 0.01f)
            assertEquals(0x66 / 255f, st.alpha, 0.02f)
            assertRgb(blue, st.rgb)
        }
    }

    @Test
    fun `ink preset change on a selected stroke is one undo step`() {
        var s = PlaceEditor.add(PlaceEditor.initial(emptyList()), ink("i", InkPreset.PEN))
        s = PlaceEditor.setInkStyle(s, "i", InkPreset.HIGHLIGHTER.widthPt, InkPreset.HIGHLIGHTER.alpha)
        assertEquals(0x66, s.items.single().color ushr 24)
        assertEquals(12f, s.items.single().sizePt, 0f)
        val back = PlaceEditor.undo(s).items.single()
        assertEquals(0xFF, back.color ushr 24)
        assertEquals(2f, back.sizePt, 0f)
    }

    @Test
    fun `signature - full edit flow (no colour), saved as image of the right size`() {
        val created = PlaceMarkupLogic.signatureFromTap("s1", 0, 100f, 200f, 300, 100, 120f, pageSize)!!
        val s = editFlow(created, newSize = 180f, recolor = false)
        val item = s.items.single()
        PDDocument.load(save(s.items)).use { pdf ->
            val ctm = imageCtms(pdf.getPage(0)).single()
            assertEquals(180f, ctm[0], 0.5f) // ширина
            assertEquals(60f, ctm[3], 0.5f) // висота = ширина × 100/300
            assertEquals(item.x, ctm[4], 0.5f)
            assertEquals(PAGE_H - item.y - 60f, ctm[5], 0.5f)
        }
    }

    @Test
    fun `image - full edit flow, rotate and fit to page, saved as image`() {
        val created = PlaceMarkupLogic.imageFromTap("img", 0, 50f, 50f, 400, 200, page = pageSize)!!
        var s = editFlow(created, newSize = 200f, recolor = false)
        s = PlaceEditor.rotate(s, "img", 90, pageSize)
        assertEquals(90, s.items.single().rotationDeg)
        assertEquals(0, PlaceEditor.undo(s).items.single().rotationDeg)
        s = PlaceEditor.fitToPage(s, "img", pageSize)
        val fit = s.items.single()
        assertTrue(fit.sizePt <= PAGE_W + 0.5f && fit.sizePt * fit.aspect <= PAGE_H + 0.5f)
        PDDocument.load(save(s.items)).use { pdf ->
            val ctm = imageCtms(pdf.getPage(0)).single()
            assertEquals(fit.sizePt, ctm[0], 0.5f)
            assertEquals(fit.sizePt * fit.aspect, ctm[3], 0.5f)
        }
    }

    // ================================================================================================
    // Усе разом: кілька типів на кількох сторінках, порядок і відсутність втрат
    // ================================================================================================

    @Test
    fun `all eight types together survive one save without losses`() {
        val items = listOf(
            (PlaceMarkupLogic.textFromTap("t", 0, 40f, 40f, "Alpha", 14f, red, "", pageSize) as TextCheck.Ok).markup,
            PlaceMarkupLogic.markFromTap("c", PlaceTool.CHECK, 0, 100f, 300f, 16f, red),
            PlaceMarkupLogic.markFromTap("x", PlaceTool.CROSS, 0, 140f, 300f, 16f, red),
            ink("p", InkPreset.PEN),
            ink("m", InkPreset.MARKER, page = 1),
            ink("h", InkPreset.HIGHLIGHTER, page = 1),
            PlaceMarkupLogic.signatureFromTap("s", 1, 100f, 500f, 200, 100, 120f, pageSize)!!,
            PlaceMarkupLogic.imageFromTap("i", 0, 300f, 500f, 100, 100, 100f, pageSize)!!
        )
        var s = PlaceEditor.initial(emptyList())
        items.forEach { s = PlaceEditor.add(s, it) }
        assertEquals(8, s.history.size)
        PDDocument.load(save(s.items, pages = 2)).use { pdf ->
            val p0 = pdf.getPage(0)
            val p1 = pdf.getPage(1)
            assertTrue(PDFTextStripper().also { it.startPage = 1; it.endPage = 1 }.getText(pdf).contains("Alpha"))
            assertEquals(1 + 2 + 1, strokes(p0).size) // ✓(1) + ✗(2) + ручка(1)
            assertEquals(2, strokes(p1).size) // маркер + хайлайтер
            assertEquals(1, imageCtms(p0).size) // зображення
            assertEquals(1, imageCtms(p1).size) // підпис
        }
    }

    @Test
    fun `undo after save-reset is impossible and reset clears selection`() {
        var s = PlaceEditor.add(PlaceEditor.initial(emptyList()), ink("p", InkPreset.PEN))
        s = PlaceEditor.select(s, "p")
        val r = PlaceEditor.reset()
        assertTrue(r.items.isEmpty())
        assertNull(r.selectedId)
        assertFalse(r.canUndo)
        assertFalse(r.canRedo)
        assertTrue(s.canUndo)
    }

    // ================================================================================================
    // Допоміжне
    // ================================================================================================

    private fun ink(id: String, preset: InkPreset, page: Int = 0): PendingMarkup {
        val color = ((preset.alpha and 0xFF) shl 24) or (red and 0xFFFFFF)
        return PlaceMarkupLogic.inkFromStroke(
            id, page, floatArrayOf(100f, 400f, 150f, 420f, 200f, 410f, 260f, 450f), preset.widthPt, color, pageSize
        )!!
    }

    /** Той самий шлях, що ReaderActivity.buildSaveRequest → runSave; повертає файл результату. */
    private fun save(items: List<PendingMarkup>, pages: Int = 1): File {
        val src = tmp.newFile("src-${System.nanoTime()}.pdf")
        PDDocument().use { d ->
            repeat(pages) { d.addPage(PDPage(PDRectangle(PAGE_W, PAGE_H))) }
            d.save(src)
        }
        val dst = tmp.newFile("dst-${System.nanoTime()}.pdf")
        val bmp = mockBitmap()
        val request = SaveLogic.request(
            items.flatMap { item ->
                PlaceMarkupLogic.toPageMarkups(
                    p = item,
                    signatureBitmap = { bmp },
                    measureTextWidthPt = null,
                    bgBitmapFactory = { mockBitmap() }
                )
            },
            emptyList(), emptyMap()
        )
        val result = runBlocking {
            engine.applyEdits(ctx, uri(src), request.markups, request.formUpdates, uri(dst))
        }
        assertTrue("збереження: $result", result is PdfOperationResult.Success)
        return dst
    }

    private fun assertRgb(expectedArgb: Int, rgb: FloatArray) {
        assertEquals(((expectedArgb shr 16) and 0xFF) / 255f, rgb[0], 0.01f)
        assertEquals(((expectedArgb shr 8) and 0xFF) / 255f, rgb[1], 0.01f)
        assertEquals((expectedArgb and 0xFF) / 255f, rgb[2], 0.01f)
    }

    private fun fontFile(): File {
        val candidates = listOf(
            File("../core-pdf/src/main/assets/fonts/Roboto-Regular.ttf"),
            File("core-pdf/src/main/assets/fonts/Roboto-Regular.ttf")
        )
        return candidates.firstOrNull { it.exists() } ?: error("Немає Roboto-Regular.ttf")
    }

    private fun pdfboxAsset(path: String): java.io.InputStream? {
        javaClass.classLoader?.getResourceAsStream(path)?.let { return it }
        javaClass.classLoader?.getResourceAsStream("assets/$path")?.let { return it }
        val dir = File(System.getProperty("user.home"), ".gradle/caches/modules-2/files-2.1/com.tom-roush/pdfbox-android/2.0.27.0")
        val aar = dir.takeIf { it.exists() }?.walkTopDown()
            ?.firstOrNull { it.name.endsWith(".aar") && it.name.contains("pdfbox") } ?: return null
        java.util.zip.ZipFile(aar).use { zip ->
            val e = zip.getEntry("assets/$path") ?: zip.getEntry(path) ?: return null
            return java.io.ByteArrayInputStream(zip.getInputStream(e).use { it.readBytes() })
        }
    }

    private fun uri(file: File): Uri {
        val u = Mockito.mock(Uri::class.java)
        Mockito.`when`(u.scheme).thenReturn("file")
        Mockito.`when`(u.path).thenReturn(file.absolutePath)
        Mockito.`when`(u.toString()).thenReturn("file://${file.absolutePath}")
        return u
    }

    private fun mockBitmap(): Bitmap {
        val bmp = Mockito.mock(Bitmap::class.java)
        Mockito.`when`(bmp.width).thenReturn(10)
        Mockito.`when`(bmp.height).thenReturn(10)
        Mockito.`when`(bmp.config).thenReturn(Bitmap.Config.ARGB_8888)
        Mockito.`when`(bmp.hasAlpha()).thenReturn(false)
        Mockito.doAnswer { inv -> inv.getArgument<IntArray>(0).fill(0xFF0000FF.toInt()); null }
            .`when`(bmp).getPixels(any(IntArray::class.java), anyInt(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt())
        return bmp
    }

    private data class Stroke(val vertices: List<Pair<Float, Float>>, val width: Float, val rgb: FloatArray, val alpha: Float)

    /** Мінімальний інтерпретатор потоку вмісту (як MarkupTestSupport у core-pdf): штрихи з товщиною, кольором і альфою. */
    private fun strokes(page: PDPage): List<Stroke> {
        class St(var w: Float, var rgb: FloatArray, var alpha: Float) { fun copy() = St(w, rgb.copyOf(), alpha) }
        var st = St(1f, floatArrayOf(0f, 0f, 0f), 1f)
        val stack = ArrayDeque<St>()
        val out = ArrayList<Stroke>()
        val verts = ArrayList<Pair<Float, Float>>()
        val ops = ArrayList<com.tom_roush.pdfbox.cos.COSBase>()
        fun num(i: Int) = (ops[i] as COSNumber).floatValue()
        for (t in PDFStreamParser(page).also { it.parse() }.tokens) {
            if (t !is Operator) { ops.add(t as com.tom_roush.pdfbox.cos.COSBase); continue }
            when (t.name) {
                "q" -> stack.addLast(st.copy())
                "Q" -> if (stack.isNotEmpty()) st = stack.removeLast()
                "w" -> st.w = num(0)
                "RG" -> st.rgb = floatArrayOf(num(0), num(1), num(2))
                "gs" -> page.resources.getExtGState(ops[0] as COSName).strokingAlphaConstant?.let { st.alpha = it }
                "m" -> { verts.clear(); verts.add(num(0) to num(1)) }
                "l" -> verts.add(num(0) to num(1))
                "c" -> verts.add(num(4) to num(5))
                "S" -> { out.add(Stroke(ArrayList(verts), st.w, st.rgb.copyOf(), st.alpha)); verts.clear() }
                "f", "F", "f*", "n", "B", "b" -> verts.clear()
            }
            ops.clear()
        }
        return out
    }

    /** Матриці CTM кожного «Do» (зображення: підпис, вставлене зображення, фон тексту). */
    private fun imageCtms(page: PDPage): List<FloatArray> {
        var ctm = floatArrayOf(1f, 0f, 0f, 1f, 0f, 0f)
        val stack = ArrayDeque<FloatArray>()
        val operands = ArrayList<Any>()
        val out = ArrayList<FloatArray>()
        for (t in PDFStreamParser(page).also { it.parse() }.tokens) {
            if (t is Operator) {
                when (t.name) {
                    "q" -> stack.addLast(ctm.copyOf())
                    "Q" -> if (stack.isNotEmpty()) ctm = stack.removeLast()
                    "cm" -> {
                        val n = operands.map { (it as COSNumber).floatValue() }
                        val a = n[0]; val b = n[1]; val c = n[2]; val d = n[3]; val e = n[4]; val f = n[5]
                        ctm = floatArrayOf(
                            a * ctm[0] + b * ctm[2], a * ctm[1] + b * ctm[3],
                            c * ctm[0] + d * ctm[2], c * ctm[1] + d * ctm[3],
                            e * ctm[0] + f * ctm[2] + ctm[4], e * ctm[1] + f * ctm[3] + ctm[5]
                        )
                    }
                    "Do" -> out += ctm.copyOf()
                }
                operands.clear()
            } else operands.add(t)
        }
        return out
    }

    private fun textPositions(doc: PDDocument): List<com.tom_roush.pdfbox.text.TextPosition> {
        val all = ArrayList<com.tom_roush.pdfbox.text.TextPosition>()
        val stripper = object : PDFTextStripper() {
            override fun writeString(string: String, textPositions: MutableList<com.tom_roush.pdfbox.text.TextPosition>) {
                all.addAll(textPositions)
                super.writeString(string, textPositions)
            }
        }
        stripper.getText(doc)
        return all.filter { !it.unicode.isBlank() }
    }

    private fun textOps(page: PDPage): Int =
        PDFStreamParser(page).also { it.parse() }.tokens.count { it is Operator && (it.name == "Tj" || it.name == "TJ") }

    /** Колір заливки (rg) усередині останнього BT…ET — колір тексту. */
    private fun textFillRgb(page: PDPage): FloatArray? {
        val ops = ArrayList<Any>()
        var inText = false
        var rgb: FloatArray? = null
        for (t in PDFStreamParser(page).also { it.parse() }.tokens) {
            if (t is Operator) {
                when (t.name) {
                    "BT" -> inText = true
                    "ET" -> inText = false
                    "rg" -> if (inText) rgb = ops.map { (it as COSNumber).floatValue() }.toFloatArray()
                }
                ops.clear()
            } else ops.add(t)
        }
        return rgb
    }

    private companion object {
        const val PAGE_W = 600f
        const val PAGE_H = 800f
    }
}
