package com.savoj.volumpdf.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File

/** Малює сторінки PDF системним [PdfRenderer] (мініатюри та перегляд результату). Потокобезпечний. */
class PdfPageRenderer private constructor(
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val tempCopy: File?
) {
    val pageCount: Int = renderer.pageCount

    /** Відношення висоти до ширини сторінки (з поправкою /Rotate, яку вже враховує PdfRenderer). */
    fun aspect(index: Int): Float = synchronized(renderer) {
        if (index !in 0 until pageCount) return 1.414f
        val page = renderer.openPage(index)
        try { page.height.toFloat() / page.width.coerceAtLeast(1) } finally { page.close() }
    }

    fun render(index: Int, widthPx: Int): Bitmap? = synchronized(renderer) {
        if (index !in 0 until pageCount) return null
        try {
            val page = renderer.openPage(index)
            try {
                val w = widthPx.coerceIn(64, 2000)
                val h = (w.toLong() * page.height / page.width.coerceAtLeast(1)).toInt().coerceIn(64, 4000)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bmp
            } finally {
                page.close()
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun close() {
        try { renderer.close() } catch (_: Throwable) {}
        try { pfd.close() } catch (_: Throwable) {}
        tempCopy?.delete()
    }

    companion object {
        /** `null`, якщо файл не відкривається (зашифрований, пошкоджений). Викликати поза головним потоком. */
        fun open(context: Context, uri: Uri): PdfPageRenderer? {
            try {
                val d = context.contentResolver.openFileDescriptor(uri, "r")
                if (d != null) {
                    return try {
                        PdfPageRenderer(d, PdfRenderer(d), null)
                    } catch (e: Throwable) {
                        try { d.close() } catch (_: Throwable) {}
                        null
                    }
                }
            } catch (_: Throwable) {
            }
            var temp: File? = null
            return try {
                temp = File.createTempFile("render_src_", ".pdf", context.cacheDir)
                context.contentResolver.openInputStream(uri)?.use { i -> temp.outputStream().use { o -> i.copyTo(o) } }
                    ?: return null
                val d = ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY)
                try {
                    PdfPageRenderer(d, PdfRenderer(d), temp)
                } catch (e: Throwable) {
                    try { d.close() } catch (_: Throwable) {}
                    temp.delete()
                    null
                }
            } catch (_: Throwable) {
                temp?.delete()
                null
            }
        }
    }
}
