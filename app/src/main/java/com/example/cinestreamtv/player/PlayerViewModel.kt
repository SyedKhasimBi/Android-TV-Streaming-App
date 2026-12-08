package com.example.cinestreamtv.player

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.WatchProgressEntity
import kotlinx.coroutines.launch

class PlayerViewModel : ViewModel() {

    var exoPlayer by mutableStateOf<ExoPlayer?>(null)
        private set

    fun startPlayer(context: Context, videoUrl: String, startPositionMs: Long = 0L) {
        val player = exoPlayer ?: ExoPlayer.Builder(context.applicationContext).build().also {
            exoPlayer = it
        }

        player.apply {
            stop()
            clearMediaItems()
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
            if (startPositionMs > 0L) {
                seekTo(startPositionMs)
            }
            playWhenReady = true
        }
    }

    fun pausePlayer() {
        exoPlayer?.pause()
    }

    fun togglePlayPause() {
        exoPlayer?.let { player ->
            if (player.isPlaying) player.pause() else player.play()
        }
    }

    fun seekBy(offsetMs: Long) {
        exoPlayer?.let { player ->
            val newPos = (player.currentPosition + offsetMs).coerceIn(0L, player.duration.coerceAtLeast(0L))
            player.seekTo(newPos)
        }
    }

    fun saveWatchProgress(
        watchProgressDao: WatchProgressDao,
        profileId: Int,
        movieId: Int,
        title: String
    ) {
        val player = exoPlayer ?: return
        val currentPos = player.currentPosition
        val totalDuration = player.duration.coerceAtLeast(0L)

        viewModelScope.launch {
            watchProgressDao.saveProgress(
                WatchProgressEntity(
                    profileId = profileId,
                    movieId = movieId,
                    title = title,
                    positionMs = currentPos,
                    durationMs = totalDuration
                )
            )
        }
    }

    override fun onCleared() {
        exoPlayer?.release()
        exoPlayer = null
        super.onCleared()
    }
}