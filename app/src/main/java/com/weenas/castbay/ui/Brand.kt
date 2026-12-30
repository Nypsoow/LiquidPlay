package com.weenas.castbay.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.weenas.castbay.R

@Composable
fun BrandTitle(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.app_name),
        fontFamily = com.weenas.castbay.ui.theme.InterDisplay,
        fontSize = 48.sp,
        lineHeight = 56.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        modifier = modifier
    )
}

/** The slogan (一投即达，自在映湾), in the app's lighter purple, under [BrandTitle]. */
@Composable
fun BrandSlogan(
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 24.sp,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null
) {
    Text(
        text = stringResource(R.string.app_slogan),
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        color = SLOGAN_COLOR,
        textAlign = textAlign,
        modifier = modifier
    )
}

private val SLOGAN_COLOR = com.weenas.castbay.ui.theme.Palette.Blue
