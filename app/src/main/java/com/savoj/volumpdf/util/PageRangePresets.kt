package com.savoj.volumpdf.util

/** Швидкі пресети діапазону сторінок (макет 07): рядки у форматі, який уже приймає [PageRangeParser]. */
object PageRangePresets {
    fun all(total: Int): String = if (total <= 1) "1" else "1-$total"

    fun even(total: Int): String = (2..total step 2).joinToString(", ")

    fun odd(total: Int): String = (1..total step 2).joinToString(", ")

    fun firstLast(total: Int): String = if (total <= 1) "1" else "1, $total"

    /**
     * Чи можна пропонувати пресет [value]. Порожній не пропонується (порожнє поле означає «всі сторінки»),
     * а для видалення ([forDeletion]) — також той, що охоплює весь документ.
     */
    fun isUsable(value: String, total: Int, forDeletion: Boolean): Boolean {
        val count = selectedCount(value, total) ?: return false
        return !(forDeletion && count >= total)
    }

    /** Кількість сторінок, обраних рядком [input]; `null`, якщо рядок порожній чи некоректний або сторінок невідомо. */
    fun selectedCount(input: String?, total: Int): Int? {
        if (input.isNullOrBlank() || total <= 0) return null
        return try {
            PageRangeParser.parsePageIndices(input, total).size
        } catch (_: PageRangeException) {
            null
        }
    }
}
