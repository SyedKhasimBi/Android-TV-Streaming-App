package com.example.cinestreamtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import coil.Coil
import coil.ImageLoader
import com.example.cinestreamtv.data.local.CineStreamDatabase
import com.example.cinestreamtv.data.local.RoomProfileRepository
import com.example.cinestreamtv.data.remote.RetrofitClient
import com.example.cinestreamtv.data.remote.TmdbContentRepository
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.player.CineStreamPlayerScreen
import com.example.cinestreamtv.ui.screens.HomeScreen
import com.example.cinestreamtv.ui.screens.ProfilePicker
import com.example.cinestreamtv.ui.theme.CineStreamTVTheme
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.cinestreamtv.ui.screens.SplashScreen

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val imageLoader = ImageLoader.Builder(this)
            .okHttpClient { RetrofitClient.okHttpClient }
            .build()
        Coil.setImageLoader(imageLoader)

        val database = CineStreamDatabase.getDatabase(applicationContext)
        val profileRepository = RoomProfileRepository(
            database.profileDao(),
            database.myListDao(),
            database.watchProgressDao()
        )
        val contentRepository = TmdbContentRepository()
        val sampleStreamUrl = "https://samplelib.com/mp4/sample-30s.mp4"

        setContent {
            CineStreamTVTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    var selectedProfile by remember { mutableStateOf<Profile?>(null) }
                    var activePlayerMovieId by remember { mutableStateOf<Int?>(null) }
                    var activePlayerTitle by remember { mutableStateOf("") }
                    var activeStartPositionMs by remember { mutableLongStateOf(0L) }
                    var showSplash by rememberSaveable { mutableStateOf(true) }

                    val currentProfile = selectedProfile
                    val currentMovieId = activePlayerMovieId

                    when {
                        showSplash -> {
                            SplashScreen(onFinished = { showSplash = false })
                        }
                        currentProfile == null -> {
                            ProfilePicker(
                                profileRepository = profileRepository,
                                onProfileSelected = { profile ->
                                    selectedProfile = profile
                                }
                            )
                        }
                        currentMovieId != null -> {
                            CineStreamPlayerScreen(
                                videoUrl = sampleStreamUrl,
                                movieTitle = activePlayerTitle,
                                movieId = currentMovieId,
                                profileId = currentProfile.id,
                                watchProgressDao = database.watchProgressDao(),
                                startPositionMs = activeStartPositionMs,
                                onBack = {
                                    activePlayerMovieId = null
                                }
                            )
                        }
                        else -> {
                            HomeScreen(
                                profile = currentProfile,
                                contentRepository = contentRepository,
                                myListDao = database.myListDao(),
                                watchProgressDao = database.watchProgressDao(),
                                onSwitchProfile = {
                                    selectedProfile = null
                                },
                                onPlayVideo = { movieId, title, startPositionMs ->
                                    activePlayerMovieId = movieId
                                    activePlayerTitle = title
                                    activeStartPositionMs = startPositionMs
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}