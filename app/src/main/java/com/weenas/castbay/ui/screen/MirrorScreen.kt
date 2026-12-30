package com.weenas.castbay.ui.screen

import com.weenas.castbay.ui.usingKeys
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.text.format.DateFormat
import android.widget.Toast
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import com.weenas.castbay.util.Log
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.graphics.BitmapFactory
import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import com.weenas.castbay.service.DacpClient
import com.weenas.castbay.service.NowPlaying
import com.weenas.castbay.service.StatsFormat
import com.weenas.castbay.service.Lyrics
import com.weenas.castbay.service.LyricsResult
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.res.stringResource
import com.weenas.castbay.BuildConfig
import com.weenas.castbay.R
import com.weenas.castbay.ui.AppBackground
import com.weenas.castbay.ui.CrystalButton
import com.weenas.castbay.ui.CrystalSurface
import androidx.compose.ui.res.painterResource
import com.weenas.castbay.ui.VolumeIndicator
import com.weenas.castbay.ui.Backdrop
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import com.weenas.castbay.ui.MediaIcons
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.weenas.castbay.ui.theme.LocalReducedMotion
import com.weenas.castbay.ui.theme.Palette
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import com.weenas.castbay.service.PictureLayout
import com.weenas.castbay.service.ReceiverSettings
import androidx.activity.compose.BackHandler
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.font.FontFamily
import com.weenas.castbay.service.NetworkStatus
import com.weenas.castbay.service.BrowserCastPairingState
import com.weenas.castbay.ui.HomeLayoutMode
import com.weenas.castbay.ui.NetworkSettingsTarget
import com.weenas.castbay.ui.formatHomeClock
import com.weenas.castbay.ui.formatPairingCode
import com.weenas.castbay.ui.homeLayoutMode
import com.weenas.castbay.ui.networkSettingsTargets
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import com.weenas.castbay.ui.settingValueLabel
import com.weenas.castbay.ui.QrCode
import kotlinx.coroutines.delay
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.util.Locale
import com.weenas.castbay.service.AirPlayConnectionState
import com.weenas.castbay.service.ReceiverIssue
import com.weenas.castbay.service.ReceiverIssueMessages
import com.weenas.castbay.viewmodel.AirPlayViewModel
import com.weenas.castbay.ui.timedMeasure
import com.weenas.castbay.ui.timedComposition
import com.weenas.castbay.ui.Pressable
import com.weenas.castbay.ui.PressableButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MirrorScreen(viewModel: AirPlayViewModel) {
    val state by viewModel.state.collectAsState()

    // Mirroring and AirPlay video own the whole screen: no app bar, no padding, just the picture.
    val stream = state.streamInfo
    if (state.connectionState == AirPlayConnectionState.Streaming &&
        (stream.isVideoPlayback || stream.isAudioOnly || stream.isMirroring)
    ) {
        val settings by viewModel.settings.collectAsState()
        val kind = when {
            stream.isVideoPlayback -> StreamKind.VIDEO
            stream.isAudioOnly -> StreamKind.AUDIO
            else -> StreamKind.MIRRORING
        }
        // The TV's own screen saver (and its screen-off timer) counts from the last key press: a cast
        // that nobody touches the remote for must still keep the screen on. The music screen and the
        // video player did this for themselves; the mirroring picture did not.
        val view = LocalView.current
        DisposableEffect(view) {
            view.keepScreenOn = true
            onDispose { view.keepScreenOn = false }
        }
        var menuOpen by remember(kind) { mutableStateOf(false) }
        var playerMode by rememberSaveable(stream.sender, kind) {
            mutableStateOf(
                if (kind == StreamKind.AUDIO && settings.showLyrics) CrystalPlayerMode.LYRICS
                else CrystalPlayerMode.PLAYER
            )
        }
        // Where the quick menu is, so a tap on it doesn't count as a tap on the picture.
        var menuBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
        // The playing content takes D-pad focus, and gets it back when the quick menu closes.
        val contentFocus = remember(kind) { FocusRequester() }
        LaunchedEffect(kind, menuOpen) {
            if (!menuOpen) contentFocus.requestFocus()
        }
        var pictureNotice by remember(kind) { mutableStateOf<String?>(null) }
        LaunchedEffect(pictureNotice) {
            if (pictureNotice != null) {
                delay(2000)
                pictureNotice = null
            }
        }
        BackHandler(enabled = menuOpen) { menuOpen = false }
        // Back leaves casting only when pressed twice, so a stray press doesn't cut it off.
        var backArmed by remember(kind) { mutableStateOf(false) }
        BackHandler(enabled = !menuOpen) {
            if (backArmed) viewModel.endCasting() else backArmed = true
        }
        LaunchedEffect(backArmed) {
            if (backArmed) {
                delay(BACK_AGAIN_WINDOW_MS)
                backArmed = false
            }
        }
        // Lyrics for the music screen (here, as the screen saver needs to know whether any are showing).
        val song = stream.nowPlaying
        // Waits a moment before looking up: the length usually arrives after the title.
        val wantsLyrics = settings.showLyrics || playerMode != CrystalPlayerMode.PLAYER
        val lyrics by produceState<LyricsLookup>(LyricsLookup.Pending, kind, wantsLyrics, song.title, song.artist, song.durationSec.toInt()) {
            value = LyricsLookup.Pending
            val title = song.title
            if (kind != StreamKind.AUDIO || !wantsLyrics) return@produceState
            if (title.isNullOrBlank()) {
                value = LyricsLookup.None
                return@produceState
            }
            delay(LYRICS_LOOKUP_DELAY_MS)
            // The site is sometimes busy for a while: shows "no lyrics" meanwhile and asks again
            // later while the song plays (a new song restarts this).
            var retries = 0
            while (true) {
                val result = withContext(Dispatchers.IO) {
                    viewModel.findLyrics(title, song.artist, song.album, song.durationSec)
                }
                if (result is LyricsResult.Found) {
                    value = LyricsLookup.Found(result.lyrics)
                    return@produceState
                }
                if (result == LyricsResult.Instrumental) {
                    value = LyricsLookup.Instrumental
                    return@produceState
                }
                value = LyricsLookup.None
                if (result != LyricsResult.Failed || retries == LYRICS_RETRY_DELAYS_MS.size) return@produceState
                delay(LYRICS_RETRY_DELAYS_MS[retries++])
            }
        }
        // The music screen's screen saver; the quick menu or another phone casting wakes it.
        // Scrolling lyrics don't burn in, and someone is probably reading them.
        val saver = key(stream.sender, stream.isDlna) {
            val showingLyrics = playerMode != CrystalPlayerMode.PLAYER && lyrics is LyricsLookup.Found
            rememberMusicScreenSaver(kind == StreamKind.AUDIO && !menuOpen && !showingLyrics, settings.screenSaver, viewModel)
        }
        val saverShift = animatedSaverShift(saver)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    // Down and Menu are free during playback (left/right/OK control it).
                    if (menuOpen || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    if (event.key != Key.Menu && (kind == StreamKind.AUDIO || event.key != Key.DirectionDown)) return@onPreviewKeyEvent false
                    menuOpen = true
                    true
                }
                // Touch screens (car head units have no Down key): a tap opens or closes the
                // quick menu. Video and mirroring have no buttons of their own, so every tap
                // there counts (seen first, whatever the player's view does with it) except one
                // on the menu itself; on the music screen, only taps its buttons don't take.
                .pointerInput(kind) {
                    val pass = if (kind == StreamKind.AUDIO) PointerEventPass.Final else PointerEventPass.Initial
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
                        var up: PointerInputChange? = null
                        while (true) {
                            val change = awaitPointerEvent(pass).changes.firstOrNull { it.id == down.id } ?: break
                            // A drag (or a slide on the seek bar) isn't a tap.
                            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
                            if (!change.pressed) {
                                up = change
                                break
                            }
                        }
                        val onMenu = menuOpen && menuBounds?.contains(down.position) == true
                        val taken = kind == StreamKind.AUDIO && (up?.isConsumed ?: true)
                        val tap = "Tap ${if (up == null) "cancelled" else "up"}, menu ${if (menuOpen) "open" else "closed"}" +
                            (if (onMenu) ", on the menu" else "") + (if (taken) ", taken by a control" else "")
                        Log.d("CastBayTouch", tap)
                        com.weenas.castbay.util.Diagnostics.record("touch", "$tap (${kind.name.lowercase()})")
                        if (up != null && !onMenu && !taken) menuOpen = !menuOpen
                    }
                }
        ) {
            val contentModifier = Modifier.focusRequester(contentFocus)
            when (kind) {
                StreamKind.VIDEO -> VideoPlayback(
                    viewModel = viewModel, player = viewModel.videoPlayer, pictureMode = settings.pictureMode,
                    awaitingNext = stream.awaitingNext && !stream.awaitingNextQuietly,
                    modifier = contentModifier
                )
                StreamKind.AUDIO -> {
                    AudioPlayback(
                        stream = stream,
                        mode = playerMode,
                        onMode = { playerMode = it },
                        onSettings = viewModel::navigateToSettings,
                        onCommand = viewModel::remoteControl,
                        onSkip = viewModel::skipMusic,
                        canChangeTrack = !stream.isDlna && (!stream.isMiPlay || stream.miPlayRemoteControlsReady),
                        showSideControls = !stream.isMiPlay || stream.miPlayRemoteControlsReady,
                        onSeek = if (stream.isDlna) viewModel::seekMusic else null,
                        lyrics = (lyrics as? LyricsLookup.Found)?.lyrics,
                        spinCover = settings.coverSpin,
                        // Not while the screen saver dims or blanks the screen.
                        coverTurns = saver.level == SaverLevel.AWAKE,
                        lyricsNote = when (lyrics) {
                            LyricsLookup.None -> stringResource(R.string.lyrics_none)
                            LyricsLookup.Instrumental -> stringResource(R.string.lyrics_instrumental)
                            else -> null
                        },
                        menuOpen = menuOpen,
                        playFocus = contentModifier,
                        modifier = Modifier.offset { saverShift }
                    )
                }
                StreamKind.MIRRORING -> MirroringVideo(viewModel = viewModel, streamInfo = stream, pictureMode = settings.pictureMode, modifier = contentModifier)
            }
            if (kind == StreamKind.AUDIO) {
                ScreenSaverOverlay(saver)
            }
            val senderVolume by viewModel.senderVolume.collectAsState()
            VolumeIndicator(senderVolume, Modifier.align(Alignment.BottomEnd).padding(end = 48.dp, bottom = 40.dp))
            if (settings.showStats) {
                // On the music screen the top left holds the casting badge.
                val corner = if (kind == StreamKind.AUDIO) Alignment.TopEnd else Alignment.TopStart
                StatsOverlay(viewModel, Modifier.align(corner).padding(24.dp))
            }
            if (backArmed) {
                Text(
                    stringResource(R.string.press_back_again),
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 64.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 28.dp, vertical = 14.dp)
                )
            }
            pictureNotice?.let { mode ->
                Text(
                    stringResource(R.string.picture_mode_notice, settingValueLabel(mode)),
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                )
            }
            if (menuOpen) {
                QuickMenu(
                    viewModel = viewModel,
                    hasPicture = kind != StreamKind.AUDIO,
                    player = if (kind == StreamKind.VIDEO) viewModel.videoPlayer else null,
                    onDismiss = { menuOpen = false },
                    onPictureModeChanged = { pictureNotice = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 48.dp, vertical = 32.dp)
                        .onGloballyPositioned { menuBounds = it.boundsInParent() }
                )
            }
        }
        return
    }

    // Back twice on the home screen stops receiving and quits; Home leaves it receiving.
    val activity = LocalContext.current as? android.app.Activity
    var quitArmed by remember { mutableStateOf(false) }
    // Quitting: "Stopping…" while the app closes, rather than "Starting…" as the stopped
    // receiver goes idle.
    var quitting by remember { mutableStateOf(false) }
    BackHandler {
        if (quitArmed) {
            quitting = true
            activity?.finish()
            viewModel.stopServer()
        } else {
            quitArmed = true
        }
    }
    LaunchedEffect(quitArmed) {
        if (quitArmed) {
            delay(BACK_AGAIN_WINDOW_MS)
            quitArmed = false
        }
    }
    // No app bar: the name is on screen already, and Settings sits beside the main button.
    AppBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (quitArmed) {
                // Below the home buttons (a 540 dp tall screen leaves room only near the edge),
                // and over them.
                Text(
                    stringResource(R.string.press_back_to_quit),
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .zIndex(1f)
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 28.dp, vertical = 14.dp)
                )
            }
            when (state.connectionState) {
                AirPlayConnectionState.Idle -> IdleScreen(viewModel = viewModel, stopping = quitting)
                AirPlayConnectionState.Discovering -> DiscoveringScreen(
                    viewModel = viewModel,
                    issue = state.receiverIssue
                )
                // Same screen as Idle ("Starting…"), so starting doesn't flash an extra screen.
                AirPlayConnectionState.Registering -> IdleScreen(viewModel = viewModel)
                AirPlayConnectionState.AdvertisingOnly -> AdvertisingOnlyScreen(
                    onStop = { viewModel.stopServer() }
                )
                AirPlayConnectionState.Connecting -> ConnectingScreen(viewModel, state.streamInfo)
                AirPlayConnectionState.Connected -> ConnectedScreen(
                    viewModel = viewModel,
                    streamInfo = state.streamInfo
                )
                AirPlayConnectionState.Streaming -> StreamingScreen(
                    viewModel = viewModel,
                    streamInfo = state.streamInfo
                )
                AirPlayConnectionState.Disconnected -> DisconnectedScreen(
                    issue = state.receiverIssue,
                    onStart = { viewModel.startServer() }
                )
                AirPlayConnectionState.Error -> ErrorScreen(
                    issue = state.receiverIssue,
                    onRetry = { viewModel.startServer() },
                    onDiagnostics = { viewModel.navigateToDiagnostics() }
                )
            }
        }
    }
}


/** Before the receiver is up: starting as the app opens, or [stopping] as it quits. */
@Composable
fun IdleScreen(viewModel: AirPlayViewModel, stopping: Boolean = false) {
    HomeScreen(viewModel) {
        // As "Waiting for a connection…", which it turns into a moment later.
        Text(
            stringResource(if (stopping) R.string.stopping else R.string.starting),
            color = Color.White,
            fontSize = 28.sp,
            lineHeight = 36.sp
        )
    }
}

@Composable
fun DiscoveringScreen(viewModel: AirPlayViewModel, issue: ReceiverIssue? = null) {
    val network by viewModel.network.collectAsState()
    val ready = issue == null && network.type != NetworkStatus.Type.NONE
    HomeScreen(viewModel) {
        CrystalSurface(radius = 30.dp) {
            Row(Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(11.dp).background(if (ready) Palette.Green else Palette.SecondaryLabel, CircleShape))
                Text(when {
                    issue != null -> receiverIssueText(issue)
                    ready -> stringResource(R.string.crystal_receiver_ready)
                    else -> stringResource(R.string.no_network)
                }, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (ready) {
            Spacer(Modifier.height(9.dp))
            Text(stringResource(R.string.crystal_cast_hint), color = Palette.SecondaryLabel, fontSize = 16.sp)
        }
    }
}

@Composable
private fun HomeScreen(viewModel: AirPlayViewModel, showNotice: Boolean = true, status: @Composable ColumnScope.() -> Unit) {
    val crashNotice by viewModel.crashNotice.collectAsState()
    val consentNeeded by viewModel.consentNeeded.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val network by viewModel.network.collectAsState()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.refreshNetwork() }
    val screen = LocalConfiguration.current
    val compact = screen.screenHeightDp < 420
    val stacked = screen.screenWidthDp < 750
    val pad = if (compact) 18.dp else 30.dp

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = pad, end = pad, top = 36.dp, bottom = pad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val logoSize = if (compact) 57.dp else 94.dp
            CrystalSurface(Modifier.size(logoSize), highlighted = true, contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.ic_castbay_mark), null, Modifier.size(logoSize * .72f))
            }
            Spacer(Modifier.height(if (compact) 5.dp else 12.dp))
            Text(stringResource(R.string.app_name), fontSize = if (compact) 40.sp else 62.sp,
                lineHeight = if (compact) 48.sp else 72.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.crystal_receiver), color = Palette.SecondaryLabel, fontSize = 14.sp, letterSpacing = 3.sp)
            Spacer(Modifier.height(if (compact) 9.dp else 20.dp))
            val notice = crashNotice
            when {
                notice != null && showNotice -> CrashNoticeCard(notice, viewModel)
                consentNeeded && showNotice -> ConsentCard(viewModel)
                else -> status()
            }
            Spacer(Modifier.height(if (compact) 10.dp else 22.dp))
            val cards: @Composable () -> Unit = {
                NetworkCard(R.string.crystal_receiver_name, settings.advertisedName, MediaIcons.Tv)
                NetworkCard(R.string.info_network, networkLabel(network), MediaIcons.AirPlay)
                NetworkCard(R.string.info_ip, network.ipv4.joinToString(", ").ifEmpty { "—" }, MediaIcons.Tv)
            }
            if (stacked) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { cards() }
            else Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { cards() }

            if (network.type == NetworkStatus.Type.WIFI && network.ssid == null && !viewModel.canReadWifiName()) {
                TextButton(onClick = { permission.launch(Manifest.permission.ACCESS_FINE_LOCATION) }) {
                    Text(stringResource(R.string.show_wifi_name))
                }
            }
            if (BuildConfig.REMOTE_CAST_ENABLED && settings.webCastingEnabled) {
                val pairing by viewModel.browserCastPairingState.collectAsState()
                BrowserCastPairingCard(pairing, viewModel::refreshBrowserCastPairing)
            }
        }
        Row(Modifier.align(Alignment.TopEnd).padding(horizontal = pad, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CrystalButton(onClick = viewModel::navigateToHelp,
                modifier = if (viewModel.homeFocus == "help" && !consentNeeded) Modifier.initialFocus() else Modifier) {
                Text(stringResource(R.string.help))
            }
            NetworkHomeAction(viewModel)
            CrystalButton(onClick = viewModel::navigateToSettings,
                modifier = if (viewModel.homeFocus == "settings" && !consentNeeded) Modifier.initialFocus() else Modifier) {
                Text("⚙", fontSize = 19.sp)
                Text(stringResource(R.string.settings))
            }
        }
    }
}

@Composable
private fun NetworkCard(label: Int, value: String, icon: ImageVector) {
    CrystalSurface(Modifier.width(220.dp), radius = 19.dp) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Palette.Blue, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(label), color = Palette.SecondaryLabel, fontSize = 13.sp)
                Text(value, maxLines = 1, modifier = Modifier.marquee(), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * After a crash in the last run (with Send error reports off): asks whether to send a problem
 * report, then says how that went. In the status's place; Up from the buttons reaches it.
 */
@Composable
private fun CrashNoticeCard(notice: AirPlayViewModel.CrashNotice, viewModel: AirPlayViewModel) {
    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            when (notice) {
                AirPlayViewModel.CrashNotice.Ask -> stringResource(R.string.crash_ask)
                AirPlayViewModel.CrashNotice.Sending -> stringResource(R.string.crash_sending)
                is AirPlayViewModel.CrashNotice.Sent -> stringResource(R.string.crash_sent, notice.id)
                AirPlayViewModel.CrashNotice.Failed -> stringResource(R.string.crash_failed)
            },
            fontSize = 16.sp,
            color = Color.White,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        CompositionLocalProvider(LocalHomeButtonMinWidth provides 96.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when (notice) {
                    AirPlayViewModel.CrashNotice.Ask -> {
                        PressableButton(stringResource(R.string.crash_send), onClick = { viewModel.sendCrashReport() }, minWidth = LocalHomeButtonMinWidth.current)
                        PressableButton(stringResource(R.string.crash_dismiss), onClick = { viewModel.dismissCrashNotice() }, muted = true, minWidth = LocalHomeButtonMinWidth.current)
                    }
                    AirPlayViewModel.CrashNotice.Sending -> {}
                    else -> PressableButton(stringResource(R.string.crash_ok), onClick = { viewModel.dismissCrashNotice() }, muted = true, minWidth = LocalHomeButtonMinWidth.current)
                }
            }
        }
    }
}

/**
 * Asked once, in the status's place: whether to send anonymous statistics and error reports. Both
 * start off, and each button turns its own choice on or off; Done applies them (all off is a no).
 */
@Composable
private fun ConsentCard(viewModel: AirPlayViewModel) {
    var statistics by remember { mutableStateOf(false) }
    var errorReports by remember { mutableStateOf(false) }
    val on = stringResource(R.string.on)
    val off = stringResource(R.string.off)
    fun state(enabled: Boolean) = if (enabled) on else off
    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.consent_title), fontSize = 18.sp, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(stringResource(R.string.consent_note), fontSize = 14.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        CompositionLocalProvider(LocalHomeButtonMinWidth provides 96.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PressableButton(stringResource(R.string.consent_stats, state(statistics)), onClick = { statistics = !statistics }, modifier = Modifier.initialFocus(), muted = !statistics, minWidth = LocalHomeButtonMinWidth.current)
                PressableButton(stringResource(R.string.consent_errors, state(errorReports)), onClick = { errorReports = !errorReports }, muted = !errorReports, minWidth = LocalHomeButtonMinWidth.current)
            }
            PressableButton(stringResource(R.string.consent_done), onClick = { viewModel.answerConsent(statistics, errorReports) }, minWidth = LocalHomeButtonMinWidth.current)
        }
    }
}

@Composable
private fun NetworkHomeAction(viewModel: AirPlayViewModel) {
    val network by viewModel.network.collectAsState()
    val label = stringResource(R.string.info_network)
    val context = LocalContext.current
    Pressable(
        onClick = {
            if (!openNetworkSettings(context, network.type)) {
                Toast.makeText(context, context.getString(R.string.network_settings_unavailable), Toast.LENGTH_SHORT).show()
            }
        },
        label = label,
        focusedScale = 1.06f,
        focusShape = RoundedCornerShape(50),
        focusBorderColor = Color.Transparent,
        modifier = Modifier
            .height(44.dp)
            .widthIn(min = 48.dp)
    ) { pressState ->
        val focused = pressState.focused
        val contentColor = if (focused) APPLE_FOCUS_CONTENT else Color.White.copy(alpha = 0.92f)
        Row(
            Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(if (focused) APPLE_FOCUS_SURFACE else Color.Transparent)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkGlyph(network.type, contentColor, Modifier.size(24.dp))
            if (focused) Text(label, color = contentColor, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 120.dp))
        }
    }
}

@Composable
private fun NetworkGlyph(type: NetworkStatus.Type, color: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val stroke = Stroke(width = size.minDimension * 0.09f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.72f)
        when (type) {
            NetworkStatus.Type.WIFI -> {
                for (scale in listOf(0.8f, 0.55f, 0.3f)) {
                    drawArc(color, 225f, 90f, false,
                        androidx.compose.ui.geometry.Offset(center.x - size.width * scale / 2f, center.y - size.height * scale / 2f),
                        androidx.compose.ui.geometry.Size(size.width * scale, size.height * scale), style = stroke)
                }
                drawCircle(color, size.minDimension * 0.07f, center)
            }
            NetworkStatus.Type.ETHERNET -> {
                val left = size.width * 0.22f
                val top = size.height * 0.22f
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(left, top),
                    androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.50f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.minDimension * 0.08f), style = stroke)
                for (i in 0..2) {
                    val x = size.width * (0.38f + i * 0.12f)
                    drawLine(color, androidx.compose.ui.geometry.Offset(x, size.height * 0.72f),
                        androidx.compose.ui.geometry.Offset(x, size.height * 0.88f), stroke.width)
                }
            }
            NetworkStatus.Type.OTHER -> {
                drawCircle(color, size.minDimension * 0.30f, center, style = stroke)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.14f),
                    androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.46f), stroke.width)
            }
            NetworkStatus.Type.NONE -> {
                drawCircle(color, size.minDimension * 0.30f, center, style = stroke)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.24f, size.height * 0.24f),
                    androidx.compose.ui.geometry.Offset(size.width * 0.76f, size.height * 0.76f), stroke.width)
            }
        }
    }
}

private fun openNetworkSettings(context: android.content.Context, type: NetworkStatus.Type): Boolean {
    val packageManager = context.packageManager
    for (target in networkSettingsTargets(type)) {
        val intent = when (target) {
            NetworkSettingsTarget.XIAOMI_ETHERNET -> Intent("com.xiaomi.mitv.settings.ETHERNET_SETTINGS")
            NetworkSettingsTarget.XIAOMI_WIFI -> Intent().setComponent(ComponentName(
                "com.xiaomi.mitv.settings", "com.xiaomi.mitv.settings.MitvWifiActivity"
            ))
            NetworkSettingsTarget.ANDROID_TV_NETWORK -> Intent().setComponent(ComponentName(
                "com.android.tv.settings", "com.android.tv.settings.connectivity.NetworkActivity"
            ))
            NetworkSettingsTarget.WIFI_SETTINGS -> Intent(Settings.ACTION_WIFI_SETTINGS)
            NetworkSettingsTarget.SYSTEM_SETTINGS -> Intent(Settings.ACTION_SETTINGS)
            NetworkSettingsTarget.TCL_SETTINGS -> Intent().setComponent(ComponentName(
                "com.tcl.settings", "com.tcl.settings.ui.MainActivity"
            ))
        }
        val opened = runCatching {
            val activity = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
                ?: return@runCatching false
            if (!activity.enabled || !activity.exported) return@runCatching false
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
        if (opened) return true
    }
    return false
}

private enum class HomeActionKind { SETTINGS, HELP }

private val APPLE_FOCUS_SURFACE = Color(0xFFF5F5F7)
private val APPLE_FOCUS_CONTENT = Color(0xFF1D1D1F)
private val HOME_GLASS_SURFACE = Palette.Glass
private val HOME_GLASS_EDGE = Palette.Hairline
private val HOME_GLASS_SHAPE = RoundedCornerShape(28.dp)

/** The focused shortcut expands to show its name; the icons retain a sofa-friendly hit target. */
@Composable
private fun HomeAction(
    label: String,
    kind: HomeActionKind,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
    onClick: () -> Unit
) {
    Box {
        Pressable(
            onClick = onClick,
            label = label,
            focusedScale = 1.06f,
            focusShape = RoundedCornerShape(50),
            focusBorderColor = Color.Transparent,
            modifier = modifier
                .height(44.dp)
                .widthIn(min = 48.dp)
        ) { pressState ->
            val focused = pressState.focused
            val surfaceColor = if (focused) APPLE_FOCUS_SURFACE else Color.Transparent
            val contentColor = if (focused) APPLE_FOCUS_CONTENT else Color.White.copy(alpha = 0.92f)
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(surfaceColor)
                    .padding(horizontal = if (focused) 16.dp else 15.dp),
                horizontalArrangement = Arrangement.spacedBy(if (focused) 10.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeActionGlyph(kind, contentColor, Modifier.size(24.dp))
                if (focused) Text(label, color = contentColor, fontSize = 17.sp, maxLines = 1)
            }
        }
        if (badge) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp).size(9.dp)
                    .clip(CircleShape).background(BADGE_COLOR)
            )
        }
    }
}

@Composable
private fun HomeButtons(viewModel: AirPlayViewModel, focusFirst: Boolean = true) {
    val focused = viewModel.homeFocus
    val update by viewModel.update.collectAsState()
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = com.weenas.castbay.ui.theme.Palette.Glass,
        border = BorderStroke(1.dp, com.weenas.castbay.ui.theme.Palette.Hairline),
    ) {
        CompositionLocalProvider(LocalHomeButtonMinWidth provides 112.dp) {
            FlowRow(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HomeButton(
                    stringResource(R.string.settings),
                    if (focusFirst && focused == "settings") Modifier.initialFocus() else Modifier,
                    inCapsule = true,
                    onClick = { viewModel.navigateToSettings() }
                )
                HomeButton(
                    stringResource(R.string.help),
                    if (focusFirst && focused == "help") Modifier.initialFocus() else Modifier,
                    inCapsule = true,
                    onClick = { viewModel.navigateToHelp() }
                )
            }
        }
    }
}

@Composable
private fun HomeActionGlyph(kind: HomeActionKind, tint: Color, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val color = tint
            val stroke = Stroke(width = size.minDimension * 0.09f)
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            when (kind) {
                HomeActionKind.SETTINGS -> {
                    // Compact gear icon, matching the familiar settings affordance.
                    val radius = size.minDimension * 0.43f
                    val centerRadius = size.minDimension * 0.15f
                    val path = androidx.compose.ui.graphics.Path()
                    path.fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                    val toothCount = 8
                    for (point in 0 until toothCount * 4) {
                        val angle = -Math.PI / 2 + point * (2 * Math.PI / (toothCount * 4))
                        val r = if (point % 4 == 1 || point % 4 == 2) radius else radius * 0.78f
                        val x = center.x + kotlin.math.cos(angle).toFloat() * r
                        val y = center.y + kotlin.math.sin(angle).toFloat() * r
                        if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    path.addOval(
                        androidx.compose.ui.geometry.Rect(
                            center.x - centerRadius,
                            center.y - centerRadius,
                            center.x + centerRadius,
                            center.y + centerRadius
                        )
                    )
                    drawPath(path, color)
                    drawCircle(color, centerRadius, center, style = stroke)
                }
                HomeActionKind.HELP -> {
                    drawCircle(color, size.minDimension * 0.40f, center, style = stroke)
                }
            }
        }
        if (kind != HomeActionKind.SETTINGS) {
            Text(if (kind == HomeActionKind.HELP) "?" else "i", color = tint, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** The update dot on About. */
private val BADGE_COLOR = Color(0xFFFF453A)

private val LocalHomeButtonMinWidth = staticCompositionLocalOf { 160.dp }

/** A home/Settings button. The focused one gets a white outline, visible from the sofa. */
@Composable
fun HomeButton(
    text: String,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    inCapsule: Boolean = false,
    /** A dot at the top right, e.g. on About when a newer version is out. */
    badge: Boolean = false,
    onClick: () -> Unit
) {
    com.weenas.castbay.ui.components.Pressable(
        onClick = onClick,
        modifier = modifier,
        focusedScale = 1.06f,
    ) { state ->
        val bg = when {
            state.focused -> com.weenas.castbay.ui.theme.Palette.Focus
            inCapsule -> Color.Transparent
            muted -> com.weenas.castbay.ui.theme.Palette.Fill
            else -> com.weenas.castbay.ui.theme.Palette.FillStrong
        }
        val fg = when {
            state.focused -> com.weenas.castbay.ui.theme.Palette.OnFocus
            muted -> com.weenas.castbay.ui.theme.Palette.SecondaryLabel
            else -> com.weenas.castbay.ui.theme.Palette.Label
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(44.dp)
                .widthIn(min = LocalHomeButtonMinWidth.current)
                .clip(RoundedCornerShape(50))
                .background(bg)
                .then(if (badge) Modifier.drawWithContent {
                    drawContent()
                    val radius = 5.dp.toPx()
                    drawCircle(BADGE_COLOR, radius, androidx.compose.ui.geometry.Offset(size.width - radius * 2.4f, radius * 2.4f))
                } else Modifier)
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = text,
                style = com.weenas.castbay.ui.theme.Type.Headline,
                color = fg,
            )
        }
    }
}

/**
 * Whether the home screen is short (a car display or a phone on its side, under ~500 dp; a
 * 1080p TV is ~540 dp): its status area then takes less room, so the buttons stay in view.
 */
private val BROWSER_PAIRING_SHORT_HEIGHT = 500.dp

@Composable
private fun BrowserCastPairingCard(state: BrowserCastPairingState, onRefresh: () -> Unit) {
    val configuration = LocalConfiguration.current
    val qrSize = when {
        configuration.screenHeightDp < BROWSER_PAIRING_SHORT_HEIGHT.value.toInt() -> 112.dp
        configuration.screenWidthDp >= 840 -> 176.dp
        else -> 144.dp
    }
    val code = state.displayedCode
    val isReady = state is BrowserCastPairingState.Ready
    val contentAlpha by animateFloatAsState(if (isReady) 1f else 0.42f, tween(180), label = "pairing-code-state")
    val qrUrl = code?.let { "https://cast.weenas.com/?code=$it" }
    val qrBitmap = remember(qrUrl) { qrUrl?.let { QrCode.bitmap(it, 320)?.asImageBitmap() } }
    Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).height(400.dp)
            .clip(HOME_GLASS_SHAPE)
            .background(HOME_GLASS_SURFACE)
            .border(1.dp, HOME_GLASS_EDGE, HOME_GLASS_SHAPE)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.pairing_scan_or_open), color = Color(0xFFE0E0E5), fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(stringResource(R.string.web_cast_home_url), color = Color(0xFF79D9F7), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Box(Modifier.size(qrSize).graphicsLayer { alpha = contentAlpha }, contentAlignment = Alignment.Center) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = stringResource(R.string.web_cast_home_url),
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.08f)))
                }
            }
            Text(
                stringResource(R.string.pairing_enter_code, code?.let(::formatPairingCode) ?: stringResource(R.string.pairing_code_placeholder)),
                color = Color(0xFF79D9F7),
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 10.dp).graphicsLayer { alpha = contentAlpha }
            )
        }
        Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
            when (state) {
                BrowserCastPairingState.Empty,
                is BrowserCastPairingState.Refreshing -> Text(stringResource(R.string.pairing_updating), color = Color(0xFFE0E0E5), fontSize = 15.sp)
                is BrowserCastPairingState.Failed -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.pairing_failed), color = Color(0xFFFFB4AB), fontSize = 14.sp)
                    PressableButton(stringResource(R.string.action_retry), onClick = onRefresh)
                }
                is BrowserCastPairingState.Ready -> PressableButton(stringResource(R.string.pairing_refresh), onClick = onRefresh)
            }
        }
    }
}

@Composable
private fun networkLabel(network: NetworkStatus): String = when (network.type) {
    NetworkStatus.Type.WIFI -> network.ssid?.let { stringResource(R.string.network_wifi_named, it) } ?: stringResource(R.string.network_wifi)
    NetworkStatus.Type.ETHERNET -> stringResource(R.string.network_ethernet)
    NetworkStatus.Type.OTHER -> stringResource(R.string.network_other)
    NetworkStatus.Type.NONE -> stringResource(R.string.network_none)
}

/** One line each: text too long for it scrolls, so the panel's layout never shifts. */
@Composable
fun AdvertisingOnlyScreen(onStop: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.advertising_only_title), color = Color.White, fontSize = 26.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.advertising_only_detail), color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onStop, modifier = Modifier.initialFocus()) { Text(stringResource(R.string.action_stop)) }
    }
}

@Composable
fun ConnectingScreen(viewModel: AirPlayViewModel, streamInfo: com.weenas.castbay.service.StreamInfo) {
    // The home screen stays, with the status saying who is connecting, so nothing flashes in between.
    HomeScreen(viewModel, showNotice = false) {
        Text(
            when {
                streamInfo.senderResponsive -> stringResource(R.string.connected_waiting_for_playback)
                streamInfo.sender.isEmpty() -> stringResource(R.string.connecting)
                else -> stringResource(R.string.connecting_from, streamInfo.sender)
            },
            color = Color.White, fontSize = 28.sp, lineHeight = 36.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            // A very long device name must not push the buttons off the screen.
            maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ConnectedScreen(viewModel: AirPlayViewModel, streamInfo: com.weenas.castbay.service.StreamInfo) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.connected), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.connected_from, streamInfo.sourceName), color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Text("${streamInfo.videoWidth}x${streamInfo.videoHeight}", color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { viewModel.stopServer() }, modifier = Modifier.initialFocus()) {
            Text(stringResource(R.string.action_stop), fontSize = 20.sp)
        }
    }
}

@Composable
fun StreamingScreen(viewModel: AirPlayViewModel, streamInfo: com.weenas.castbay.service.StreamInfo) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.streaming), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(R.string.streaming_source, streamInfo.sourceName), color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { viewModel.stopServer() }, modifier = Modifier.initialFocus()) {
            Text(stringResource(R.string.action_stop), fontSize = 20.sp)
        }
    }
}

/**
 * Audio streaming (e.g. a music app): cover art, track details and progress. The remote's
 * OK and left/right keys control the sender; media keys reach it through the media session.
 */
@Composable
internal fun MusicControls(
    playing: Boolean,
    onCommand: (DacpClient.Command) -> Unit,
    onSkip: (Boolean) -> Unit,
    canChangeTrack: Boolean,
    showSideControls: Boolean,
    playModifier: Modifier,
    compact: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 9.dp else 18.dp)) {
        val sideSize = if (compact) 39.dp else MEDIA_BUTTON_SIZE
        if (showSideControls && !canChangeTrack) {
            MediaButton(MediaIcons.Back10, R.string.music_rewind, sideSize, iconScale = 0.58f) { onSkip(false) }
        }
        if (showSideControls && canChangeTrack) {
            MediaButton(MediaIcons.Previous, R.string.music_previous, sideSize) {
                onCommand(DacpClient.Command.PREVIOUS)
            }
        }
        MediaButton(
            if (playing) MediaIcons.Pause else MediaIcons.Play,
            if (playing) R.string.music_pause else R.string.music_play,
            if (compact) 52.dp else PLAY_BUTTON_SIZE,
            playModifier,
            primary = true
        ) { onCommand(DacpClient.Command.PLAY_PAUSE) }
        if (showSideControls && canChangeTrack) {
            MediaButton(MediaIcons.Next, R.string.music_next, sideSize) { onCommand(DacpClient.Command.NEXT) }
        }
        if (showSideControls && !canChangeTrack) {
            MediaButton(MediaIcons.Ahead10, R.string.music_fast_forward, sideSize, iconScale = 0.58f) { onSkip(true) }
        }
    }
}

@Composable
private fun MediaButton(
    icon: ImageVector,
    description: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    /** The icon's share of the button; detailed icons (the "10" ones) need more. */
    iconScale: Float = 0.42f,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.12f else 1f, label = "mediaButtonScale")
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // The focused button alone glows, so there is only ever one highlight on screen.
            // Drawn behind (and beyond) the button without taking layout space.
            .then(
                if (focused) {
                    Modifier.drawBehind {
                        drawCircle(
                            Brush.radialGradient(
                                listOf(MUSIC_ACCENT.copy(alpha = 0.45f), Color.Transparent),
                                center = center,
                                radius = this.size.minDimension * 0.85f
                            ),
                            radius = this.size.minDimension * 0.85f
                        )
                    }
                } else {
                    Modifier
                }
            )
            .clip(if (primary) CircleShape else RoundedCornerShape(15.dp))
            .background(if (focused || primary) Palette.Focus else Palette.Glass)
            .then(
                Modifier.border(if (focused) 2.dp else 1.dp, if (focused) Palette.Blue else Palette.Hairline, if (primary) CircleShape else RoundedCornerShape(15.dp))
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = stringResource(description), tint = if (focused || primary) Palette.OnFocus else Palette.Label, modifier = Modifier.size(size * iconScale))
    }
}

private val MEDIA_BUTTON_SIZE = 60.dp

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.marquee(): Modifier = basicMarquee(iterations = Int.MAX_VALUE)

/** A lighter tint of the app's purple, bright enough on dark backdrops (progress, the focus glow). */
private val MUSIC_ACCENT = com.weenas.castbay.ui.theme.Palette.Blue
/**
 * Secondary text on the music screen: translucent white rather than grey, so it keeps its
 * contrast and picks up the tint of the cover's backdrop, as in Apple Music.
 */
private val MUSIC_TEXT_SECONDARY = Color.White.copy(alpha = 0.85f)
private val MUSIC_TEXT_TERTIARY = Color.White.copy(alpha = 0.6f)
private val PLAY_BUTTON_SIZE = 80.dp

/**
 * The album cover, enlarged and blurred under a dark veil, as Apple Music does; the launch
 * artwork when the song has no cover. Cross-fades when the song changes.
 */
@Composable
internal fun MusicBackdrop(coverArt: ByteArray?) {
    val coverKey = remember(coverArt) { coverArt?.contentHashCode() }
    val backdrop by produceState<Backdrop.Result?>(null, coverKey) {
        value = coverArt?.let { cover -> withContext(Dispatchers.Default) { Backdrop.fromCover(cover) } }
    }
    // Remembered: this recomposes with every progress tick, and a fresh wrapper each time made
    // the Crossfade below restart over and over, so the backdrop flickered.
    val blurred = remember(backdrop) { backdrop?.bitmap?.asImageBitmap() }
    // Only fall back while there is no cover at all, not while one is being blurred.
    val image = blurred
    Crossfade(targetState = image, animationSpec = tween(BACKDROP_FADE_MS), label = "backdrop") { current ->
        if (current != null) {
            Image(
                bitmap = current,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    // Light over most covers, darker over bright ones, so white text stays readable.
    val veil by animateFloatAsState(backdrop?.veil ?: FALLBACK_VEIL, tween(BACKDROP_FADE_MS), label = "veil")
    Box(
        Modifier.fillMaxSize().background(
            Brush.horizontalGradient(listOf(Palette.Background.copy(alpha = veil * 0.85f),
                Palette.Background.copy(alpha = veil), Color(0xFF101A29).copy(alpha = 0.92f)))
        )
    )
    // A faint grain keeps the wide, smooth gradients from showing bands on 8-bit panels.
    val grain = remember { ShaderBrush(ImageShader(Backdrop.grain().asImageBitmap(), TileMode.Repeated, TileMode.Repeated)) }
    Box(modifier = Modifier.fillMaxSize().background(grain, alpha = GRAIN_ALPHA))
}

private const val BACKDROP_FADE_MS = 700
/** Over the launch artwork, for songs without a cover. */
private const val FALLBACK_VEIL = 0.6f
private const val GRAIN_ALPHA = 0.04f

/** A song's lyrics: being looked up, found, or known to be unavailable. */
private sealed interface LyricsLookup {
    data object Pending : LyricsLookup
    data object None : LyricsLookup
    data object Instrumental : LyricsLookup
    data class Found(val lyrics: Lyrics) : LyricsLookup
}

private const val LYRICS_LOOKUP_DELAY_MS = 1500L
/** When a lookup failed (site busy or unreachable), how long to wait before each new try. */
private val LYRICS_RETRY_DELAYS_MS = listOf(15_000L, 30_000L, 60_000L)

internal fun formatTime(seconds: Double): String {
    val total = seconds.toInt().coerceAtLeast(0)
    return "%d:%02d".format(total / 60, total % 60)
}

/**
 * Full-screen AirPlay video. The phone stays the main remote; the TV remote can also pause
 * (OK / play-pause) and skip 10 s (left/right, rewind/fast-forward).
 */
@Composable
fun VideoPlayback(
    viewModel: AirPlayViewModel,
    // A parameter, so a new player (the next DLNA episode, after the last one was released)
    // recomposes this even when nothing else about the screen changed.
    player: androidx.media3.common.Player?,
    pictureMode: String,
    awaitingNext: Boolean = false,
    modifier: Modifier = Modifier
) {
    var paused by remember(player) { mutableStateOf(player?.playWhenReady == false) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                paused = !playWhenReady
            }
        }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.DirectionCenter, Key.Enter, Key.MediaPlayPause, Key.MediaPlay, Key.MediaPause ->
                        viewModel.toggleVideoPause()
                    Key.DirectionLeft, Key.MediaRewind -> viewModel.seekVideoBy(-SEEK_STEP_SEC)
                    Key.DirectionRight, Key.MediaFastForward -> viewModel.seekVideoBy(SEEK_STEP_SEC)
                    else -> return@onKeyEvent false
                }
                true
            }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    // Spinner while loading or rebuffering, so a slow start isn't a black screen.
                    setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    keepScreenOn = true
                    // Keys are handled by the Compose container above.
                    isFocusable = false
                }
            },
            update = {
                it.player = player
                it.resizeMode = when (pictureMode) {
                    ReceiverSettings.PICTURE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    ReceiverSettings.PICTURE_STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            onRelease = { it.player = null },
            modifier = Modifier.fillMaxSize()
        )
        // Shown only if the wait lasts: iQiyi's next episode usually comes within a second.
        var waitShown by remember { mutableStateOf(false) }
        LaunchedEffect(awaitingNext) {
            waitShown = false
            if (awaitingNext) {
                kotlinx.coroutines.delay(AWAITING_NEXT_TEXT_DELAY_MS)
                waitShown = true
            }
        }
        if (awaitingNext && waitShown) {
            // A DLNA video ended: the app casts the next episode in a few seconds.
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 4.dp, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(24.dp))
                Text(stringResource(R.string.awaiting_next_video), fontSize = 26.sp, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.awaiting_next_video_help), fontSize = 18.sp, color = Color(0xB3FFFFFF))
            }
        } else if (paused && !awaitingNext) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(60.dp))
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center
            ) {
                Text("❚❚", fontSize = 44.sp, color = Color.White)
            }
        }
    }
}

private const val SEEK_STEP_SEC = 10
private const val AWAITING_NEXT_TEXT_DELAY_MS = 1000L
private const val BACK_AGAIN_WINDOW_MS = 3000L

private enum class StreamKind { VIDEO, AUDIO, MIRRORING }

/** "Stats for nerds": what is playing and how, refreshed every second. */
@Composable
fun StatsOverlay(viewModel: AirPlayViewModel, modifier: Modifier = Modifier) {
    var stats by remember { mutableStateOf(viewModel.playbackStats()) }
    LaunchedEffect(Unit) {
        while (true) {
            stats = viewModel.playbackStats()
            delay(1000)
        }
    }
    val current = stats ?: return
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xB3000000))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        StatsLine(current.source, "", bold = true)
        current.video?.let { video ->
            StatsLine(
                "Video",
                listOf(
                    video.codec, StatsFormat.resolution(video.width, video.height),
                    StatsFormat.fps(video.fps), StatsFormat.bitrate(video.bitrateBps)
                ).joinToString(" · ")
            )
            StatsLine("", listOfNotNull(
                video.decoder, video.decodeLatencyMs?.let { "decode $it ms" }, "dropped ${video.droppedFrames}"
            ).joinToString(" · "))
        }
        current.audio?.let { audio ->
            StatsLine(
                "Audio",
                listOf(audio.codec, StatsFormat.audioFormat(audio), StatsFormat.bitrate(audio.bitrateBps))
                    .joinToString(" · ")
            )
            audio.decoder?.let { StatsLine("", it) }
        }
        current.extra.forEach { (label, value) -> StatsLine(label, value) }
    }
}

@Composable
private fun StatsLine(label: String, value: String, bold: Boolean = false) {
    Row {
        Text(
            label,
            color = if (bold) Color.White else Color(0xFFB0B0B0),
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontFamily = FontFamily.Monospace,
            modifier = if (bold) Modifier else Modifier.width(80.dp)
        )
        Text(value, color = Color.White, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
    }
}

/**
 * Full-screen mirrored picture, sized by [pictureMode]: letterboxed to the sender's aspect ratio
 * (Fit), cropped to cover the screen (Fill) or stretched.
 */
@Composable
fun MirroringVideo(
    viewModel: AirPlayViewModel,
    streamInfo: com.weenas.castbay.service.StreamInfo,
    pictureMode: String,
    modifier: Modifier = Modifier
) {
    if (BuildConfig.REMOTE_CAST_ENABLED && streamInfo.isWebCast) {
        BoxWithConstraints(
            modifier = modifier.fillMaxSize().clipToBounds().background(Color.Black).focusable(),
            contentAlignment = Alignment.Center
        ) {
            // Match the native renderer's view bounds to the decoded frame. SurfaceViewRenderer
            // is hosted by Compose with exact measure specs; its internal FIT mode alone does
            // not reliably preserve the source ratio on Android TV SurfaceView implementations.
            val (width, height) = PictureLayout.size(
                pictureMode, maxWidth.value, maxHeight.value, streamInfo.frameWidth, streamInfo.frameHeight
            )
            AndroidView(
                factory = { context -> org.webrtc.SurfaceViewRenderer(context).apply { viewModel.attachBrowserCastRenderer(this) } },
                modifier = Modifier.requiredSize(width.dp, height.dp),
                onRelease = viewModel::detachBrowserCastRenderer
            )
        }
    } else {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            // Focusable so the remote's keys reach the quick menu shortcut.
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        val (width, height) = PictureLayout.size(
            pictureMode, maxWidth.value, maxHeight.value, streamInfo.frameWidth, streamInfo.frameHeight
        )
        val videoModifier = Modifier.requiredSize(width.dp, height.dp)
        AndroidView(
            factory = { context ->
                SurfaceView(context).apply {
                    val videoView = this
                    addOnLayoutChangeListener { view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                        if (left != oldLeft || top != oldTop || right != oldRight || bottom != oldBottom) {
                            val frame = holder.surfaceFrame
                            Log.i(
                                "MirroringVideo",
                                "SurfaceView bounds ${left},${top}-${right},${bottom}; " +
                                    "surfaceFrame ${frame.width()}x${frame.height()} at ${frame.left},${frame.top}"
                            )
                        }
                    }
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            val frame = holder.surfaceFrame
                            Log.i(
                                "MirroringVideo",
                                "Surface created valid=${holder.surface.isValid}; " +
                                    "surfaceFrame ${frame.width()}x${frame.height()} at ${frame.left},${frame.top}; " +
                                    "view=${videoView.width}x${videoView.height}"
                            )
                            viewModel.setVideoSurface(holder.surface)
                        }

                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                            val frame = holder.surfaceFrame
                            Log.i(
                                "MirroringVideo",
                                "Surface changed ${width}x${height} format=$format; " +
                                    "surfaceFrame ${frame.width()}x${frame.height()} at ${frame.left},${frame.top}; " +
                                    "view=${videoView.width}x${videoView.height}"
                            )
                        }

                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            val frame = holder.surfaceFrame
                            Log.i(
                                "MirroringVideo",
                                "Surface destroyed; surfaceFrame ${frame.width()}x${frame.height()} at ${frame.left},${frame.top}; " +
                                    "view=${videoView.width}x${videoView.height}"
                            )
                            viewModel.setVideoSurface(null)
                        }
                    })
                }
            },
            modifier = videoModifier
        )
    }
    }
}

@Composable
fun DisconnectedScreen(issue: ReceiverIssue? = null, onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.disconnected), fontSize = 32.sp, color = Color.White)
        if (issue != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(receiverIssueText(issue), color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onStart, modifier = Modifier.initialFocus()) {
            Text(stringResource(R.string.action_start), fontSize = 20.sp)
        }
    }
}

@Composable
fun ErrorScreen(issue: ReceiverIssue?, onRetry: () -> Unit, onDiagnostics: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.error_title), fontSize = 32.sp, color = Color.Red)
        Spacer(modifier = Modifier.height(16.dp))
        Text(receiverIssueText(issue), color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRetry, modifier = Modifier.initialFocus()) {
            Text(stringResource(R.string.action_retry), fontSize = 20.sp)
        }
        // The diagnostics hold what went wrong and, if the person chooses, upload it with a report ID
        // to quote in a problem report (the upload asks first, there).
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onDiagnostics) {
            Text(stringResource(R.string.diagnostics_title), fontSize = 18.sp)
        }
    }
}

@Composable
private fun receiverIssueText(issue: ReceiverIssue?): String {
    val message = ReceiverIssueMessages.forScreen(issue)
    return message.retryCount?.let { stringResource(message.resourceId, it) } ?: stringResource(message.resourceId)
}

/** Moves D-pad focus to this element when it first appears, so the primary action is one OK press away. */
@Composable
private fun Modifier.initialFocus(): Modifier {
    val requester = remember { FocusRequester() }
    // On a touch screen nothing is focused up front (see usingKeys).
    val keys = usingKeys()
    LaunchedEffect(requester) { if (keys) requester.requestFocus() }
    return focusRequester(requester)
}
