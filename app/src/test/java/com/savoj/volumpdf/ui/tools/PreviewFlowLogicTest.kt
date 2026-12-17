package com.savoj.volumpdf.ui.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewFlowLogicTest {

    @Test
    fun limitIsTwentyPagesInclusive() {
        assertTrue(PreviewFlowLogic.usesPreviewFlow(1))
        assertTrue(PreviewFlowLogic.usesPreviewFlow(20))
        assertFalse(PreviewFlowLogic.usesPreviewFlow(21))
    }

    @Test
    fun unknownPageCountUsesOldFlow() {
        assertFalse(PreviewFlowLogic.usesPreviewFlow(0))
        assertFalse(PreviewFlowLogic.usesPreviewFlow(-1))
    }

    @Test
    fun mergeTotalIsSumOfFiles() {
        assertEquals(20, PreviewFlowLogic.totalPages(listOf(8, 12)))
        assertTrue(PreviewFlowLogic.usesPreviewFlow(PreviewFlowLogic.totalPages(listOf(8, 12))))
        assertFalse(PreviewFlowLogic.usesPreviewFlow(PreviewFlowLogic.totalPages(listOf(8, 13))))
    }

    @Test
    fun mergeTotalUnknownIfAnyFileUnknown() {
        assertEquals(0, PreviewFlowLogic.totalPages(listOf(5, 0)))
        assertEquals(0, PreviewFlowLogic.totalPages(emptyList()))
    }

    @Test
    fun previewToolsAreThePageAndEnhanceTools() {
        val expected = setOf(
            ToolType.MERGE, ToolType.SPLIT, ToolType.ROTATE, ToolType.DELETE_PAGES,
            ToolType.WATERMARK, ToolType.PAGE_NUMBERS, ToolType.COMPRESS
        )
        assertEquals(expected, ToolType.values().filter { PreviewFlowLogic.previewTool(it) }.toSet())
        assertFalse(PreviewFlowLogic.previewTool(ToolType.IMAGES_TO_PDF))
        assertFalse(PreviewFlowLogic.previewTool(ToolType.ORGANIZE_PAGES))
    }

    @Test
    fun pickerToolsAreSplitRotateDelete() {
        val expected = setOf(ToolType.SPLIT, ToolType.ROTATE, ToolType.DELETE_PAGES)
        assertEquals(expected, ToolType.values().filter { PreviewFlowLogic.pickerTool(it) }.toSet())
    }
}
