package com.weenas.castbay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weenas.castbay.ui.theme.Palette

@Composable
fun CrystalSurface(
    modifier: Modifier = Modifier,
    radius: Dp = 22.dp,
    highlighted: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val wash = if (highlighted) listOf(Color.White.copy(alpha = .14f), Color.White.copy(alpha = .10f))
        else listOf(Color.White.copy(alpha = .10f), Color.White.copy(alpha = .06f))
    Box(
        modifier.clip(shape).background(Brush.linearGradient(wash))
            .border(if (highlighted) 2.dp else 1.dp, if (highlighted) Palette.Pearl else Palette.Hairline, shape),
        contentAlignment = contentAlignment,
        content = content
    )
}

fun Modifier.crystalFocus(onChanged: (Boolean) -> Unit): Modifier =
    onFocusChanged { onChanged(it.isFocused) }

@Composable
fun CrystalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    radius: Dp = 18.dp,
    content: @Composable RowScope.() -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    CrystalSurface(
        modifier.crystalFocus { focused = it }
            .semantics { this.selected = selected }
            .clickable(role = Role.Button, onClick = onClick),
        radius = radius,
        highlighted = focused || selected,
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.heightIn(min = 40.dp).padding(horizontal = 13.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun CrystalToggle(checked: Boolean, label: String, modifier: Modifier = Modifier, onChanged: (Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    Box(
        modifier.crystalFocus { focused = it }.semantics { contentDescription = label }
            .toggleable(checked, role = Role.Switch, onValueChange = onChanged)
            .size(50.dp, 28.dp).clip(shape)
            .background(if (checked) Palette.Silver else Palette.Graphite)
            .border(if (focused) 2.dp else 1.dp, if (focused) Palette.Focus else Palette.Hairline, shape)
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) { Box(Modifier.size(22.dp).background(if (checked) Palette.Pearl else Palette.Silver, CircleShape)) }
}

@Composable
fun <T> CrystalNavigation(
    items: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    CrystalSurface(modifier, radius = 30.dp) {
        Row(Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEach { item ->
                CrystalButton(onClick = { onSelected(item) }, selected = item == selected, radius = 26.dp) {
                    Text(label(item), fontSize = 14.sp, color = Palette.Label, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun CrystalProgressBar(progress: Float, modifier: Modifier = Modifier, white: Boolean = false) {
    Canvas(modifier.height(9.dp)) {
        val width = size.width
        val y = size.height / 2f
        val value = progress.coerceIn(0f, 1f)
        val cap = androidx.compose.ui.graphics.StrokeCap.Round
        drawLine(Color.White.copy(alpha = .25f), Offset(3.dp.toPx(), y), Offset(width - 3.dp.toPx(), y), 5.dp.toPx(), cap)
        if (value > 0) {
            val x = (width - 6.dp.toPx()) * value + 3.dp.toPx()
            drawLine(
                Brush.horizontalGradient(listOf(Palette.Silver, Palette.Pearl)),
                Offset(3.dp.toPx(), y), Offset(x, y), 5.dp.toPx(), cap
            )
            drawCircle(Palette.Focus, 4.dp.toPx(), Offset(x, y))
        }
    }
}

@Composable
fun CrystalBackdrop(modifier: Modifier = Modifier) {
    // The glass is static. Rasterize its layered strokes once per viewport and reuse the image
    // while focus and playback controls change, limiting memory on TV devices.
    Box(modifier.fillMaxSize().drawWithCache {
        val scale = (1280f / size.width.coerceAtLeast(1f)).coerceAtMost(1f)
        val width = (size.width * scale).roundToInt().coerceAtLeast(1)
        val height = (size.height * scale).roundToInt().coerceAtLeast(1)
        val bitmap = ImageBitmap(width, height)
        CanvasDrawScope().draw(
            density = Density(density * scale, fontScale), layoutDirection = layoutDirection,
            canvas = Canvas(bitmap), size = Size(width.toFloat(), height.toFloat())
        ) { drawCrystalBackdrop() }
        onDrawBehind {
            drawImage(bitmap, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.Low)
        }
    })
}

private fun DrawScope.drawCrystalBackdrop() {
        val w = size.width
        val h = size.height
        drawRect(Brush.linearGradient(listOf(Palette.Obsidian, Palette.Midnight, Palette.Obsidian)))
        val upper = Path().apply {
            moveTo(w * .64f, 0f)
            cubicTo(w * .71f, h * .33f, w * .82f, h * .44f, w, h * .50f)
        }
        val lower = Path().apply {
            moveTo(0f, h * .77f)
            cubicTo(w * .16f, h * .72f, w * .24f, h * 1.03f, w * .43f, h * .94f)
            cubicTo(w * .65f, h * .86f, w * .76f, h * .59f, w, h * .51f)
        }
        val upperGlass = Path().apply {
            addPath(upper)
            lineTo(w, 0f)
            close()
        }
        val lowerGlass = Path().apply {
            addPath(lower)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(upperGlass, Brush.linearGradient(listOf(Color(0x70556880), Palette.Obsidian), Offset(w * .65f, 0f), Offset(w, h * .55f)))
        drawPath(lowerGlass, Brush.linearGradient(
            listOf(Color(0x80526780), Palette.Obsidian), Offset(w * .25f, h * .65f), Offset(w, h)
        ))
        listOf(upper, lower).forEach { path ->
            val light = Brush.linearGradient(listOf(Color.Transparent, Color(0xAAB8C8D9), Color(0x30556680)))
            // Layer the satin reflection into the cached bitmap only once per viewport.
            for (layer in 12 downTo 1) {
                drawPath(path, light, alpha = .035f, style = Stroke((layer * 6).dp.toPx()))
            }
            drawPath(path, light, alpha = .42f, style = Stroke(1.2.dp.toPx()))
        }
        drawRect(Brush.radialGradient(listOf(Color(0x287F99B6), Color.Transparent), Offset(w * .94f, h * .49f), w * .23f))
        drawRect(Brush.radialGradient(listOf(Color(0x225A708A), Color.Transparent), Offset(w * .82f, h * .58f), w * .44f))
}
