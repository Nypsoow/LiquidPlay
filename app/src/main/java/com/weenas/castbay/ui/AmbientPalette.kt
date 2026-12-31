package com.weenas.castbay.ui

import kotlin.math.abs

/** Colours for the screen edges, sampled from the received artwork. */
data class AmbientPalette(val base: Int, val accent: Int, val edge: Int) {
    companion object {
        /** Quantize a small artwork sample, keeping a second, distinct colour when available. */
        fun fromPixels(pixels: IntArray): AmbientPalette? {
            val counts = IntArray(4096)
            val reds = IntArray(4096)
            val greens = IntArray(4096)
            val blues = IntArray(4096)
            for (pixel in pixels) {
                if (pixel ushr 24 < 32) continue
                val r = pixel shr 16 and 255
                val g = pixel shr 8 and 255
                val b = pixel and 255
                val bin = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
                counts[bin]++
                reds[bin] += r
                greens[bin] += g
                blues[bin] += b
            }
            val bins = counts.indices.filter { counts[it] > 0 }
            if (bins.isEmpty()) return null
            fun rgb(i: Int) = intArrayOf(reds[i] / counts[i], greens[i] / counts[i], blues[i] / counts[i])
            fun chroma(c: IntArray) = c.maxOrNull()!! - c.minOrNull()!!
            fun distance(a: IntArray, b: IntArray) =
                abs(a[0] - b[0]) + abs(a[1] - b[1]) + abs(a[2] - b[2])
            val first = bins.maxByOrNull { counts[it] * (192 + chroma(rgb(it))) }!!
            val primary = rgb(first)
            val second = bins.filter { it != first }.maxByOrNull {
                counts[it].toLong() * distance(primary, rgb(it))
            }
            val secondary = second?.let { rgb(it) }?.takeIf { distance(primary, it) >= 48 } ?: primary
            fun shade(c: IntArray, peak: Int, floor: Int): Int {
                val max = c.maxOrNull()!!
                fun channel(v: Int) = if (max == 0) floor else
                    (floor + v * (peak - floor) / max).coerceIn(0, 255)
                return (0xff shl 24) or (channel(c[0]) shl 16) or
                    (channel(c[1]) shl 8) or channel(c[2])
            }
            return AmbientPalette(shade(primary, 58, 8), shade(primary, 142, 12), shade(secondary, 180, 14))
        }
    }
}
