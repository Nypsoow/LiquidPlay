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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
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
    ambientMode: String,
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
        if (karaoke && chromeVisible && !lyrics?.lines.isNullOrEmpty() && !menuOpen) {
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
        AmbientBackdrop(song.coverArt, song.playing && coverTurns && !menuOpen, ambientMode)
        if (karaoke) Box(Modifier.align(Alignment.TopStart).size(1.dp).focusRequester(hiddenFocus).focusable())
        Column(Modifier.fillMaxSize().padding(horizontal = margin, vertical = if (short) 13.dp else 20.dp)) {
            Box(Modifier.fillMaxWidth().height(if (karaoke && !chromeVisible) 0.dp else if (short) 56.dp else 72.dp)) {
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
                            Box(Modifier.fillMaxWidth().height(if (!chromeVisible) 0.dp else if (short) 65.dp else 92.dp)) {
                                androidx.compose.animation.AnimatedVisibility(chromeVisible,
                                    enter = if (reducedMotion) EnterTransition.None else fadeIn(),
                                    exit = if (reducedMotion) ExitTransition.None else fadeOut()) {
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
    if (karaoke) {
        KaraokeLines(lyrics, position, short)
        return
    }
    val current by remember(lyrics, position) { derivedStateOf { lyrics.indexAt(position.value) } }
    val motion = if (LocalReducedMotion.current) 0 else 220
    AnimatedContent(
        current,
        modifier = Modifier.fillMaxWidth().clipToBounds(),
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
                    active -> if (short) 29 else 39
                    else -> if (short) 22 else 29
                }
                val content: @Composable () -> Unit = {
                    Text(
                        line.ifEmpty { " " }, fontSize = font.sp, lineHeight = (font + 5).sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White.copy(alpha = if (active) 1f else if (kotlin.math.abs(relative) == 1) .56f else .31f),
                        maxLines = 2, textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (active) CrystalSurface(Modifier.fillMaxWidth(), highlighted = true) { content() }
                else content()
        }
        Column(horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(if (short) 8.dp else 13.dp)) {
            for (relative in (if (short) -1..1 else -2..2)) {
                if (lyrics.lines.getOrNull(index + relative)?.text?.isNotBlank() == true) lineContent(relative)
            }
        }
    }
}

/** Place measured, wrapped lines around the active line without overlapping on narrow screens. */
@Composable
private fun KaraokeLines(lyrics: Lyrics, position: State<Double>, short: Boolean) {
    // LRC may contain several simultaneous lines. Show them together at their shared timestamp.
    val groups = remember(lyrics) {
        lyrics.lines.groupBy { it.timeSec }.entries.map { (time, lines) ->
            time to lines.map { it.text }.filter { it.isNotBlank() }.distinct().joinToString("\n")
        }
    }
    val current by remember(lyrics, groups, position) {
        derivedStateOf {
            val index = lyrics.indexAt(position.value)
            if (index < 0) -1 else groups.binarySearch { it.first.compareTo(lyrics.lines[index].timeSec) }
        }
    }
    val motion = if (LocalReducedMotion.current) 0 else 240
    val measurer = rememberTextMeasurer(cacheSize = 8)
    AnimatedContent(
        targetState = current, modifier = Modifier.fillMaxSize().clipToBounds(),
        transitionSpec = {
            val direction = if (targetState >= initialState) 1 else -1
            (fadeIn(tween(motion)) + slideInVertically(tween(motion)) { direction * it / 30 }) togetherWith
                (fadeOut(tween(motion)) + slideOutVertically(tween(motion)) { -direction * it / 30 })
        }, label = "karaoke lines"
    ) { index ->
        val offsets = (-1..2).filter { groups.getOrNull(index + it)?.second?.isNotBlank() == true }
        BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val textWidth = (constraints.maxWidth - with(density) { 24.dp.roundToPx() }).coerceAtLeast(1)
        val paddingHeight = with(density) { 8.dp.roundToPx() }
        val availableHeight = constraints.maxHeight
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = {
                offsets.forEach { relative ->
                    val active = relative == 0
                    val font = if (active) (if (short) 38 else 58) else (if (short) 24 else 36)
                    val text = groups[index + relative].second
                    val maxHeight = ((availableHeight * (if (active) .48f else .24f)).toInt() - paddingHeight).coerceAtLeast(1)
                    val weight = if (active) FontWeight.Bold else FontWeight.Medium
                    val fitted = remember(text, font, textWidth, maxHeight, weight, measurer) {
                        var low = 12
                        var high = font
                        while (low < high) {
                            val mid = (low + high + 1) / 2
                            val result = measurer.measure(text, style = TextStyle(
                                fontSize = mid.sp, lineHeight = (mid + 5).sp, fontWeight = weight
                            ), constraints = Constraints(maxWidth = textWidth, maxHeight = maxHeight))
                            if (result.hasVisualOverflow) high = mid - 1 else low = mid
                        }
                        low
                    }
                    Text(
                        text,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        style = TextStyle(fontSize = fitted.sp, lineHeight = (fitted + 5).sp, fontWeight = weight),
                        color = Color.White.copy(alpha = when (relative) { 0 -> 1f; 1, -1 -> .58f; else -> .32f }),
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        ) { measurables, constraints ->
            val height = constraints.maxHeight
            val gap = (if (short) 8.dp else 15.dp).roundToPx()
            val lines = measurables.mapIndexed { i, measurable ->
                val fraction = if (offsets[i] == 0) .48f else .24f
                measurable.measure(constraints.copy(minWidth = 0, minHeight = 0, maxHeight = (height * fraction).toInt().coerceAtLeast(0)))
            }
            val active = offsets.indexOf(0)
            val centreHeight = if (active >= 0) lines[active].height else 0
            layout(constraints.maxWidth, height) {
                if (active >= 0) lines[active].placeRelative(0, (height - centreHeight) / 2)
                var above = (height - centreHeight) / 2 - gap
                for (i in active - 1 downTo 0) {
                    above -= lines[i].height
                    if (above >= 0) lines[i].placeRelative(0, above)
                    above -= gap
                }
                var below = (height + centreHeight) / 2 + gap
                for (i in (active + 1).coerceAtLeast(0) until lines.size) {
                    if (below + lines[i].height <= height) lines[i].placeRelative(0, below)
                    below += lines[i].height + gap
                }
            }
        }
        }
    }
}
