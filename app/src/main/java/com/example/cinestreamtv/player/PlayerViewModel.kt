package com.example.cinestreamtv.player

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.WatchProgressEntity
import kotlinx.coroutines.launch

class PlayerViewModel : ViewModel() {

    companion object {
        const val SEEK_STEP_MS = 5_000L
    }

    var exoPlayer by mutableStateOf<ExoPlayer?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun startPlayer(context: Context, videoUrl: String, startPositionMs: Long = 0L) {
        if (exoPlayer != null) return
        errorMessage = null
        exoPlayer = ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(SEEK_STEP_MS)
            .setSeekForwardIncrementMs(SEEK_STEP_MS)
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        errorMessage = "Couldn't play this video. Check your connection."
                    }
                })
                setMediaItem(MediaItem.fromUri(videoUrl))
                if (startPositionMs > 0L) seekTo(startPositionMs)
                prepare()
                playWhenReady = true
            }
    }

    fun retry(context: Context, videoUrl: String, startPositionMs: Long = 0L) {
        stopPlayer()
        startPlayer(context, videoUrl, startPositionMs)
    }

    fun togglePlayPause() {
        exoPlayer?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun seekBy(offsetMs: Long) {
        val player = exoPlayer ?: return
        val duration = player.duration
        if (duration <= 0L) return // not ready yet, avoid jumping to 0
        player.seekTo((player.currentPosition + offsetMs).coerceIn(0L, duration))
    }

    fun saveWatchProgress(
        watchProgressDao: WatchProgressDao,
        profileId: Int,
        movieId: Int,
        title: String
    ) {
        val player = exoPlayer ?: return
        val duration = player.duration.coerceAtLeast(0L)
        var position = player.currentPosition
        // Finished videos start over next time.
        if (duration > 0L && position >= duration - 2_000L) position = 0L

        viewModelScope.launch {
            watchProgressDao.saveProgress(
                WatchProgressEntity(
                    profileId = profileId,
                    movieId = movieId,
                    title = title,
                    positionMs = position,
                    durationMs = duration
                )
            )
        }
    }

    fun stopPlayer() {
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onCleared() {
        stopPlayer()
        super.onCleared()
    }
}