package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class SignatureStrokesTest {

    /** Малює один штрих точками (x, y підряд) на полі [w]×[h]. */
    private fun SignatureStrokes.draw(w: Int, h: Int, vararg xy: Float) {
        assertTrue(beginStroke(xy[0], xy[1], w, h))
        var i = 2
        while (i + 1 < xy.size) {
            addPoint(xy[i], xy[i + 1], w, h)
            i += 2
        }
        endStroke()
    }

    private fun SignatureStrokes.allOn(w: Int, h: Int): FloatArray =
        (0 until strokeCount).map { toView(stroke(it), w, h) }.fold(FloatArray(0)) { a, b -> a + b }

    private fun assertAllInside(xy: FloatArray, w: Int, h: Int) {
        for (k in xy.indices) {
            val max = if (k % 2 == 0) w else h
            assertTrue("point $k = ${xy[k]} outside 0..$max", xy[k] >= -0.01f && xy[k] <= max + 0.01f)
        }
    }

    private fun side(xy: FloatArray, a: Int, b: Int): Float {
        val dx = xy[b * 2] - xy[a * 2]
        val dy = xy[b * 2 + 1] - xy[a * 2 + 1]
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    private val square = floatArrayOf(100f, 60f, 160f, 60f, 160f, 120f, 100f, 120f)

    @Test
    fun squareStaysSquareAfterWidening() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        val wide = m.allOn(800, 220)
        val s = (0 until 4).map { side(wide, it, (it + 1) % 4) }
        s.forEach { assertEquals(s[0], it, 0.01f) }
        // Висота та сама: масштаб 1, підпис зсунуто до центру поля, а не розтягнуто.
        assertEquals(60f, s[0], 0.01f)
        assertEquals(100f + 220f, wide[0], 0.01f)
        assertEquals(60f, wide[1], 0.01f)
        assertAllInside(wide, 800, 220)
    }

    @Test
    fun squareStaysSquareBackAndForth() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        m.onResize(800, 220)
        m.onResize(360, 220)
        val back = m.allOn(360, 220)
        for (k in square.indices) assertEquals(square[k], back[k], 0.01f)
    }

    @Test
    fun rotationThereAndBackKeepsPointsWithinOnePixel() {
        val rnd = Random(42)
        val m = SignatureStrokes()
        val pw = 1008
        val ph = 578
        m.onResize(pw, ph)
        val drawn = mutableListOf<FloatArray>()
        repeat(5) {
            val xy = FloatArray(40) { k -> if (k % 2 == 0) rnd.nextFloat() * pw else rnd.nextFloat() * ph }
            m.draw(pw, ph, *xy)
            drawn += xy
        }
        for ((w, h) in listOf(2208 to 640, 1800 to 900, 500 to 300, 2208 to 640)) {
            m.onResize(w, h)
            assertAllInside(m.allOn(w, h), w, h)
        }
        m.onResize(pw, ph)
        for (i in drawn.indices) {
            val back = m.toView(m.stroke(i), pw, ph)
            for (k in back.indices) assertTrue(abs(back[k] - drawn[i][k]) <= 1f)
        }
    }

    @Test
    fun fitThenInverseRoundTripWithinOnePixel() {
        // Пряме й обернене перетворення для пар портрет/ландшафт: кожна точка повертається з похибкою ≤ 1 px.
        val rnd = Random(7)
        val sizes = listOf(360 to 220, 800 to 220, 1008 to 578, 2208 to 640, 1 to 1, 1440 to 3088, 3088 to 400)
        for ((w0, h0) in sizes) for ((w, h) in sizes) {
            val f = SignatureStrokes.fit(w0, h0, w, h)
            repeat(50) {
                val x = rnd.nextFloat() * w0
                val y = rnd.nextFloat() * h0
                assertTrue(abs(f.invX(f.x(x)) - x) <= 1f)
                assertTrue(abs(f.invY(f.y(y)) - y) <= 1f)
                assertTrue(f.x(x) >= -0.01f && f.x(x) <= w + 0.01f)
                assertTrue(f.y(y) >= -0.01f && f.y(y) <= h + 0.01f)
            }
        }
    }

    @Test
    fun pointAddedOnRotatedFieldMapsBackToReference() {
        // Штрих почато в портреті, поле змінило розмір посеред штриха: точка переводиться назад в опорні координати.
        val m = SignatureStrokes()
        m.onResize(360, 220)
        assertTrue(m.beginStroke(100f, 100f, 360, 220))
        // 360x220 -> 800x440: масштаб 2, зсув x 40.
        assertTrue(m.addPoint(40f + 2f * 150f, 2f * 50f, 800, 440))
        val last = m.currentLast()!!
        assertEquals(150f, last[0], 0.01f)
        assertEquals(50f, last[1], 0.01f)
        // Поза полем після оберненого перетворення — притискається до опорного поля.
        assertTrue(m.addPoint(1f, 439f, 800, 440))
        val edge = m.currentLast()!!
        assertEquals(0f, edge[0], 0f)
        assertEquals(219.5f, edge[1], 0.01f)
        m.endStroke()
        assertAllInside(m.stroke(0), 360, 220)
    }

    @Test
    fun edgePointsSurviveRebaseAndRestore() {
        // Н-6 QA: 200x574 -> 200x383 дає зсув ≈ -1.5e-5; крайня точка не має ставати від'ємною й губити стан.
        val m = SignatureStrokes()
        m.onResize(200, 574)
        m.draw(200, 574, -10f, -10f, 210f, 600f, 0f, 0f)
        m.onResize(200, 383)
        m.draw(200, 383, 10f, 10f, 20f, 20f) // новий штрих переводить усе в 200x383
        val all = m.allOn(200, 383)
        for (v in all) assertTrue(v >= 0f)
        assertAllInside(all, 200, 383)
        val r = SignatureStrokes()
        assertTrue(r.restore(m.toState(20_000)))
        assertEquals(2, r.strokeCount)
        // Невелика похибка за краєм у збереженому стані притискається, а не відкидає підпис.
        assertTrue(r.restore(SignatureStrokes.State(200, 383, intArrayOf(1), floatArrayOf(-0.00002f, 383.00002f))))
        assertEquals(0f, r.stroke(0)[0], 0f)
        assertEquals(383f, r.stroke(0)[1], 0f)
    }

    @Test
    fun fitUsesSmallerScaleAndCenters() {
        val f = SignatureStrokes.fit(360, 220, 800, 440)
        assertEquals(2f, f.scale, 1e-6f)
        assertEquals(40f, f.dx, 1e-4f)
        assertEquals(0f, f.dy, 1e-4f)
        val g = SignatureStrokes.fit(800, 220, 360, 220)
        assertEquals(0.45f, g.scale, 1e-6f)
        assertEquals(0f, g.dx, 1e-4f)
        assertEquals((220f - 220f * 0.45f) / 2f, g.dy, 1e-4f)
    }

    @Test
    fun zeroSizesAreIdentityAndIgnored() {
        listOf(
            SignatureStrokes.fit(0, 220, 800, 220),
            SignatureStrokes.fit(360, 0, 800, 220),
            SignatureStrokes.fit(360, 220, 0, 220),
            SignatureStrokes.fit(360, 220, 800, -1),
        ).forEach {
            assertEquals(1f, it.scale, 0f)
            assertEquals(0f, it.dx, 0f)
            assertEquals(0f, it.dy, 0f)
        }
        val m = SignatureStrokes()
        m.onResize(0, 0)
        assertEquals(0, m.refWidth)
        assertFalse(m.beginStroke(10f, 10f, 0, 0))
        assertTrue(m.isEmpty())
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        m.onResize(0, 0) // поле тимчасово без розміру: опорний розмір не губиться
        assertEquals(360, m.refWidth)
        assertEquals(220, m.refHeight)
        val same = m.allOn(0, 0)
        for (k in square.indices) assertEquals(square[k], same[k], 0f)
    }

    @Test
    fun emptySignature() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        assertTrue(m.isEmpty())
        assertEquals(0, m.strokeCount)
        assertNull(m.toState(20_000))
        m.onResize(800, 220) // поки порожньо, опорним стає новий розмір
        assertEquals(800, m.refWidth)
        assertEquals(0, m.allOn(800, 220).size)
        assertFalse(m.addPoint(1f, 1f, 800, 220)) // без beginStroke нічого не додається
        m.endStroke()
        assertTrue(m.isEmpty())
    }

    @Test
    fun drawingAfterResizeRebasesWithoutDistortion() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        m.onResize(800, 220)
        // Новий штрих на широкому полі: старий підпис переходить у нього (по центру) і поле стає опорним.
        m.draw(800, 220, 700f, 20f, 780f, 200f)
        assertEquals(800, m.refWidth)
        assertEquals(320f, m.stroke(0)[0], 0.01f)
        assertEquals(700f, m.stroke(1)[0], 0.01f)
        // Назад у вузьке поле: усе зменшується однаково й лишається в межах; квадрат — квадрат.
        m.onResize(360, 220)
        val narrow = m.allOn(360, 220)
        assertAllInside(narrow, 360, 220)
        val q = m.toView(m.stroke(0), 360, 220)
        val s = (0 until 4).map { side(q, it, (it + 1) % 4) }
        s.forEach { assertEquals(s[0], it, 0.01f) }
        assertEquals(60f * 0.45f, s[0], 0.01f)
    }

    @Test
    fun pointsOutsideFieldAreClamped() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, -50f, 10f, 400f, 300f, 100f, -5f)
        val xy = m.stroke(0)
        assertAllInside(xy, 360, 220)
        assertEquals(0f, xy[0], 0f)
        assertEquals(360f, xy[2], 0f)
        assertEquals(220f, xy[3], 0f)
        assertEquals(0f, xy[5], 0f)
    }

    @Test
    fun cancelAndClear() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.beginStroke(1f, 1f, 360, 220)
        assertTrue(m.hasCurrent)
        assertFalse(m.isEmpty())
        m.cancelStroke()
        assertTrue(m.isEmpty())
        m.draw(360, 220, *square)
        m.clear()
        assertTrue(m.isEmpty())
    }

    @Test
    fun stateRoundTrip() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        m.draw(360, 220, 10f, 10f, 20f, 30f)
        m.beginStroke(5f, 5f, 360, 220) // незавершений штрих не зберігається
        val s = m.toState(20_000)!!
        assertEquals(360, s.refWidth)
        assertEquals(220, s.refHeight)
        assertEquals(listOf(4, 2), s.counts.toList())
        val r = SignatureStrokes()
        assertTrue(r.restore(s))
        r.onResize(800, 220) // відновлене не стає порожнім, опорний розмір не змінюється
        assertEquals(360, r.refWidth)
        assertEquals(2, r.strokeCount)
        val back = r.toView(r.stroke(0), 360, 220)
        for (k in square.indices) assertEquals(square[k], back[k], 0f)
        assertNull(m.toState(5)) // 6 точок > межі: не зберігається
    }

    @Test
    fun invalidOrOldStateIgnored() {
        val m = SignatureStrokes()
        m.onResize(360, 220)
        m.draw(360, 220, *square)
        val bad = listOf(
            null,
            SignatureStrokes.State(0, 220, intArrayOf(1), floatArrayOf(1f, 1f)),
            SignatureStrokes.State(360, 220, intArrayOf(), floatArrayOf()),
            SignatureStrokes.State(360, 220, intArrayOf(0), floatArrayOf()),
            SignatureStrokes.State(360, 220, intArrayOf(2), floatArrayOf(1f, 1f)),
            SignatureStrokes.State(360, 220, intArrayOf(1), floatArrayOf(Float.NaN, 1f)),
            SignatureStrokes.State(360, 220, intArrayOf(1), floatArrayOf(400f, 1f)),
            // Старий формат (частки 0..1) без опорного розміру сюди не потрапляє; навіть якщо так — точки в межах.
        )
        for (s in bad) assertFalse(m.restore(s))
        // Після відхилених спроб намальоване не змінилось.
        assertEquals(1, m.strokeCount)
        assertEquals(360, m.refWidth)
        val same = m.stroke(0)
        for (k in square.indices) assertEquals(square[k], same[k], 0f)
    }
}
