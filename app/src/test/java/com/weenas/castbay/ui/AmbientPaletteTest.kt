package com.weenas.castbay.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmbientPaletteTest {
    private fun red(c: Int) = c shr 16 and 255
    private fun green(c: Int) = c shr 8 and 255
    private fun blue(c: Int) = c and 255

    @Test
    fun emptyAndTransparentSamplesUseTheFallback() {
        assertNull(AmbientPalette.fromPixels(intArrayOf()))
        assertNull(AmbientPalette.fromPixels(intArrayOf(0x00112233, 0x10112233)))
    }

    @Test
    fun monochromeArtworkStaysNeutral() {
        val palette = AmbientPalette.fromPixels(IntArray(100) { 0xff808080.toInt() })!!
        for (color in listOf(palette.base, palette.accent, palette.edge)) {
            assertEquals(red(color), green(color))
            assertEquals(green(color), blue(color))
            assertEquals(255, color ushr 24)
        }
    }

    @Test
    fun retainsDistinctSecondaryColours() {
        val pixels = IntArray(100) { if (it < 70) 0xffdc2010.toInt() else 0xff1030dc.toInt() }
        val palette = AmbientPalette.fromPixels(pixels)
        assertNotNull(palette)
        assertTrue(red(palette!!.accent) > blue(palette.accent))
        assertTrue(blue(palette.edge) > red(palette.edge))
    }

    @Test
    fun blackAndWhiteProduceBoundedOpaqueColours() {
        for (input in listOf(0xff000000.toInt(), 0xffffffff.toInt())) {
            val palette = AmbientPalette.fromPixels(intArrayOf(input))!!
            assertEquals(255, palette.edge ushr 24)
            assertTrue(red(palette.edge) in 1..180)
        }
    }
}
