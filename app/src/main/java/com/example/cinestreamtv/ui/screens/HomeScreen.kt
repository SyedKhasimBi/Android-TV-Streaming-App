package com.example.cinestreamtv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.example.cinestreamtv.data.local.dao.MyListDao
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.MyListEntity
import com.example.cinestreamtv.data.local.entity.WatchProgressEntity
import com.example.cinestreamtv.data.remote.TmdbContentRepository
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.ui.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: Profile,
    contentRepository: TmdbContentRepository,
    myListDao: MyListDao,
    watchProgressDao: WatchProgressDao,
    onSwitchProfile: () -> Unit,
    onPlayVideo: (movieId: Int, title: String, startPositionMs: Long) -> Unit
) {
    var trendingState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var popularMoviesState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var popularTvState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var trendingWeekState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchEditing by remember { mutableStateOf(false) }
    var searchState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Empty) }
    var selectedItem by remember { mutableStateOf<MediaItem?>(null) }

    val myList by myListDao.getMyList(profile.id).collectAsState(initial = emptyList())
    val continueWatching by watchProgressDao.getContinueWatching(profile.id).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchFieldFocusRequester = remember { FocusRequester() }
    val searchButtonFocusRequester = remember { FocusRequester() }

    val posterLookup: Map<Int, String> = remember(trendingState, trendingWeekState, popularMoviesState, popularTvState, myList) {
        buildMap {
            myList.forEach { item -> item.posterPath?.let { put(item.movieId, it) } }
            (trendingState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (popularMoviesState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (popularTvState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (trendingWeekState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
        }
    }

    LaunchedEffect(Unit) {
        trendingState = contentRepository.getTrendingToday()
        popularMoviesState = contentRepository.getPopularMovies()
        popularTvState = contentRepository.getPopularTV()
        trendingWeekState = contentRepository.getTrendingThisWeek()
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            searchState = UiState.Empty
        } else {
            searchState = UiState.Loading
            searchState = contentRepository.search(searchQuery.trim())
        }
    }

    if (isSearchEditing && selectedItem == null) {
        BackHandler {
            isSearchEditing = false
            keyboardController?.hide()
            searchButtonFocusRequester.requestFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E17))
    ) {
        if (selectedItem == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CineStream TV",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF9E7BFF),
                            fontWeight = FontWeight.Bold
                        )

                        if (isSearchEditing) {
                            LaunchedEffect(Unit) {
                                delay(100)
                                searchFieldFocusRequester.requestFocus()
                                keyboardController?.show()
                            }

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                placeholder = { Text("Search movies & TV...", color = Color.Gray) },
                                modifier = Modifier
                                    .width(320.dp)
                                    .focusRequester(searchFieldFocusRequester),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        } else {
                            var isBoxFocused by remember { mutableStateOf(false) }

                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .width(320.dp)
                                    .height(54.dp)
                                    .focusRequester(searchButtonFocusRequester)
                                    .onFocusChanged { isBoxFocused = it.isFocused }
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyUp &&
                                            (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)
                                        ) {
                                            isSearchEditing = true
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    .focusable()
                                    .background(Color(0xFF161B29), RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isBoxFocused) 2.dp else 1.dp,
                                        color = if (isBoxFocused) Color(0xFF9E7BFF) else Color(0xFF3A4256),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = searchQuery.ifBlank { "Search movies & TV..." },
                                    color = if (searchQuery.isBlank()) Color.Gray else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(onClick = onSwitchProfile) {
                            Text(text = "Profile: ${profile.name}")
                        }
                    }
                }

                if (searchQuery.isNotBlank()) {
                    item {
                        MediaRowSection(
                            title = "Search Results for \"$searchQuery\"",
                            state = searchState,
                            onItemClick = { selectedItem = it }
                        )
                    }
                }

                if (continueWatching.isNotEmpty()) {
                    item {
                        ContinueWatchingRow(
                            items = continueWatching,
                            posterLookup = posterLookup,
                            onResumeClick = { progress ->
                                onPlayVideo(progress.movieId, progress.title, progress.positionMs)
                            }
                        )
                    }
                }

                if (myList.isNotEmpty()) {
                    item {
                        MyListRow(
                            items = myList,
                            onItemClick = { saved ->
                                selectedItem = MediaItem(
                                    id = saved.movieId,
                                    title = saved.title,
                                    mediaType = MediaType.MOVIE,
                                    posterUrl = saved.posterPath,
                                    backdropUrl = saved.posterPath,
                                    overview = "Saved in ${profile.name}'s watchlist.",
                                    rating = 0.0
                                )
                            }
                        )
                    }
                }

                item {
                    MediaRowSection(
                        title = "Trending Today",
                        state = trendingState,
                        onItemClick = { selectedItem = it }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Trending This Week",
                        state = trendingWeekState,
                        onItemClick = { selectedItem = it }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Popular Movies",
                        state = popularMoviesState,
                        onItemClick = { selectedItem = it }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Popular TV Shows",
                        state = popularTvState,
                        onItemClick = { selectedItem = it }
                    )
                }
            }
        }

        selectedItem?.let { item ->
            val isInMyList = myList.any { it.movieId == item.id }
            val savedProgress = continueWatching.find { it.movieId == item.id }?.positionMs ?: 0L
            val playButtonFocusRequester = remember { FocusRequester() }

            BackHandler {
                selectedItem = null
            }

            LaunchedEffect(item) {
                playButtonFocusRequester.requestFocus()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF080A12))
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF161B29), RoundedCornerShape(16.dp))
                        .padding(32.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = item.posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 200.dp, height = 300.dp)
                            .background(Color(0xFF232A3E), RoundedCornerShape(12.dp))
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${item.mediaType.name} • Rating: ${String.format("%.1f", item.rating)} / 10",
                            color = Color(0xFF9E7BFF),
                            fontSize = 16.sp
                        )
                        Text(
                            text = item.overview.ifBlank { "No description available." },
                            color = Color(0xFFD0D5E2),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(
                                modifier = Modifier.focusRequester(playButtonFocusRequester),
                                onClick = {
                                    selectedItem = null
                                    onPlayVideo(item.id, item.title, savedProgress)
                                }
                            ) {
                                Text(text = if (savedProgress > 0L) "Resume Play" else "Play Now")
                            }

                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        if (isInMyList) {
                                            myListDao.removeFromMyList(profile.id, item.id)
                                        } else {
                                            myListDao.addToMyList(
                                                MyListEntity(
                                                    profileId = profile.id,
                                                    movieId = item.id,
                                                    title = item.title,
                                                    posterPath = item.posterUrl
                                                )
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text(text = if (isInMyList) "✓ In My List" else "+ My List")
                            }

                            OutlinedButton(onClick = { selectedItem = null }) {
                                Text(text = "Close")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MediaRowSection(
    title: String,
    state: UiState<List<MediaItem>>,
    onItemClick: (MediaItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        when (state) {
            is UiState.Loading -> CircularProgressIndicator(color = Color(0xFF7C4DFF))
            is UiState.Error -> Text(text = state.message, color = Color(0xFFFF6B6B))
            is UiState.Empty -> Text(text = "No titles available", color = Color.Gray)
            is UiState.Success -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(state.data) { item ->
                        Card(
                            onClick = { onItemClick(item) },
                            modifier = Modifier.size(width = 160.dp, height = 250.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF161B29))
                            ) {
                                AsyncImage(
                                    model = item.posterUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(205.dp)
                                        .background(Color(0xFF232A3E))
                                )
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ContinueWatchingRow(
    items: List<WatchProgressEntity>,
    posterLookup: Map<Int, String>,
    onResumeClick: (WatchProgressEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Continue Watching",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(items) { progress ->
                Card(
                    onClick = { onResumeClick(progress) },
                    modifier = Modifier.size(width = 160.dp, height = 265.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1D2436))
                    ) {
                        AsyncImage(
                            model = posterLookup[progress.movieId],
                            contentDescription = progress.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(Color(0xFF232A3E))
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = progress.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Resume from ${progress.positionMs / 1000}s",
                                color = Color(0xFF00BFA5),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MyListRow(
    items: List<MyListEntity>,
    onItemClick: (MyListEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "My List",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(items) { item ->
                Card(
                    onClick = { onItemClick(item) },
                    modifier = Modifier.size(width = 160.dp, height = 250.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF161B29))
                    ) {
                        AsyncImage(
                            model = item.posterPath,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
                                .background(Color(0xFF232A3E))
                        )
                        Text(
                            text = item.title,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}