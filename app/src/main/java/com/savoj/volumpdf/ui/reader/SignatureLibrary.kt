package com.savoj.volumpdf.ui.reader

import java.io.File

/**
 * Бібліотека збережених підписів: до [maxCount] PNG у приватній папці застосунку (`filesDir/signatures/`).
 * Без Android UI: картинку в PNG перетворює викликач, тут лише файли (тому покривається звичайними юніт-тестами).
 * Ім'я файла: `sig_<мітка часу мс>.png`; порядок — за міткою (новіші першими). Файли з іншими іменами ігноруються.
 * Мережі немає; бекап папки вимкнено (`allowBackup=false`, `data_extraction_rules.xml`).
 */
class SignatureLibrary(
    private val dir: File,
    private val clock: () -> Long = System::currentTimeMillis,
    val maxCount: Int = MAX_SIGNATURES,
) {
    init {
        require(maxCount > 0)
    }

    class Entry(val id: String, val file: File, val createdAtMs: Long)

    /** [added] — новий запис; [removed] — записи, витіснені лімітом (найстаріші). */
    class AddResult(val added: Entry, val removed: List<Entry>)

    /** Збережені підписи, новіші першими. Папки може не бути: тоді порожньо. */
    fun list(): List<Entry> = synchronized(LOCK) {
        val files = dir.listFiles() ?: return emptyList()
        return files.mapNotNull { f ->
            val ts = parseTimestamp(f.name) ?: return@mapNotNull null
            if (!f.isFile) null else Entry(f.name, f, ts)
        }.sortedWith(compareByDescending<Entry> { it.createdAtMs }.thenByDescending { it.id })
    }

    /** Чи витіснить наступне [add] найстаріший підпис. */
    fun willReplaceOldest(): Boolean = list().size >= maxCount

    /**
     * Зберігає PNG-байти як новий підпис і видаляє найстаріші понад ліміт.
     * Запис через тимчасовий файл і перейменування: обірваний запис не лишає битого підпису в списку.
     */
    fun add(png: ByteArray): AddResult = synchronized(LOCK) {
        require(png.isNotEmpty()) { "empty signature" }
        if (!dir.isDirectory && !dir.mkdirs() && !dir.isDirectory) throw java.io.IOException("cannot create $dir")
        val existing = list()
        var ts = maxOf(clock(), (existing.maxOfOrNull { it.createdAtMs } ?: Long.MIN_VALUE) + 1)
        var target = File(dir, nameFor(ts))
        while (target.exists()) {
            ts++
            target = File(dir, nameFor(ts))
        }
        val tmp = File(dir, target.name + TMP_SUFFIX)
        tmp.writeBytes(png)
        if (!tmp.renameTo(target)) {
            tmp.delete()
            throw java.io.IOException("cannot save signature")
        }
        val added = Entry(target.name, target, ts)
        val all = list()
        val removed = all.drop(maxCount)
        for (e in removed) e.file.delete()
        AddResult(added, removed)
    }

    /** Видаляє підпис за [id] (ім'я файла зі [list]). Чужі імена й шляхи відхиляє. */
    fun delete(id: String): Boolean = synchronized(LOCK) {
        if (parseTimestamp(id) == null) return false
        val f = File(dir, id)
        if (f.parentFile?.canonicalPath != dir.canonicalPath) return false
        f.isFile && f.delete()
    }

    /**
     * Прибирає лише файли, які точно не PNG: байти прочитано, а підпису PNG на початку немає.
     * Якщо файл не вдалося прочитати (тимчасова помилка вводу-виводу), він лишається (Н-4 QA).
     */
    fun removeCorrupt(): List<Entry> = synchronized(LOCK) {
        val bad = list().filter { isDefinitelyNotPng(it.file) }
        bad.forEach { it.file.delete() }
        bad
    }

    /** Видаляє всі підписи (і недописані тимчасові файли). */
    fun deleteAll(): Unit = synchronized(LOCK) {
        dir.listFiles()?.forEach { f ->
            if (parseTimestamp(f.name) != null || (f.name.startsWith(PREFIX) && f.name.endsWith(TMP_SUFFIX))) f.delete()
        }
    }

    companion object {
        const val MAX_SIGNATURES = 3
        const val DIR_NAME = "signatures"
        private const val PREFIX = "sig_"
        private const val EXT = ".png"
        private const val TMP_SUFFIX = ".tmp"
        /** Один замок на процес: кілька екземплярів над тією самою папкою не пишуть одночасно (Н-3 QA). */
        private val LOCK = Any()
        private val NAME = Regex("""^sig_(\d{1,19})\.png$""")

        private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        /** true лише коли перші байти прочитано і вони не підпис PNG (зокрема порожній чи коротший файл). */
        fun isDefinitelyNotPng(file: File): Boolean {
            val head = try {
                file.inputStream().use { input ->
                    val buf = ByteArray(PNG_SIGNATURE.size)
                    var n = 0
                    while (n < buf.size) {
                        val r = input.read(buf, n, buf.size - n)
                        if (r < 0) break
                        n += r
                    }
                    buf.copyOf(n)
                }
            } catch (e: java.io.IOException) {
                return false
            } catch (e: SecurityException) {
                return false
            }
            return !head.contentEquals(PNG_SIGNATURE)
        }

        fun nameFor(ts: Long): String = "$PREFIX$ts$EXT"

        /** Мітка часу з імені `sig_<мс>.png`, інакше null. */
        fun parseTimestamp(name: String): Long? = NAME.matchEntire(name)?.groupValues?.get(1)?.toLongOrNull()
    }
}
