package com.savoj.volumpdf.ui.reader

import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SignatureLibraryTest {

    private lateinit var root: File
    private lateinit var dir: File
    private var now = 1_000L

    private fun lib(max: Int = 3) = SignatureLibrary(dir, { now }, max)

    @Before
    fun setUp() {
        root = Files.createTempDirectory("siglib").toFile()
        dir = File(root, SignatureLibrary.DIR_NAME)
    }

    @After
    fun tearDown() {
        root.deleteRecursively()
    }

    @Test
    fun emptyWhenDirMissing() {
        assertFalse(dir.exists())
        assertTrue(lib().list().isEmpty())
        assertFalse(lib().willReplaceOldest())
    }

    @Test
    fun addCreatesDirAndPngFile() {
        val r = lib().add(byteArrayOf(1, 2, 3))
        assertTrue(dir.isDirectory)
        assertTrue(r.added.file.isFile)
        assertEquals("sig_1000.png", r.added.id)
        assertArrayEquals(byteArrayOf(1, 2, 3), r.added.file.readBytes())
        assertTrue(r.removed.isEmpty())
        assertEquals(1, lib().list().size)
    }

    @Test
    fun listNewestFirst() {
        val l = lib()
        now = 10; l.add(byteArrayOf(1))
        now = 30; l.add(byteArrayOf(3))
        now = 20; l.add(byteArrayOf(2)) // годинник пішов назад: новий усе одно новіший за всі
        val ids = l.list().map { it.file.readBytes()[0].toInt() }
        assertEquals(listOf(2, 3, 1), ids)
    }

    @Test
    fun sameMillisecondGetsUniqueNames() {
        val l = lib()
        val a = l.add(byteArrayOf(1)).added
        val b = l.add(byteArrayOf(2)).added
        assertTrue(a.id != b.id)
        assertEquals(listOf(b.id, a.id), l.list().map { it.id })
    }

    @Test
    fun limitThreeFourthReplacesOldest() {
        val l = lib()
        now = 1; val first = l.add(byteArrayOf(1)).added
        now = 2; l.add(byteArrayOf(2))
        now = 3; l.add(byteArrayOf(3))
        assertTrue(l.willReplaceOldest())
        now = 4; val r = l.add(byteArrayOf(4))
        assertEquals(listOf(first.id), r.removed.map { it.id })
        assertFalse(first.file.exists())
        assertEquals(listOf(4, 3, 2), l.list().map { it.file.readBytes()[0].toInt() })
        assertEquals(3, dir.listFiles()!!.size)
    }

    @Test
    fun willReplaceOldestFalseBelowLimit() {
        val l = lib()
        l.add(byteArrayOf(1)); l.add(byteArrayOf(2))
        assertFalse(l.willReplaceOldest())
    }

    @Test
    fun deleteRemovesFile() {
        val l = lib()
        val e = l.add(byteArrayOf(1)).added
        assertTrue(l.delete(e.id))
        assertFalse(e.file.exists())
        assertTrue(l.list().isEmpty())
        assertFalse(l.delete(e.id))
    }

    @Test
    fun deleteRejectsForeignNamesAndTraversal() {
        val l = lib()
        l.add(byteArrayOf(1))
        val outside = File(root, "sig_5.png").apply { writeBytes(byteArrayOf(9)) }
        assertFalse(l.delete("../sig_5.png"))
        assertFalse(l.delete("other.png"))
        assertFalse(l.delete(""))
        assertTrue(outside.exists())
        assertEquals(1, l.list().size)
    }

    @Test
    fun listIgnoresForeignAndTempFiles() {
        dir.mkdirs()
        File(dir, "notes.txt").writeText("x")
        File(dir, "sig_7.png.tmp").writeBytes(byteArrayOf(1))
        File(dir, "sig_abc.png").writeBytes(byteArrayOf(1))
        File(dir, "sig_8.png").mkdirs()
        assertTrue(lib().list().isEmpty())
    }

    @Test
    fun deleteAllRemovesSignaturesOnly() {
        val l = lib()
        l.add(byteArrayOf(1)); l.add(byteArrayOf(2))
        File(dir, "sig_9.png.tmp").writeBytes(byteArrayOf(1))
        val foreign = File(dir, "keep.txt").apply { writeText("x") }
        l.deleteAll()
        assertTrue(l.list().isEmpty())
        assertFalse(File(dir, "sig_9.png.tmp").exists())
        assertTrue(foreign.exists())
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyBytesRejected() {
        lib().add(ByteArray(0))
    }

    @Test
    fun customLimitTrimsSeveralOldFiles() {
        dir.mkdirs()
        for (t in 1..5) File(dir, SignatureLibrary.nameFor(t.toLong())).writeBytes(byteArrayOf(t.toByte()))
        now = 100
        val r = lib(max = 2).add(byteArrayOf(100.toByte()))
        assertEquals(4, r.removed.size)
        assertEquals(listOf("sig_100.png", "sig_5.png"), lib().list().map { it.id })
    }

    @Test
    fun concurrentAddsFromTwoInstancesKeepBoth() {
        val start = java.util.concurrent.CountDownLatch(1)
        val errors = java.util.Collections.synchronizedList(mutableListOf<Throwable>())
        val threads = (1..8).map { n ->
            Thread {
                try {
                    start.await()
                    SignatureLibrary(dir, { 500L }, 20).add(byteArrayOf(n.toByte()))
                } catch (e: Throwable) {
                    errors += e
                }
            }.apply { start() }
        }
        start.countDown()
        threads.forEach { it.join() }
        assertTrue(errors.isEmpty())
        val all = SignatureLibrary(dir, { 500L }, 20).list()
        assertEquals(8, all.size)
        assertEquals((1..8).toSet(), all.map { it.file.readBytes()[0].toInt() }.toSet())
    }

    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2)

    @Test
    fun removeCorruptDeletesOnlyNonPng() {
        val l = lib()
        now = 1; val good = l.add(png).added
        now = 2; val bad = l.add(byteArrayOf(1, 2, 3)).added
        now = 3; val short = l.add(byteArrayOf(0x89.toByte(), 0x50)).added
        val removed = l.removeCorrupt().map { it.id }.toSet()
        assertEquals(setOf(bad.id, short.id), removed)
        assertTrue(good.file.exists())
        assertEquals(listOf(good.id), l.list().map { it.id })
    }

    @Test
    fun unreadableFileIsNotTreatedAsCorrupt() {
        // Каталог з іменем файла читається з помилкою вводу-виводу: такий файл не вважаємо битим.
        val d = File(root, "sig_1.png").apply { mkdirs() }
        assertFalse(SignatureLibrary.isDefinitelyNotPng(d))
        assertFalse(SignatureLibrary.isDefinitelyNotPng(File(root, "missing.png")))
    }

    @Test
    fun pngSignatureRecognised() {
        val f = File(root, "x.png").apply { writeBytes(png) }
        assertFalse(SignatureLibrary.isDefinitelyNotPng(f))
        val e = File(root, "e.png").apply { writeBytes(ByteArray(0)) }
        assertTrue(SignatureLibrary.isDefinitelyNotPng(e))
    }

    @Test
    fun parseTimestamp() {
        assertEquals(123L, SignatureLibrary.parseTimestamp("sig_123.png"))
        assertEquals(null, SignatureLibrary.parseTimestamp("sig_123.png.tmp"))
        assertEquals(null, SignatureLibrary.parseTimestamp("x_123.png"))
        assertEquals(null, SignatureLibrary.parseTimestamp("sig_-1.png"))
    }
}
