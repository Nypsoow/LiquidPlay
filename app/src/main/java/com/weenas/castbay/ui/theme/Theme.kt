package com.weenas.castbay.ui.theme

import android.os.Build
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.weenas.castbay.R

/** Obsidian, Midnight, Graphite, Silver and Pearl. */
object Palette {
    val Obsidian = Color(0xFF080C14)
    val Midnight = Color(0xFF111B2B)
    val Graphite = Color(0xFF252D39)
    val Silver = Color(0xFFB8C8D9)
    val Pearl = Color(0xFFF5F5F7)
    val Background = Obsidian
    val Label = Pearl
    val SecondaryLabel = Silver
    val TertiaryLabel = Silver.copy(alpha = .65f)
    val Glass = Color.White.copy(alpha = .08f)
    val Fill = Color.White.copy(alpha = .06f)
    val FillStrong = Color.White.copy(alpha = .14f)
    val Hairline = Color.White.copy(alpha = .18f)
    val Green = Color(0xFF30D158)
    val Orange = Silver
    val Red = Color(0xFFFF453A)
    val Blue = Silver

    /** tvOS draws a focused control as a near-white plate with dark content. */
    val Focus = Pearl
    val OnFocus = Obsidian
}

object Motion {
    /** Strong ease-out: entrances, anything that answers the user. */
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** On-screen movement between two resting places. */
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    /** iOS sheet curve, for panels sliding in. */
    val Drawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
}

/** True when the TV's animator scale is 0 ("remove animations"). Motion collapses to fades. */
val LocalReducedMotion = staticCompositionLocalOf { false }

@OptIn(ExperimentalTextApi::class)
private fun inter(opticalSize: Float) = if (Build.VERSION.SDK_INT < 26) FontFamily.SansSerif else FontFamily(
    (1..9).map { i ->
        val w = i * 100
        Font(
            R.font.inter,
            FontWeight(w),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(w),
                FontVariation.Setting("opsz", opticalSize),
            ),
        )
    },
)

val InterText = inter(14f)
val InterDisplay = inter(32f)

object Type {
    val LargeTitle = TextStyle(
        fontFamily = InterDisplay, fontWeight = FontWeight.W600,
        fontSize = 26.sp, letterSpacing = (-0.015).em, color = Palette.Label,
    )
    val Title = TextStyle(
        fontFamily = InterDisplay, fontWeight = FontWeight.W600,
        fontSize = 19.sp, letterSpacing = (-0.01).em, color = Palette.Label,
    )
    val Headline = TextStyle(
        fontFamily = InterText, fontWeight = FontWeight.W600,
        fontSize = 15.sp, letterSpacing = (-0.005).em, color = Palette.Label,
    )
    val Body = TextStyle(
        fontFamily = InterText, fontWeight = FontWeight.W500,
        fontSize = 14.sp, color = Palette.Label,
    )
    val Callout = TextStyle(
        fontFamily = InterText, fontWeight = FontWeight.W500,
        fontSize = 13.sp, color = Palette.SecondaryLabel,
    )
    val Caption = TextStyle(
        fontFamily = InterText, fontWeight = FontWeight.W500,
        fontSize = 11.sp, letterSpacing = 0.01.em, color = Palette.SecondaryLabel,
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Palette.Blue,
    secondary = Palette.Blue,
    background = Palette.Background,
    surface = Palette.Glass,
    onPrimary = Palette.OnFocus,
    onSecondary = Palette.OnFocus,
    onBackground = Palette.Label,
    onSurface = Palette.Label,
    onSurfaceVariant = Palette.SecondaryLabel,
    error = Palette.Red,
)

private val CastBayTypography = Typography(
    displaySmall = Type.LargeTitle,
    headlineMedium = Type.LargeTitle,
    titleLarge = Type.Title,
    titleMedium = Type.Headline,
    bodyLarge = Type.Body,
    bodyMedium = Type.Callout,
    bodySmall = Type.Caption,
    labelLarge = Type.Headline,
    labelMedium = Type.Body,
    labelSmall = Type.Caption,
)

@Composable
fun CastBayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = CastBayTypography,
        content = content,
    )
}
