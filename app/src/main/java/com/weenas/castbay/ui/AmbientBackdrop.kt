package com.weenas.castbay.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.weenas.castbay.ui.theme.LocalReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/** The blurred artwork retains the original spatial colours and their relative brightness. */
private data class AmbientArtwork(val image: ImageBitmap, val veil: Float)

private object AmbientArtworkCache {
    private val entries = object : LinkedHashMap<Int, AmbientArtwork>(4, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, AmbientArtwork>?) = size > 4
    }
    @Synchronized fun get(key: Int) = entries[key]
    @Synchronized fun put(key: Int, artwork: AmbientArtwork) { entries[key] = artwork }
}

@Composable
fun AmbientBackdrop(cover: ByteArray?, moving: Boolean, intensity: String, modifier: Modifier = Modifier) {
    val key = remember(cover) { cover?.contentHashCode() }
    val artwork by produceState<AmbientArtwork?>(null, key) {
        if (cover == null || key == null) {
            value = null
            return@produceState
        }
        val cached = AmbientArtworkCache.get(key)
        val result = cached ?: withContext(Dispatchers.Default) {
            runCatching {
                Backdrop.fromCover(cover)?.let { AmbientArtwork(it.bitmap.asImageBitmap(), it.veil) }
            }.getOrNull()
        }
        ensureActive()
        if (result != null && cached == null) AmbientArtworkCache.put(key, result)
        value = result
    }
    val reduced = LocalReducedMotion.current
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(moving, reduced, artwork) {
        if (!moving || reduced || artwork == null) return@LaunchedEffect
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
    val travel = when (intensity) {
        "chill" -> .008f
        "party" -> .025f
        else -> .015f
    }
    Crossfade(artwork, modifier = modifier.fillMaxSize(), animationSpec = tween(if (reduced) 0 else 700), label = "ambient artwork") { frame ->
        if (frame == null) {
            CrystalBackdrop(Modifier.fillMaxSize())
        } else {
            Canvas(Modifier.fillMaxSize()) {
                val angle = phase.floatValue * (Math.PI * 2).toFloat()
                val w = size.width
                val h = size.height
                // Overscan keeps the picture edge beyond the screen throughout the slow movement.
                val extra = .04f
                val x = (-w * extra + w * travel * sin(angle)).toInt()
                val y = (-h * extra + h * travel * cos(angle)).toInt()
                drawImage(
                    image = frame.image,
                    dstOffset = IntOffset(x, y),
                    dstSize = IntSize((w * (1f + 2 * extra)).toInt(), (h * (1f + 2 * extra)).toInt()),
                    filterQuality = FilterQuality.Low
                )
                drawRect(Color.Black.copy(alpha = frame.veil))
            }
        }
    }
}
