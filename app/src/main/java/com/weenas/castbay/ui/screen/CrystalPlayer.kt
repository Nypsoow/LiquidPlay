package com.weenas.castbay.ui.screen

import android.graphics.BitmapFactory
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weenas.castbay.R
import com.weenas.castbay.service.DacpClient
import com.weenas.castbay.service.Lyrics
import com.weenas.castbay.service.NowPlaying
import com.weenas.castbay.service.StreamInfo
import com.weenas.castbay.ui.*
import com.weenas.castbay.ui.theme.LocalReducedMotion
import com.weenas.castbay.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class CrystalPlayerMode(val label: Int) {
    PLAYER(R.string.crystal_playback), LYRICS(R.string.crystal_lyrics), KARAOKE(R.string.crystal_karaoke)
}

@Composable
internal fun AudioPlayback(
    stream: StreamInfo,
    mode: CrystalPlayerMode,
    onMode: (CrystalPlayerMode) -> Unit,
    onSettings: () -> Unit,
    onCommand: (DacpClient.Command) -> Unit,
    onSkip: (Boolean) -> Unit,
    canChangeTrack: Boolean,
    showSideControls: Boolean,
    onSeek: ((Double) -> Unit)?,
    lyrics: Lyrics?,
    lyricsNote: String?,
    spinCover: Boolean,
    coverTurns: Boolean,
    menuOpen: Boolean,
    modifier: Modifier = Modifier,
    playFocus: Modifier = Modifier
) {
    val song = stream.nowPlaying
    val reducedMotion = LocalReducedMotion.current
    val coverKey = remember(song.coverArt) { song.coverArt?.contentHashCode() }
    val coverState = produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, coverKey) {
        value = song.coverArt?.let { bytes -> withContext(Dispatchers.Default) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2048) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
        } }
    }
    val cover = coverState.value
    // Keep clock reads in the progress and lyric subtrees. Artwork, controls and layout stay stable.
    val position = produceState(song.currentPositionSec(), song) {
        value = song.currentPositionSec()
        while (song.playing && song.durationSec > 0 && value < song.durationSec) {
            delay(250)
            value = song.currentPositionSec()
        }
    }
    var chromeVisible by remember(mode) { mutableStateOf(true) }
    var lastInput by remember(mode) { mutableIntStateOf(0) }
    val hiddenFocus = remember { FocusRequester() }
    val karaoke = mode == CrystalPlayerMode.KARAOKE
    val controlsFocus = remember { FocusRequester() }
    LaunchedEffect(karaoke, chromeVisible, lastInput, lyrics, menuOpen) {
        if (karaoke && chromeVisible && lyrics != null && !menuOpen) {
            delay(4500)
            if (runCatching { hiddenFocus.requestFocus() }.getOrDefault(false)) chromeVisible = false
        }
    }
    LaunchedEffect(mode, chromeVisible, menuOpen) {
        if (chromeVisible && !menuOpen) runCatching { controlsFocus.requestFocus() }
    }
    BackHandler(enabled = mode != CrystalPlayerMode.PLAYER && !menuOpen) { onMode(CrystalPlayerMode.PLAYER) }

    val screen = LocalConfiguration.current
    val short = screen.screenHeightDp < 420
    val margin = if (short) 22.dp else 42.dp
    Box(
        modifier.fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (menuOpen || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val navigation = event.key in setOf(Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft,
                    Key.DirectionRight, Key.DirectionCenter, Key.Enter)
                if (navigation) lastInput++
                if (karaoke && !chromeVisible && navigation) {
                    chromeVisible = true
                    true
                } else false
            }
    ) {
        if (song.coverArt == null) CrystalBackdrop()
        else Box(Modifier.fillMaxSize().background(Palette.Obsidian))
        MusicBackdrop(song.coverArt)
        if (karaoke) Box(Modifier.align(Alignment.TopStart).size(1.dp).focusRequester(hiddenFocus).focusable())
        Column(Modifier.fillMaxSize().padding(horizontal = margin, vertical = if (short) 13.dp else 20.dp)) {
            Box(Modifier.fillMaxWidth().height(if (short) 56.dp else 72.dp)) {
                if (!karaoke || chromeVisible) {
                    Row(
                        Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CastingBadge(stream, if (short) 154.dp else 220.dp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (mode == CrystalPlayerMode.PLAYER) {
                                CrystalPlayerMode.entries.drop(1).forEach { item ->
                                    CrystalButton(onClick = { onMode(item) }, modifier = Modifier.heightIn(min = 48.dp), radius = 20.dp) { ModeLabel(item) }
                                }
                            } else {
                                CrystalSurface(radius = 28.dp) {
                                    Row(Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        CrystalPlayerMode.entries.forEach { item ->
                                            CrystalButton(onClick = { onMode(item) }, selected = item == mode, radius = 24.dp) { ModeLabel(item) }
                                        }
                                    }
                                }
                            }
                            CrystalButton(onClick = onSettings, modifier = Modifier.heightIn(min = 48.dp), radius = 20.dp) {
                                Icon(MediaIcons.Settings, null, Modifier.size(23.dp), tint = Palette.Pearl)
                                Text(stringResource(R.string.settings), fontSize = 17.sp)
                            }
                        }
                    }
                }
            }

            val controls: @Composable (Boolean) -> Unit = { compact ->
                MusicControls(
                    song.playing, onCommand, onSkip, canChangeTrack, showSideControls,
                    playFocus.focusRequester(controlsFocus), compact = compact
                )
            }
            val art: @Composable (Dp, Boolean) -> Unit = { size, turn ->
                val key = Triple(song.title, song.artist, song.album)
                if (turn && spinCover && cover != null) {
                    SpinningCover(cover, key, coverTurns && song.playing, size, stringResource(R.string.cover_art))
                } else {
                    val shape = RoundedCornerShape(if (size < 100.dp) 13.dp else 26.dp)
                    Box(Modifier.size(size).clip(shape).background(Palette.Glass).border(1.dp, Palette.Hairline, shape),
                        contentAlignment = Alignment.Center) {
                        Crossfade(cover, animationSpec = tween(if (reducedMotion) 0 else 360), label = "cover") { image ->
                            if (image != null) {
                                Image(image, stringResource(R.string.cover_art), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            } else Text("♪", fontSize = if (size < 100.dp) 26.sp else 66.sp, color = Palette.SecondaryLabel)
                        }
                    }
                }
            }

            AnimatedContent(
                mode,
                modifier = Modifier.fillMaxWidth().weight(1f),
                transitionSpec = { fadeIn(tween(if (reducedMotion) 0 else 230)) togetherWith fadeOut(tween(if (reducedMotion) 0 else 170)) },
                label = "player mode"
            ) { visible ->
                when (visible) {
                    CrystalPlayerMode.PLAYER -> {
                        Row(
                            Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(if (short) 18.dp else 38.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            art(minOf(screen.screenWidthDp.dp * .33f, screen.screenHeightDp.dp * .68f), true)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (short) 10.dp else 21.dp)) {
                                CrystalTrack(song, if (short) 27 else 43)
                                PlayerProgress(song.durationSec, position, onSeek, white = true)
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { controls(short) }
                            }
                        }
                    }
                    CrystalPlayerMode.LYRICS -> {
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(26.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(.33f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    art(minOf(screen.screenHeightDp.dp * .38f, screen.screenWidthDp.dp * .23f), false)
                                    CrystalTrack(song, if (short) 19 else 23)
                                }
                                Box(Modifier.weight(.67f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    CrystalLyrics(lyrics, position, false, short, lyricsNote) { onMode(CrystalPlayerMode.PLAYER) }
                                }
                            }
                            PlayerProgress(song.durationSec, position, onSeek)
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { controls(true) }
                        }
                    }
                    CrystalPlayerMode.KARAOKE -> {
                        Column(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CrystalLyrics(lyrics, position, true, short, lyricsNote) { onMode(CrystalPlayerMode.PLAYER) }
                            }
                            Box(Modifier.fillMaxWidth().height(if (short) 65.dp else 92.dp)) {
                                androidx.compose.animation.AnimatedVisibility(chromeVisible, enter = fadeIn(), exit = fadeOut()) {
                                    Row(
                                        Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(9.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            art(if (short) 45.dp else 76.dp, false)
                                            CrystalTrack(song, if (short) 14 else 17)
                                        }
                                        CrystalSurface(radius = 48.dp) {
                                            Box(Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) { controls(true) }
                                        }
                                        Box(Modifier.weight(1f)) { PlayerProgress(song.durationSec, position, onSeek, compact = true) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeLabel(mode: CrystalPlayerMode) {
    val icon = when (mode) {
        CrystalPlayerMode.PLAYER -> MediaIcons.Play
        CrystalPlayerMode.LYRICS -> MediaIcons.Lyrics
        CrystalPlayerMode.KARAOKE -> MediaIcons.Microphone
    }
    Icon(icon, null, Modifier.size(23.dp), tint = Palette.Pearl)
    Text(stringResource(mode.label), fontSize = 17.sp)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CrystalTrack(song: NowPlaying, size: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(song.title ?: stringResource(R.string.airplay_audio), fontSize = size.sp, lineHeight = (size + 5).sp,
            fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.basicMarquee())
        song.artist?.let { Text(it, color = Palette.Label, fontSize = (size * .60f).coerceAtLeast(12f).sp,
            maxLines = 1, modifier = Modifier.basicMarquee()) }
        song.album?.let { Text(it, color = Palette.SecondaryLabel, fontSize = (size * .45f).coerceAtLeast(11f).sp,
            maxLines = 1, modifier = Modifier.basicMarquee()) }
    }
}

@Composable
private fun PlayerProgress(duration: Double, position: State<Double>, onSeek: ((Double) -> Unit)?, white: Boolean = false, compact: Boolean = false) {
    if (duration <= 0.0) return
    var drag by remember { mutableStateOf<Float?>(null) }
    val displayed = drag?.toDouble() ?: position.value
    Column(Modifier.fillMaxWidth()) {
        if (onSeek == null) {
            CrystalProgressBar((displayed / duration).toFloat(), Modifier.fillMaxWidth(), white)
        } else {
            Slider(
                value = displayed.toFloat().coerceIn(0f, duration.toFloat()),
                onValueChange = { drag = it },
                onValueChangeFinished = { drag?.let { onSeek(it.toDouble()) }; drag = null },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(thumbColor = Palette.Focus, activeTrackColor = Palette.Blue),
                modifier = Modifier.fillMaxWidth().height(27.dp)
                    .seekKeys(1f, duration.toFloat(), { displayed.toFloat() }, { drag = it }) {
                        drag?.let { onSeek(it.toDouble()) }; drag = null
                    }
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(displayed), color = Palette.SecondaryLabel, fontSize = if (compact) 12.sp else 15.sp)
            Text(formatTime(duration), color = Palette.SecondaryLabel, fontSize = if (compact) 12.sp else 15.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CrystalLyrics(lyrics: Lyrics?, position: State<Double>, karaoke: Boolean, short: Boolean, note: String?, onBack: () -> Unit) {
    if (lyrics == null || lyrics.lines.isEmpty()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(note ?: stringResource(R.string.crystal_no_synced_lyrics), color = Palette.SecondaryLabel)
            CrystalButton(onClick = onBack) { Text(stringResource(R.string.crystal_back_to_player)) }
        }
        return
    }
    val current by remember(lyrics, position) { derivedStateOf { lyrics.indexAt(position.value) } }
    val motion = if (LocalReducedMotion.current) 0 else 220
    AnimatedContent(
        current,
        modifier = if (karaoke) Modifier.fillMaxSize().clipToBounds() else Modifier.fillMaxWidth().clipToBounds(),
        transitionSpec = {
            val direction = if (targetState >= initialState) 1 else -1
            (fadeIn(tween(motion)) + slideInVertically(tween(motion)) { direction * it / 7 }) togetherWith
                (fadeOut(tween(motion)) + slideOutVertically(tween(motion)) { -direction * it / 7 })
        },
        label = "lyric lines"
    ) { index ->
        val lineContent: @Composable (Int) -> Unit = { relative ->
                val active = relative == 0
                val line = lyrics.lines.getOrNull(index + relative)?.text.orEmpty()
                val font = when {
                    active && karaoke -> if (short) 38 else 58
                    karaoke -> if (short) 25 else 36
                    active -> if (short) 29 else 39
                    else -> if (short) 22 else 29
                }
                val content: @Composable () -> Unit = {
                    Text(
                        line.ifEmpty { " " }, fontSize = font.sp, lineHeight = (font + 5).sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White.copy(alpha = if (active) 1f else if (kotlin.math.abs(relative) == 1) .56f else .31f),
                        maxLines = 2, textAlign = if (karaoke) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (active && !karaoke) CrystalSurface(Modifier.fillMaxWidth(), highlighted = true) { content() }
                else content()
        }
        if (karaoke) {
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val spacing = minOf(maxHeight / 4.5f, 90.dp)
                for (relative in -1..2) {
                    if (lyrics.lines.getOrNull(index + relative)?.text?.isNotBlank() == true) {
                        Box(Modifier.fillMaxWidth().offset(y = spacing * relative.toFloat())) { lineContent(relative) }
                    }
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(if (short) 8.dp else 13.dp)) {
                for (relative in (if (short) -1..1 else -2..2)) {
                    if (lyrics.lines.getOrNull(index + relative)?.text?.isNotBlank() == true) lineContent(relative)
                }
            }
        }
    }
}
