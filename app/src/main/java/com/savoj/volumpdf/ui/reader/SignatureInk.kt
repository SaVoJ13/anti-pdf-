package com.savoj.volumpdf.ui.reader

/** Кольори пера підпису: чотири темні, читабельні на білому полі й на сторінці. Значення збігаються з палітрою редактора. */
object SignatureInk {
    val COLORS: IntArray = intArrayOf(
        0xFF000000.toInt(), 0xFF1976D2.toInt(), 0xFFD32F2F.toInt(), 0xFF388E3C.toInt()
    )

    /** Збережене значення поза списком (або відсутнє) — чорний. */
    fun sanitize(stored: Int): Int = if (stored in COLORS) stored else COLORS[0]
}
