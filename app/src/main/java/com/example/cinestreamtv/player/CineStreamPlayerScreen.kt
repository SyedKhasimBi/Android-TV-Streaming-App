package com.example.cinestreamtv.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.ui.PlayerView
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.ui.components.ErrorState

@OptIn(ExperimentalTvMaterial3Api::class)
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
    val focusRequester = remember { FocusRequester() }
    val errorMessage = playerViewModel.errorMessage

    LaunchedEffect(videoUrl) {
        playerViewModel.startPlayer(context, videoUrl, startPositionMs)
        runCatching { focusRequester.requestFocus() }
    }

    // Save first, then stop: saving reads the position from the player.
    DisposableEffect(Unit) {
        onDispose {
            playerViewModel.saveWatchProgress(watchProgressDao, profileId, movieId, movieTitle)
            playerViewModel.stopPlayer()
        }
    }

    BackHandler {
        playerViewModel.saveWatchProgress(watchProgressDao, profileId, movieId, movieTitle)
        playerViewModel.stopPlayer()
        onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                // While an error is showing, let the Retry button handle the keys.
                if (errorMessage == null && event.type == KeyEventType.KeyUp) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter -> {
                            playerViewModel.togglePlayPause()
                            true
                        }
                        Key.DirectionRight -> {
                            playerViewModel.seekBy(PlayerViewModel.SEEK_STEP_MS)
                            true
                        }
                        Key.DirectionLeft -> {
                            playerViewModel.seekBy(-PlayerViewModel.SEEK_STEP_MS)
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = playerViewModel.exoPlayer
                    useController = true
                }
            },
            update = { view ->
                view.player = playerViewModel.exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )

        Text(
            text = movieTitle,
            color = Color.White,
            fontSize = 20.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(24.dp)
        )

        errorMessage?.let { message ->
            ErrorState(
                message = message,
                onRetry = { playerViewModel.retry(context, videoUrl, startPositionMs) },
                requestFocus = true,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}