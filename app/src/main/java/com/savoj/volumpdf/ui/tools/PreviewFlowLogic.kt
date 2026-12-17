package com.savoj.volumpdf.ui.tools

import android.content.Context
import java.io.File

/**
 * R-6: коли інструмент показує результат на екрані перегляду до збереження.
 * Лише для документів до [MAX_PAGES] сторінок включно; більші працюють старим способом (діапазон і одразу збереження).
 */
object PreviewFlowLogic {
    const val MAX_PAGES = 20

    /** [totalPages] <= 0 означає «кількість невідома» (зашифрований чи пошкоджений файл): старий спосіб. */
    fun usesPreviewFlow(totalPages: Int): Boolean = totalPages in 1..MAX_PAGES

    /** Сума сторінок кількох файлів; якщо кількість хоча б одного невідома, сума невідома (0). */
    fun totalPages(counts: List<Int>): Int =
        if (counts.isEmpty() || counts.any { it <= 0 }) 0 else counts.sum()

    /** Інструменти, для яких результат показується перед збереженням. */
    fun previewTool(type: ToolType): Boolean = when (type) {
        ToolType.MERGE, ToolType.SPLIT, ToolType.ROTATE, ToolType.DELETE_PAGES,
        ToolType.WATERMARK, ToolType.PAGE_NUMBERS, ToolType.COMPRESS -> true
        else -> false
    }

    /** Інструменти з вибором сторінок на мініатюрах. */
    fun pickerTool(type: ToolType): Boolean =
        type == ToolType.SPLIT || type == ToolType.ROTATE || type == ToolType.DELETE_PAGES
}

/** Тимчасові файли результату до збереження: лише у кеші застосунку, не в папках користувача. */
object PreviewTempFiles {
    private const val DIR = "tool_preview"
    private const val MAX_AGE_MS = 60L * 60L * 1000L

    private fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    fun create(context: Context): File = File.createTempFile("result_", ".pdf", dir(context))

    /** Видаляє застарілі залишки (наприклад, після закриття системою посеред операції). */
    fun sweepOld(context: Context, now: Long = System.currentTimeMillis()) {
        dir(context).listFiles()?.forEach { f ->
            if (now - f.lastModified() > MAX_AGE_MS) f.delete()
        }
    }

    /** Лише файли з нашої теки; будь-який інший шлях ігноруємо. */
    fun isOurs(context: Context, file: File): Boolean =
        try { file.canonicalFile.parentFile == dir(context).canonicalFile } catch (_: Exception) { false }

    fun deleteQuietly(context: Context, file: File?) {
        if (file != null && isOurs(context, file)) file.delete()
    }
}
