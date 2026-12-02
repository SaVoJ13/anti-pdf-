package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.round

/**
 * Нічна тема зберігає відтінок: інверсія світлості + поворот відтінку на 180°.
 * Сірі мають лишатися ТОЧНО як зі старою матрицею (-0.82 * c + 225 на кожен канал).
 */
class ReadingThemeNightHueTest {

    /** Стара нічна матриця (до зміни), порахована вручну: кожен канал окремо. */
    private fun oldNight(c: Int): Int = round(-0.82f * c + 225f).toInt().coerceIn(0, 255)

    private fun night(r: Int, g: Int, b: Int) = ReadingThemeLogic.transformRgb(ReadingTheme.NIGHT, r, g, b)

    /** Відтінок у градусах 0..360 (HSV); для сірого — null. */
    private fun hue(r: Int, g: Int, b: Int): Double? {
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val d = (max - min).toDouble()
        if (d == 0.0) return null
        val h = when (max) {
            r -> 60.0 * (((g - b) / d) % 6.0)
            g -> 60.0 * ((b - r) / d + 2.0)
            else -> 60.0 * ((r - g) / d + 4.0)
        }
        return (h + 360.0) % 360.0
    }

    private fun hueDistance(a: Double, b: Double): Double {
        val d = abs(a - b) % 360.0
        return if (d > 180.0) 360.0 - d else d
    }

    private fun assertHueKept(name: String, r: Int, g: Int, b: Int, toleranceDeg: Double = 15.0) {
        val src = hue(r, g, b)!!
        val out = night(r, g, b)
        val dst = hue(out.first, out.second, out.third)
        assertTrue("$name: після нічної теми вийшов сірий $out", dst != null)
        val dist = hueDistance(src, dst!!)
        assertTrue("$name: відтінок $src° -> $dst° (різниця $dist°, $out)", dist <= toleranceDeg)
    }

    @Test
    fun `neutral colors are the same as with the old night matrix (a)`() {
        for (v in 0..255) {
            val out = night(v, v, v)
            val expected = oldNight(v)
            assertTrue("сірий $v: $out, старе $expected", abs(out.first - expected) <= 1)
            assertTrue("сірий $v: $out, старе $expected", abs(out.second - expected) <= 1)
            assertTrue("сірий $v: $out, старе $expected", abs(out.third - expected) <= 1)
            // сірий лишається сірим (без кольорового відтінку)
            assertTrue("сірий $v став кольоровим: $out", abs(out.first - out.second) <= 1 && abs(out.second - out.third) <= 1)
        }
        // Білий аркуш і чорний текст — точні значення, як раніше (#101010 і #E1E1E1)
        assertEquals(Triple(16, 16, 16), night(255, 255, 255))
        assertEquals(Triple(225, 225, 225), night(0, 0, 0))
    }

    @Test
    fun `indigo heading 3949AB stays blue in night theme (b)`() {
        assertHueKept("#3949AB", 0x39, 0x49, 0xAB)
        val out = night(0x39, 0x49, 0xAB)
        // синій лишається найсильнішим каналом, а не стає жовтим (R і G над B)
        assertTrue("індиго має лишитися синім: $out", out.third > out.first && out.third > out.second)
    }

    @Test
    fun `red stays red and green stays green (c)`() {
        assertHueKept("червоний", 255, 0, 0)
        assertHueKept("темно-червоний", 180, 30, 30)
        assertHueKept("зелений", 0, 255, 0)
        assertHueKept("темно-зелений", 30, 140, 50)
        assertHueKept("блакитне небо", 135, 206, 235)
    }

    @Test
    fun `channels are clamped to 0 to 255 like ColorMatrixColorFilter (d)`() {
        val m = ReadingThemeLogic.matrixForTheme(ReadingTheme.NIGHT)!!
        // Без обрізання нічна матриця справді виходить за межі (тест не порожній):
        // червоний дає R > 255, зелений дає R < 0.
        assertTrue(m[0] * 255 + m[4] > 255f)
        assertTrue(m[1] * 255 + m[4] < 0f)
        val levels = listOf(0, 1, 37, 64, 128, 191, 230, 254, 255)
        for (r in levels) for (g in levels) for (b in levels) {
            val out = night(r, g, b)
            fun raw(row: Int) = m[row * 5] * r + m[row * 5 + 1] * g + m[row * 5 + 2] * b + m[row * 5 + 4]
            val expected = Triple(
                round(raw(0)).toInt().coerceIn(0, 255),
                round(raw(1)).toInt().coerceIn(0, 255),
                round(raw(2)).toInt().coerceIn(0, 255),
            )
            assertEquals("($r,$g,$b)", expected, out)
            listOf(out.first, out.second, out.third).forEach { assertTrue("($r,$g,$b) -> $out", it in 0..255) }
        }
    }

    @Test
    fun `day and sepia are unchanged and night background preimage is the same grey`() {
        assertNull(ReadingThemeLogic.matrixForTheme(ReadingTheme.DAY))
        assertEquals(Triple(245, 236, 215), ReadingThemeLogic.transformRgb(ReadingTheme.SEPIA, 255, 255, 255))
        assertEquals(Triple(45, 34, 20), ReadingThemeLogic.transformRgb(ReadingTheme.SEPIA, 0, 0, 0))
        assertEquals(0xFF121212.toInt(), ReadingThemeLogic.containerBackgroundColor(ReadingTheme.NIGHT))
        // Стара діагональна формула: round((18 - 225) / -0.82) = 252 -> #FCFCFC
        assertEquals(0xFFFCFCFC.toInt(), ReadingThemeLogic.filteredBackgroundPreimage(ReadingTheme.NIGHT))
        // Сепія: прообраз той самий, що давала стара покананальна формула
        val sepiaPre = ReadingThemeLogic.filteredBackgroundPreimage(ReadingTheme.SEPIA)
        val bg = ReadingThemeLogic.containerBackgroundColor(ReadingTheme.SEPIA)
        fun oldCh(shift: Int, scale: Float, offset: Float) =
            round((((bg shr shift) and 0xFF) - offset) / scale).toInt().coerceIn(0, 255)
        val oldSepia = (0xFF shl 24) or (oldCh(16, 0.784f, 45f) shl 16) or (oldCh(8, 0.792f, 34f) shl 8) or oldCh(0, 0.765f, 20f)
        assertEquals(oldSepia, sepiaPre)
    }
}
