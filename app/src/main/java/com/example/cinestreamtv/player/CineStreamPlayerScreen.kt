package com.example.cinestreamtv.player

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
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
import com.example.cinestreamtv.data.local.dao.WatchProgressDao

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
    val currentPlayer = playerViewModel.exoPlayer

    LaunchedEffect(movieId, videoUrl, startPositionMs) {
        playerViewModel.startPlayer(context, videoUrl, startPositionMs)
        focusRequester.requestFocus()
    }

    DisposableEffect(Unit) {
        onDispose {
            playerViewModel.pausePlayer()
            playerViewModel.saveWatchProgress(watchProgressDao, profileId, movieId, movieTitle)
        }
    }

    BackHandler {
        playerViewModel.pausePlayer()
        playerViewModel.saveWatchProgress(watchProgressDao, profileId, movieId, movieTitle)
        onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter -> {
                            playerViewModel.togglePlayPause()
                            true
                        }
                        Key.DirectionRight -> {
                            playerViewModel.seekBy(10_000L)
                            true
                        }
                        Key.DirectionLeft -> {
                            playerViewModel.seekBy(-10_000L)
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
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = true
                    player = currentPlayer
                }
            },
            update = { view ->
                if (view.player !== currentPlayer) {
                    view.player = currentPlayer
                }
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
    }
}