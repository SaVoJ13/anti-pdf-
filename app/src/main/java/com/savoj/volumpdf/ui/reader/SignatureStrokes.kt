package com.savoj.volumpdf.ui.reader

import kotlin.math.min

/**
 * Штрихи підпису без Android (чиста геометрія, покрита юніт-тестами).
 *
 * Точки зберігаються в пікселях «опорного» розміру поля [refWidth]×[refHeight] — того, де їх намалювали.
 * На поле іншого розміру (поворот екрана) вони виводяться через [fit]: однаковий масштаб по обох осях
 * (менший із w/w0 і h/h0) і центрування, тож пропорції літер не змінюються і підпис не виходить за межі поля.
 * Опорний розмір не змінюється від самого повороту: поворот туди й назад повертає ті самі точки.
 * Якщо почати новий штрих на полі іншого розміру, усе намальоване спершу переводиться в цей розмір
 * ([beginStroke]), і він стає опорним: нові штрихи лягають у все поле.
 */
class SignatureStrokes {

    /** Перетворення опорних координат у координати поля: x' = x·scale + dx, y' = y·scale + dy. */
    class Fit(val scale: Float, val dx: Float, val dy: Float) {
        fun x(v: Float): Float = v * scale + dx
        fun y(v: Float): Float = v * scale + dy
        fun invX(v: Float): Float = (v - dx) / scale
        fun invY(v: Float): Float = (v - dy) / scale
    }

    /** Збережений стан: опорний розмір, кількість точок у кожному штриху і всі точки підряд (x, y). */
    class State(val refWidth: Int, val refHeight: Int, val counts: IntArray, val xy: FloatArray)

    var refWidth: Int = 0
        private set
    var refHeight: Int = 0
        private set

    /** Завершені штрихи; кожен — масив x, y підряд в опорних координатах. */
    private val done = ArrayList<FloatArray>()
    private var current: FloatList? = null

    val strokeCount: Int get() = done.size
    val hasCurrent: Boolean get() = current != null
    fun isEmpty(): Boolean = done.isEmpty() && current == null

    /** Точки завершеного штриха [i] в опорних координатах (копія). */
    fun stroke(i: Int): FloatArray = done[i].copyOf()

    /** Точки поточного (ще не завершеного) штриха або null. */
    fun currentStroke(): FloatArray? = current?.toArray()

    /** Розмір поля змінився. Поки нічого не намальовано, опорним стає новий розмір. */
    fun onResize(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        if (isEmpty()) {
            refWidth = w
            refHeight = h
        }
    }

    /** Як вивести опорні точки на поле [w]×[h]. */
    fun fitFor(w: Int, h: Int): Fit = fit(refWidth, refHeight, w, h)

    /** Точки масиву [ref] у координатах поля [w]×[h]. */
    fun toView(ref: FloatArray, w: Int, h: Int): FloatArray = map(ref, fitFor(w, h))

    /**
     * Починає штрих у точці поля [x], [y] розміром [w]×[h]. Якщо поле іншого розміру, ніж опорне,
     * намальоване переводиться в цей розмір без спотворення, і він стає опорним. false: поле ще без розміру.
     */
    fun beginStroke(x: Float, y: Float, w: Int, h: Int): Boolean {
        if (w <= 0 || h <= 0) return false
        if (refWidth != w || refHeight != h) rebase(w, h)
        current = FloatList().also { it.add(clamp(x, w), clamp(y, h)) }
        return true
    }

    /** Додає точку поля до поточного штриха (за межами поля — притискає до краю). false: не додано. */
    fun addPoint(x: Float, y: Float, w: Int, h: Int): Boolean {
        val c = current ?: return false
        if (w <= 0 || h <= 0 || refWidth <= 0 || refHeight <= 0) return false
        val f = fitFor(w, h)
        c.add(clamp(f.invX(x), refWidth), clamp(f.invY(y), refHeight))
        return true
    }

    /** Остання точка поточного штриха в опорних координатах: [0] = x, [1] = y; null, якщо штриха немає. */
    fun currentLast(): FloatArray? = current?.last()

    fun endStroke() {
        val c = current ?: return
        done.add(c.toArray())
        current = null
    }

    fun cancelStroke() {
        current = null
    }

    fun clear() {
        done.clear()
        current = null
    }

    /** Переводить усі точки в поле [w]×[h] (через [fit]) і робить його опорним. */
    private fun rebase(w: Int, h: Int) {
        if (refWidth > 0 && refHeight > 0) {
            val f = fit(refWidth, refHeight, w, h)
            // Притискання до меж: похибка округлення зсуву (≈1e-5) не виводить крайні точки за поле (Н-6 QA).
            for (i in done.indices) done[i] = clampAll(map(done[i], f), w, h)
            current?.let { c -> current = FloatList.of(clampAll(map(c.toArray(), f), w, h)) }
        }
        refWidth = w
        refHeight = h
    }

    /** Стан для збереження (лише завершені штрихи); null, якщо зберігати нічого або точок більше за [maxPoints]. */
    fun toState(maxPoints: Int): State? {
        val total = done.sumOf { it.size / 2 }
        if (total <= 0 || total > maxPoints || refWidth <= 0 || refHeight <= 0) return null
        val xy = FloatArray(total * 2)
        var i = 0
        for (s in done) {
            s.copyInto(xy, i)
            i += s.size
        }
        return State(refWidth, refHeight, IntArray(done.size) { done[it].size / 2 }, xy)
    }

    /** Відновлює стан; некоректний (інший формат, пошкоджений) ігнорує без змін і повертає false. */
    fun restore(state: State?): Boolean {
        if (state == null) return false
        val w = state.refWidth
        val h = state.refHeight
        if (w <= 0 || h <= 0) return false
        if (state.counts.isEmpty() || state.counts.any { it <= 0 }) return false
        if (state.counts.fold(0L) { a, n -> a + n } * 2 != state.xy.size.toLong()) return false
        for (k in state.xy.indices) {
            val v = state.xy[k]
            val max = if (k % 2 == 0) w else h
            if (!v.isFinite() || v < -RESTORE_TOLERANCE || v > max + RESTORE_TOLERANCE) return false
        }
        done.clear()
        current = null
        var i = 0
        for (n in state.counts) {
            done.add(clampAll(state.xy.copyOfRange(i, i + n * 2), w, h))
            i += n * 2
        }
        refWidth = w
        refHeight = h
        return true
    }

    /** Простий список float без упаковки. */
    private class FloatList {
        private var data = FloatArray(32)
        private var size = 0

        fun add(x: Float, y: Float) {
            if (size + 2 > data.size) data = data.copyOf(data.size * 2)
            data[size++] = x
            data[size++] = y
        }

        fun toArray(): FloatArray = data.copyOf(size)

        fun last(): FloatArray? = if (size < 2) null else floatArrayOf(data[size - 2], data[size - 1])

        companion object {
            fun of(xy: FloatArray): FloatList = FloatList().also { l ->
                l.data = if (xy.size >= 2) xy.copyOf() else FloatArray(32)
                l.size = xy.size
            }
        }
    }

    companion object {
        private val IDENTITY = Fit(1f, 0f, 0f)
        /** Допуск у пікселях для відновлення стану: точки трохи за краєм притискаються, а не відкидають підпис. */
        private const val RESTORE_TOLERANCE = 1f

        /**
         * Поле [fromW]×[fromH] уписується в [toW]×[toH]: масштаб однаковий по обох осях (менший із двох),
         * по центру. Нульовий чи від'ємний розмір: без змін (перетворення тотожне).
         */
        fun fit(fromW: Int, fromH: Int, toW: Int, toH: Int): Fit {
            if (fromW <= 0 || fromH <= 0 || toW <= 0 || toH <= 0) return IDENTITY
            val s = min(toW.toFloat() / fromW, toH.toFloat() / fromH)
            return Fit(s, (toW - fromW * s) / 2f, (toH - fromH * s) / 2f)
        }

        /** Застосовує [f] до масиву x, y підряд. */
        fun map(xy: FloatArray, f: Fit): FloatArray = FloatArray(xy.size) { i ->
            if (i % 2 == 0) f.x(xy[i]) else f.y(xy[i])
        }

        private fun clamp(v: Float, max: Int): Float = v.coerceIn(0f, max.toFloat())

        /** Притискає масив x, y підряд до поля [w]×[h] (на місці). */
        private fun clampAll(xy: FloatArray, w: Int, h: Int): FloatArray {
            for (k in xy.indices) xy[k] = clamp(xy[k], if (k % 2 == 0) w else h)
            return xy
        }
    }
}
