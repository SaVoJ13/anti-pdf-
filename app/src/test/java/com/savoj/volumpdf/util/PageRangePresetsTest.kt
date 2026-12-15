package com.savoj.volumpdf.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageRangePresetsTest {
    @Test
    fun `presets for 6 pages`() {
        assertEquals("1-6", PageRangePresets.all(6))
        assertEquals("2, 4, 6", PageRangePresets.even(6))
        assertEquals("1, 3, 5", PageRangePresets.odd(6))
        assertEquals("1, 6", PageRangePresets.firstLast(6))
    }

    @Test
    fun `presets for single page`() {
        assertEquals("1", PageRangePresets.all(1))
        assertEquals("", PageRangePresets.even(1))
        assertEquals("1", PageRangePresets.odd(1))
        assertEquals("1", PageRangePresets.firstLast(1))
    }

    @Test
    fun `every preset is accepted by the parser and counts match`() {
        for (n in listOf(2, 7, 24)) {
            assertEquals(n, PageRangePresets.selectedCount(PageRangePresets.all(n), n))
            assertEquals(n / 2, PageRangePresets.selectedCount(PageRangePresets.even(n), n))
            assertEquals((n + 1) / 2, PageRangePresets.selectedCount(PageRangePresets.odd(n), n))
            assertEquals(2, PageRangePresets.selectedCount(PageRangePresets.firstLast(n), n))
        }
    }

    @Test
    fun `empty presets and whole-document deletion are not offered`() {
        assertFalse(PageRangePresets.isUsable(PageRangePresets.even(1), 1, forDeletion = false))
        assertFalse(PageRangePresets.isUsable(PageRangePresets.odd(1), 1, forDeletion = true))
        assertFalse(PageRangePresets.isUsable(PageRangePresets.firstLast(2), 2, forDeletion = true))
        assertFalse(PageRangePresets.isUsable(PageRangePresets.all(6), 6, forDeletion = true))
        assertTrue(PageRangePresets.isUsable(PageRangePresets.all(6), 6, forDeletion = false))
        assertTrue(PageRangePresets.isUsable(PageRangePresets.even(6), 6, forDeletion = true))
    }

    @Test
    fun `selected count follows the mockup example and rejects bad input`() {
        assertEquals(6, PageRangePresets.selectedCount("1-5, 8", 24))
        assertNull(PageRangePresets.selectedCount("", 24))
        assertNull(PageRangePresets.selectedCount("abc", 24))
        assertNull(PageRangePresets.selectedCount("30", 24))
        assertNull(PageRangePresets.selectedCount("1-3", 0))
    }
}
