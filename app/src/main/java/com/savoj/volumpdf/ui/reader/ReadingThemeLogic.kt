package com.savoj.volumpdf.ui.reader

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

object ReadingThemeLogic {

    /**
     * Крок 1 нічного режиму: інверсія світлості (як і раніше, коефіцієнти не змінено).
     * Білий фон (255) стає м'яким графітовим (#101010), чорний текст (0) — приємним білим (#E1E1E1),
     * контраст понад 14:1 (вище стандарту WCAG AAA).
     * Сама по собі вона інвертує кожен канал окремо, тому разом зі світлістю перевертає й відтінок
     * (індиго стає оливково-жовтим) — це виправляє крок 2.
     */
    private val NIGHT_INVERT = floatArrayOf(
        -0.82f,  0.00f,  0.00f, 0.00f, 225.0f,
         0.00f, -0.82f,  0.00f, 0.00f, 225.0f,
         0.00f,  0.00f, -0.82f, 0.00f, 225.0f,
         0.00f,  0.00f,  0.00f, 1.00f,   0.0f
    )

    /**
     * Крок 2 нічного режиму: поворот відтінку на 180° (стандартна матриця hue-rotate з SVG/CSS
     * з вагами яскравості 0.213/0.715/0.072, cos = -1, sin = 0).
     * Інверсія перевернула відтінок на протилежний, а цей поворот повертає його назад: синє лишається синім,
     * червоне червоним. Сума кожного рядка дорівнює 1, тому сірі (r = g = b), зокрема білий і чорний,
     * проходять без змін, і фон та текст виходять ТОЧНО такими самими, як після кроку 1.
     */
    private val HUE_ROTATE_180 = floatArrayOf(
        -0.574f, 1.430f,  0.144f, 0.00f, 0.0f,
         0.426f, 0.430f,  0.144f, 0.00f, 0.0f,
         0.426f, 1.430f, -0.856f, 0.00f, 0.0f,
         0.000f, 0.000f,  0.000f, 1.00f, 0.0f
    )

    /**
     * Матриця колірної трансформації 4x5 для нічного режиму: спершу [NIGHT_INVERT], потім [HUE_ROTATE_180]
     * (одна готова матриця, порахована один раз; те саме, що `ColorMatrix(INVERT).postConcat(ColorMatrix(HUE))`,
     * але без Android-класів, щоб юніт-тести бачили ті самі числа).
     * Простими словами: темне стає світлим і навпаки, а колір лишається своїм — синій заголовок
     * у нічній темі світло-синій, а не жовтий; білий аркуш і чорний текст — як і раніше.
     * Обмеження: для дуже насичених кольорів біля краю (наприклад, (160, 255, 0)) канали обрізаються до 0..255,
     * і відтінок може зсунутися сильніше (до ~40°), але не стає протилежним. Жовте стає темно-оливковим.
     */
    private val NIGHT_MATRIX = concat(HUE_ROTATE_180, NIGHT_INVERT)

    /**
     * Матриця для режиму «Сепія» (теплий вінтажний папір).
     * Білий фон трансформується у теплий айворі (#F5ECD7),
     * а чорний текст — у темно-коричневе чорнило (#2D2214) із коефіцієнтом контрасту >5.4:1.
     */
    private val SEPIA_MATRIX = floatArrayOf(
        0.784f, 0.000f, 0.000f, 0.00f, 45.0f,
        0.000f, 0.792f, 0.000f, 0.00f, 34.0f,
        0.000f, 0.000f, 0.765f, 0.00f, 20.0f,
        0.000f, 0.000f, 0.000f, 1.00f,  0.0f
    )

    fun matrixForTheme(theme: ReadingTheme): FloatArray? = when (theme) {
        ReadingTheme.DAY -> null
        ReadingTheme.NIGHT -> NIGHT_MATRIX.copyOf()
        ReadingTheme.SEPIA -> SEPIA_MATRIX.copyOf()
    }

    /**
     * OD-3: у режимі «Редагувати» сторінка показується в оригінальних кольорах, бо позначки фільтр не фарбує
     * і інакше екран не відповідає збереженому й надрукованому. Вибрана тема не змінюється й повертається після виходу.
     */
    fun effectiveTheme(chosen: ReadingTheme, placeMode: Boolean): ReadingTheme =
        if (placeMode) ReadingTheme.DAY else chosen

    fun createPaint(theme: ReadingTheme): Paint? {
        val matrix = matrixForTheme(theme) ?: return null
        return Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(matrix))
        }
    }

    /**
     * Колір тла робочої області навколо сторінок переглядача.
     */
    fun containerBackgroundColor(theme: ReadingTheme): Int = when (theme) {
        ReadingTheme.DAY -> 0xFFF2F4F7.toInt()
        ReadingTheme.NIGHT -> 0xFF121212.toInt()
        ReadingTheme.SEPIA -> 0xFFEAE0CC.toInt()
    }

    /**
     * Колір, який треба задати ФОНУ шару, що малюється через колірний фільтр теми, щоб ПІСЛЯ фільтра вийшов
     * [containerBackgroundColor]. Для DAY фільтра нема, тож колір той самий. Нічна матриця вже не діагональна
     * (є поворот відтінку), тому розв'язуємо повну систему 3x3 (правило Крамера). Для сірого цільового кольору
     * результат той самий сірий, що й зі старою діагональною матрицею.
     */
    fun filteredBackgroundPreimage(theme: ReadingTheme): Int {
        val target = containerBackgroundColor(theme)
        val m = matrixForTheme(theme) ?: return target
        val y0 = ((target shr 16) and 0xFF) - m[4].toDouble()
        val y1 = ((target shr 8) and 0xFF) - m[9].toDouble()
        val y2 = (target and 0xFF) - m[14].toDouble()
        // Стовпці лінійної частини 3x3 (рядки матриці: m[0..2], m[5..7], m[10..12]).
        val col0 = doubleArrayOf(m[0].toDouble(), m[5].toDouble(), m[10].toDouble())
        val col1 = doubleArrayOf(m[1].toDouble(), m[6].toDouble(), m[11].toDouble())
        val col2 = doubleArrayOf(m[2].toDouble(), m[7].toDouble(), m[12].toDouble())
        val y = doubleArrayOf(y0, y1, y2)
        fun det3(c0: DoubleArray, c1: DoubleArray, c2: DoubleArray): Double =
            c0[0] * (c1[1] * c2[2] - c2[1] * c1[2]) - c1[0] * (c0[1] * c2[2] - c2[1] * c0[2]) +
                c2[0] * (c0[1] * c1[2] - c1[1] * c0[2])
        val det = det3(col0, col1, col2)
        fun clamp(v: Double): Int = kotlin.math.round(v).toInt().coerceIn(0, 255)
        val r = clamp(det3(y, col1, col2) / det)
        val g = clamp(det3(col0, y, col2) / det)
        val b = clamp(det3(col0, col1, y) / det)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /**
     * Композиція двох колірних матриць 4x5: результат діє як «спершу [first], потім [second]»
     * (як `ColorMatrix(first).postConcat(ColorMatrix(second))`). П'ятий рядок вважається (0, 0, 0, 0, 1).
     */
    private fun concat(second: FloatArray, first: FloatArray): FloatArray {
        val out = FloatArray(20)
        for (row in 0 until 4) {
            for (col in 0 until 5) {
                var sum = 0f
                for (k in 0 until 4) sum += second[row * 5 + k] * first[k * 5 + col]
                if (col == 4) sum += second[row * 5 + 4]
                out[row * 5 + col] = sum
            }
        }
        return out
    }

    /**
     * Математичне перетворення RGB для верифікації та тестів без необхідності завантаження Android UI стеків.
     */
    fun transformRgb(theme: ReadingTheme, r: Int, g: Int, b: Int): Triple<Int, Int, Int> {
        val m = matrixForTheme(theme) ?: return Triple(r, g, b)
        val newR = kotlin.math.round(m[0] * r + m[1] * g + m[2] * b + m[4]).toInt().coerceIn(0, 255)
        val newG = kotlin.math.round(m[5] * r + m[6] * g + m[7] * b + m[9]).toInt().coerceIn(0, 255)
        val newB = kotlin.math.round(m[10] * r + m[11] * g + m[12] * b + m[14]).toInt().coerceIn(0, 255)
        return Triple(newR, newG, newB)
    }
}
