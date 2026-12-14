package com.example.cinestreamtv.player

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.ui.components.AppButton
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppError
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.TextMuted
import com.example.cinestreamtv.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import java.util.Locale

private const val SEEK_STEP_MS = 10_000L
private const val AUTO_HIDE_MS = 4_000L

private val AccentBrush = Brush.linearGradient(listOf(AppAccent, AppAccentLight, AppAccentTwo))

private class AudioOption(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val selected: Boolean
)

@androidx.media3.common.util.UnstableApi
@OptIn(
    ExperimentalTvMaterial3Api::class,
    ExperimentalComposeUiApi::class,
    UnstableApi::class
)
@Composable
fun CineStreamPlayerScreen(
    videoUrl: String,
    movieTitle: String,
    movieId: Int,
    profileId: Int,
    watchProgressDao: WatchProgressDao,
    startPositionMs: Long = 0L,
    onBack: () -> Unit,
    playerViewModel: PlayerViewModel = viewModel()
) {
    val context = LocalContext.current
    val player: Player? = playerViewModel.exoPlayer

    val surfaceFocus = remember { FocusRequester() }
    val audioButtonFocus = remember { FocusRequester() }
    val retryFocus = remember { FocusRequester() }

    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var menuClosedTick by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var audioOptions by remember { mutableStateOf<List<AudioOption>>(emptyList()) }
    var showAudioMenu by remember { mutableStateOf(false) }
    var audioButtonFocused by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun poke() {
        controlsVisible = true
        interactionTick++
    }

    LaunchedEffect(movieId, videoUrl, startPositionMs) {
        playerViewModel.startPlayer(context, videoUrl, startPositionMs)
        runCatching { surfaceFocus.requestFocus() }
    }

    DisposableEffect(Unit) {
        onDispose {
            playerViewModel.pausePlayer()
            playerViewModel.saveWatchProgress(watchProgressDao, profileId, movieId, movieTitle)
        }
    }

    BackHandler {
        if (showAudioMenu) {
            showAudioMenu = false
            menuClosedTick++
        } else {
            onBack()
        }
    }

    DisposableEffect(player) {
        val p = player
        if (p == null) {
            onDispose { }
        } else {
            isPlaying = p.isPlaying
            isBuffering = p.playbackState == Player.STATE_BUFFERING
            audioOptions = p.currentTracks.toAudioOptions()
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onPlaybackStateChanged(state: Int) {
                    isBuffering = state == Player.STATE_BUFFERING
                    if (state == Player.STATE_READY) errorMessage = null
                    if (state == Player.STATE_ENDED) poke()
                }

                override fun onTracksChanged(tracks: Tracks) {
                    audioOptions = tracks.toAudioOptions()
                }

                override fun onPlayerError(error: PlaybackException) {
                    errorMessage = "Playback error (${error.errorCodeName})"
                }
            }
            p.addListener(listener)
            onDispose { p.removeListener(listener) }
        }
    }

    LaunchedEffect(player) {
        val p = player ?: return@LaunchedEffect
        while (true) {
            positionMs = p.currentPosition.coerceAtLeast(0L)
            bufferedMs = p.bufferedPosition.coerceAtLeast(0L)
            if (p.duration > 0) durationMs = p.duration
            delay(250)
        }
    }

    LaunchedEffect(interactionTick, isPlaying, showAudioMenu, audioButtonFocused) {
        if (controlsVisible && isPlaying && !showAudioMenu && !audioButtonFocused) {
            delay(AUTO_HIDE_MS)
            controlsVisible = false
        }
    }

    LaunchedEffect(controlsVisible) {
        if (!controlsVisible) runCatching { surfaceFocus.requestFocus() }
    }

    LaunchedEffect(menuClosedTick) {
        if (menuClosedTick > 0) {
            delay(50)
            runCatching {
                if (controlsVisible && audioOptions.size > 1) audioButtonFocus.requestFocus()
                else surfaceFocus.requestFocus()
            }
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            delay(50)
            runCatching { retryFocus.requestFocus() }
        }
    }

    fun seekBy(deltaMs: Long) {
        playerViewModel.seekBy(deltaMs)
        val max = if (durationMs > 0) durationMs else Long.MAX_VALUE
        positionMs = (positionMs + deltaMs).coerceIn(0L, max)
        poke()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    isFocusable = false
                    this.player = player
                }
            },
            update = { view ->
                if (view.player !== player) view.player = player
            },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(surfaceFocus)
                .focusable()
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (e.key) {
                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.MediaPlayPause -> {
                            if (e.nativeKeyEvent.repeatCount == 0) {
                                playerViewModel.togglePlayPause()
                                poke()
                            }
                            true
                        }
                        Key.DirectionRight, Key.MediaFastForward -> {
                            seekBy(SEEK_STEP_MS)
                            true
                        }
                        Key.DirectionLeft, Key.MediaRewind -> {
                            seekBy(-SEEK_STEP_MS)
                            true
                        }
                        Key.DirectionUp -> {
                            poke()
                            true
                        }
                        Key.DirectionDown -> {
                            if (!controlsVisible) {
                                poke()
                            } else if (audioOptions.size > 1) {
                                runCatching { audioButtonFocus.requestFocus() }
                                interactionTick++
                            }
                            true
                        }
                        else -> false
                    }
                }
        )

        if (isBuffering && errorMessage == null) {
            CircularProgressIndicator(
                color = AppAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(300))
        ) {
            PlayerControls(
                title = movieTitle,
                isPlaying = isPlaying,
                positionMs = positionMs,
                bufferedMs = bufferedMs,
                durationMs = durationMs,
                showAudioButton = audioOptions.size > 1,
                audioButtonModifier = Modifier
                    .focusRequester(audioButtonFocus)
                    .onFocusChanged { audioButtonFocused = it.isFocused }
                    .onPreviewKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionUp) {
                            runCatching { surfaceFocus.requestFocus() }
                            interactionTick++
                            true
                        } else false
                    },
                onAudioClick = { showAudioMenu = true }
            )
        }

        errorMessage?.let { message ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppSurface)
                    .padding(horizontal = 32.dp, vertical = 24.dp)
            ) {
                Text("Couldn't play this video", color = TextPrimary, fontSize = 20.sp)
                Text(message, color = AppError, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppButton(
                        text = "Retry",
                        onClick = {
                            errorMessage = null
                            player?.prepare()
                            player?.play()
                        },
                        modifier = Modifier.focusRequester(retryFocus)
                    )
                    AppButton(text = "Back", onClick = onBack)
                }
            }
        }

        if (showAudioMenu) {
            AudioMenu(
                options = audioOptions,
                onSelect = { option ->
                    player?.selectAudio(option)
                    showAudioMenu = false
                    menuClosedTick++
                }
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PlayerControls(
    title: String,
    isPlaying: Boolean,
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
    showAudioButton: Boolean,
    audioButtonModifier: Modifier,
    onAudioClick: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent)))
        )
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 48.dp, vertical = 32.dp)
        )

        if (!isPlaying) {
            PlayGlyph(Modifier.align(Alignment.Center))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(200.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeekBar(positionMs = positionMs, bufferedMs = bufferedMs, durationMs = durationMs)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatTime(positionMs)} / ${formatTime(durationMs)}",
                    color = TextMuted,
                    fontSize = 16.sp
                )
                if (showAudioButton) {
                    AppButton(text = "Audio", onClick = onAudioClick, modifier = audioButtonModifier)
                }
            }
        }
    }
}

@Composable
private fun SeekBar(positionMs: Long, bufferedMs: Long, durationMs: Long) {
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val buffered = if (durationMs > 0) (bufferedMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val barH = 6.dp.toPx()
        val y = size.height / 2f
        val top = y - barH / 2f
        val corner = CornerRadius(barH / 2f)

        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(0f, top),
            size = Size(size.width, barH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(0f, top),
            size = Size(size.width * buffered, barH),
            cornerRadius = corner
        )
        val filled = size.width * progress
        if (filled > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(AppAccent, AppAccentLight, AppAccentTwo),
                    startX = 0f,
                    endX = filled.coerceAtLeast(1f)
                ),
                topLeft = Offset(0f, top),
                size = Size(filled, barH),
                cornerRadius = corner
            )
        }
        drawCircle(
            color = Color.White,
            radius = 8.dp.toPx(),
            center = Offset(filled, y)
        )
    }
}

@Composable
private fun PlayGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(96.dp)) {
        drawCircle(color = Color.Black.copy(alpha = 0.5f))
        drawCircle(
            brush = AccentBrush,
            radius = size.minDimension / 2f - 2.dp.toPx(),
            style = Stroke(width = 4.dp.toPx())
        )
        val c = center
        val t = size.minDimension * 0.22f
        val triangle = Path().apply {
            moveTo(c.x - t * 0.7f, c.y - t)
            lineTo(c.x + t, c.y)
            lineTo(c.x - t * 0.7f, c.y + t)
            close()
        }
        drawPath(path = triangle, color = Color.White)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
private fun AudioMenu(
    options: List<AudioOption>,
    onSelect: (AudioOption) -> Unit
) {
    val selectedFocus = remember { FocusRequester() }
    val selectedIndex = options.indexOfFirst { it.selected }.coerceAtLeast(0)

    LaunchedEffect(Unit) {
        delay(50)
        runCatching { selectedFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .width(380.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AppSurface)
                .padding(24.dp)
                .focusProperties { exit = { FocusRequester.Cancel } }
                .focusGroup()
        ) {
            Text("Audio", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            options.forEachIndexed { index, option ->
                AppButton(
                    text = (if (option.selected) "✓  " else "") + option.label,
                    onClick = { onSelect(option) },
                    modifier = if (index == selectedIndex) Modifier.focusRequester(selectedFocus)
                    else Modifier
                )
            }
        }
    }
}

private fun Tracks.toAudioOptions(): List<AudioOption> {
    val out = mutableListOf<AudioOption>()
    groups.forEach { group ->
        if (group.type != C.TRACK_TYPE_AUDIO) return@forEach
        for (i in 0 until group.length) {
            if (!group.isTrackSupported(i)) continue
            val format = group.getTrackFormat(i)
            val language = format.language
                ?.takeIf { it != "und" }
                ?.let { Locale.forLanguageTag(it).displayLanguage }
                ?.takeIf { it.isNotBlank() }
            val base = format.label ?: language ?: "Track ${out.size + 1}"
            val channels = when (format.channelCount) {
                1 -> "Mono"
                2 -> "Stereo"
                6 -> "5.1"
                8 -> "7.1"
                else -> null
            }
            out += AudioOption(
                group = group,
                trackIndex = i,
                label = if (channels != null) "$base ($channels)" else base,
                selected = group.isTrackSelected(i)
            )
        }
    }
    return out
}

private fun Player.selectAudio(option: AudioOption) {
    trackSelectionParameters = trackSelectionParameters
        .buildUpon()
        .setOverrideForType(TrackSelectionOverride(option.group.mediaTrackGroup, option.trackIndex))
        .build()
}

private fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0L)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}