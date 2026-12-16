package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StackingButtonRowTest {

    @Test
    fun `buttons stay side by side when both fit their share`() {
        assertTrue(StackingButtonRow.fitsSideBySide(100, 200, 300))
    }

    @Test
    fun `buttons stack when either label would be cut`() {
        assertFalse(StackingButtonRow.fitsSideBySide(101, 150, 300))
        assertFalse(StackingButtonRow.fitsSideBySide(80, 201, 300))
    }
}
