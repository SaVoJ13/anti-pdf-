package com.savoj.volumpdf.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class SignatureInkTest {

    @Test
    fun `black is the default and unknown stored values fall back to it`() {
        val black = 0xFF000000.toInt()
        assertEquals(black, SignatureInk.COLORS.first())
        assertEquals(black, SignatureInk.sanitize(0))
        assertEquals(black, SignatureInk.sanitize(0x00FFFFFF))
        SignatureInk.COLORS.forEach { assertEquals(it, SignatureInk.sanitize(it)) }
    }

    @Test
    fun `every ink color is opaque and part of the editor palette`() {
        SignatureInk.COLORS.forEach {
            assertEquals(0xFF, it ushr 24)
            assertEquals(true, it in PlaceBarLogic.PALETTE)
        }
    }
}
