package com.savoj.volumpdf.ui.tools.picker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PagePickerLogicTest {

    @Test
    fun toggleAddsAndRemoves() {
        val one = PagePickerLogic.toggle(emptySet(), 2)
        assertEquals(setOf(2), one)
        assertEquals(emptySet<Int>(), PagePickerLogic.toggle(one, 2))
    }

    @Test
    fun selectAllCoversEveryPage() {
        assertEquals(setOf(0, 1, 2, 3), PagePickerLogic.all(4))
        assertEquals(emptySet<Int>(), PagePickerLogic.all(0))
    }

    @Test
    fun splitAndRotateNeedAtLeastOnePage() {
        for (mode in listOf(PickerMode.SPLIT, PickerMode.ROTATE)) {
            assertFalse(PagePickerLogic.canRun(mode, 0, 5))
            assertTrue(PagePickerLogic.canRun(mode, 1, 5))
            assertTrue(PagePickerLogic.canRun(mode, 5, 5))
        }
    }

    @Test
    fun deleteMustLeaveAtLeastOnePage() {
        assertFalse(PagePickerLogic.canRun(PickerMode.DELETE, 0, 5))
        assertTrue(PagePickerLogic.canRun(PickerMode.DELETE, 4, 5))
        assertFalse(PagePickerLogic.canRun(PickerMode.DELETE, 5, 5))
    }

    @Test
    fun indicesAreSortedAscending() {
        assertEquals(listOf(0, 2, 7), PagePickerLogic.sortedIndices(setOf(7, 0, 2)))
    }

    @Test
    fun onlyQuarterTurnsAreValidAngles() {
        assertTrue(PagePickerLogic.validAngle(90))
        assertTrue(PagePickerLogic.validAngle(180))
        assertTrue(PagePickerLogic.validAngle(270))
        assertFalse(PagePickerLogic.validAngle(0))
        assertFalse(PagePickerLogic.validAngle(45))
    }
}
