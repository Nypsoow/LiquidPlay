package com.weenas.castbay.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.weenas.castbay.ui.theme.LocalReducedMotion
import com.weenas.castbay.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/** Palette extraction happens once per cover. The cache holds colours, never artwork bitmaps. */
private object AmbientPaletteCache {
    private val entries = object : LinkedHashMap<Int, AmbientPalette>(8, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, AmbientPalette>?) = size > 8
    }
    @Synchronized fun get(key: Int) = entries[key]
    @Synchronized fun put(key: Int, palette: AmbientPalette) { entries[key] = palette }
}

private fun samplePalette(bytes: ByteArray): AmbientPalette? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 192) sample *= 2
    val image = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
        inSampleSize = sample
    }) ?: return@runCatching null
    try {
        val small = Bitmap.createScaledBitmap(image, 48, 48, true)
        try {
            val pixels = IntArray(48 * 48)
            small.getPixels(pixels, 0, 48, 0, 0, 48, 48)
            AmbientPalette.fromPixels(pixels)
        } finally {
            if (small !== image) small.recycle()
        }
    } finally { image.recycle() }
}.getOrNull()

@Composable
fun AmbientBackdrop(cover: ByteArray?, moving: Boolean, intensity: String, modifier: Modifier = Modifier) {
    val key = remember(cover) { cover?.contentHashCode() }
    val palette by produceState<AmbientPalette?>(null, key) {
        if (cover == null || key == null) { value = null; return@produceState }
        val cached = AmbientPaletteCache.get(key)
        val result = cached ?: withContext(Dispatchers.Default) { samplePalette(cover) }
        ensureActive()
        if (result != null && cached == null) AmbientPaletteCache.put(key, result)
        value = result
    }
    val current = palette
    if (current == null) {
        CrystalBackdrop(modifier)
        return
    }
    val reduced = LocalReducedMotion.current
    val transition = if (reduced) snap<Color>() else tween(900)
    val base by animateColorAsState(Color(current.base), transition, label = "ambient base")
    val accent by animateColorAsState(Color(current.accent), transition, label = "ambient accent")
    val edge by animateColorAsState(Color(current.edge), transition, label = "ambient edge")
    val phase = remember { mutableFloatStateOf(0f) }
    val amount = when (intensity) {
        "chill" -> .55f
        "party" -> 1f
        else -> .78f
    }
    LaunchedEffect(moving, reduced) {
        if (!moving || reduced) return@LaunchedEffect
        var previous = 0L
        while (isActive) {
            val now = withFrameNanos { it }
            if (previous != 0L) {
                phase.floatValue = (phase.floatValue + (now - previous).coerceAtMost(150_000_000L) / 40_000_000_000f) % 1f
            }
            previous = now
            delay(65)
        }
    }
    Canvas(modifier.fillMaxSize()) {
        val t = phase.floatValue * (Math.PI * 2).toFloat()
        val w = size.width
        val h = size.height
        val radius = maxOf(w, h).coerceAtLeast(1f)
        drawRect(Brush.radialGradient(listOf(base, Palette.Obsidian), Offset(w * .5f, h * .5f), radius * .85f))
        fun glow(color: Color, x: Float, y: Float, scale: Float) {
            drawRect(Brush.radialGradient(
                listOf(color.copy(alpha = amount), Color.Transparent),
                Offset(w * x, h * y), radius * scale
            ))
        }
        glow(accent, .10f + .07f * sin(t), .03f + .05f * cos(t), .68f)
        glow(edge, .94f + .06f * cos(t), .87f + .06f * sin(t), .66f)
        glow(accent, .34f + .08f * cos(t), 1.02f, .52f)
        // Keep the centre readable while letting the artwork's colour reach every edge.
        drawRect(Color.Black.copy(alpha = .16f))
    }
}
