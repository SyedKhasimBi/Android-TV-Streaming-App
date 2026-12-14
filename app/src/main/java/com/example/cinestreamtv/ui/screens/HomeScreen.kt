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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import com.example.cinestreamtv.data.local.dao.MyListDao
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.MyListEntity
import com.example.cinestreamtv.data.local.entity.WatchProgressEntity
import com.example.cinestreamtv.data.remote.TmdbContentRepository
import com.example.cinestreamtv.domain.model.Episode
import com.example.cinestreamtv.domain.model.Genre
import com.example.cinestreamtv.domain.model.MediaDetail
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.domain.model.SearchFilters
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.AppButton
import com.example.cinestreamtv.ui.components.EmptyState
import com.example.cinestreamtv.ui.components.ErrorState
import com.example.cinestreamtv.ui.components.FeaturedBanner
import com.example.cinestreamtv.ui.components.GenreCard
import com.example.cinestreamtv.ui.components.LoadingState
import com.example.cinestreamtv.ui.components.PosterCard
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppBackground
import com.example.cinestreamtv.ui.theme.AppBorder
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.TextHint
import com.example.cinestreamtv.ui.theme.TextPrimary
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize

@Suppress("DEPRECATION")
@OptIn(ExperimentalTvMaterial3Api::class, ExperimentalFoundationApi::class)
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
    var homeRetryKey by remember { mutableIntStateOf(0) }
    var showFilters by remember { mutableStateOf(false) }
    var filters by remember { mutableStateOf(SearchFilters()) }
    var genresState by remember { mutableStateOf<UiState<List<Genre>>>(UiState.Loading) }
    var resultsState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var filterRetryKey by remember { mutableIntStateOf(0) }
    var latestMoviesState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var airingTodayState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var ongoingTvState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var topRatedState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var upcomingState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Loading) }
    var homeGenres by remember { mutableStateOf<List<Genre>>(emptyList()) }
    val genreImages = remember { mutableStateMapOf<Int, String?>() }

    val myList by myListDao.getMyList(profile.id).collectAsState(initial = emptyList())
    val continueWatching by watchProgressDao.getContinueWatching(profile.id).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchFieldFocusRequester = remember { FocusRequester() }
    val searchButtonFocusRequester = remember { FocusRequester() }

    val listState = rememberLazyListState()

    var bannerFocusTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(bannerFocusTick) {
        if (bannerFocusTick > 0) {
            delay(100)
            listState.animateScrollToItem(0)
        }
    }

    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var bannerBoxSize by remember { mutableStateOf(IntSize.Zero) }

    val bannerResponder = remember {
        object : BringIntoViewResponder {
            override fun calculateRectForParent(localRect: Rect): Rect {
                val topExtra = headerHeightPx + with(density) { 24.dp.toPx() }
                return Rect(
                    Offset(0f, -topExtra),
                    Size(bannerBoxSize.width.toFloat(), bannerBoxSize.height.toFloat() + topExtra)
                )
            }

            override suspend fun bringChildIntoView(localRect: () -> Rect?) {}
        }
    }

    var recommendationsState by remember { mutableStateOf<UiState<List<MediaItem>>>(UiState.Empty) }

    val seeds: List<Pair<Int, MediaType?>> =
        (myList.map { it.movieId to (if (it.mediaType == "TV") MediaType.TV else MediaType.MOVIE) } +
                continueWatching.map { it.movieId to null })
            .distinctBy { it.first }
            .takeLast(5)

    val seedKey = seeds.joinToString(",") { it.first.toString() }

    val posterLookup: Map<Int, String> = remember(trendingState, trendingWeekState, popularMoviesState, popularTvState, myList) {
        buildMap {
            myList.forEach { item -> item.posterPath?.let { put(item.movieId, it) } }
            (trendingState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (popularMoviesState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (popularTvState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
            (trendingWeekState as? UiState.Success)?.data?.forEach { item -> item.posterUrl?.let { put(item.id, it) } }
        }
    }

    LaunchedEffect(homeRetryKey) {
        trendingState = UiState.Loading
        trendingWeekState = UiState.Loading
        popularMoviesState = UiState.Loading
        popularTvState = UiState.Loading
        latestMoviesState = UiState.Loading
        airingTodayState = UiState.Loading
        ongoingTvState = UiState.Loading
        topRatedState = UiState.Loading
        upcomingState = UiState.Loading

        coroutineScope {
            launch { trendingState = contentRepository.getTrendingToday() }
            launch { trendingWeekState = contentRepository.getTrendingThisWeek() }
            launch { popularMoviesState = contentRepository.getPopularMovies() }
            launch { popularTvState = contentRepository.getPopularTV() }
            launch { latestMoviesState = contentRepository.getLatestMovies() }
            launch { airingTodayState = contentRepository.getAiringTodayTV() }
            launch { ongoingTvState = contentRepository.getOngoingTV() }
            launch { topRatedState = contentRepository.getTopRated() }
            launch { upcomingState = contentRepository.getUpcomingMovies() }
        }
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

    LaunchedEffect(filters.mediaType, filterRetryKey) {
        genresState = UiState.Loading
        genresState = contentRepository.getGenres(filters.mediaType)
    }

    LaunchedEffect(filters, showFilters, filterRetryKey) {
        if (showFilters) {
            resultsState = UiState.Loading
            resultsState = contentRepository.discover(filters)
        }
    }

    LaunchedEffect(homeRetryKey) {
        val genres = (contentRepository.getGenres(MediaType.MOVIE) as? UiState.Success)
            ?.data.orEmpty().take(8)
        homeGenres = genres
        coroutineScope {
            genres.forEach { genre ->
                launch {
                    val result = contentRepository.discover(
                        SearchFilters(mediaType = MediaType.MOVIE, genreId = genre.id)
                    )
                    genreImages[genre.id] = (result as? UiState.Success)?.data
                        ?.firstOrNull { !it.backdropUrl.isNullOrBlank() }?.backdropUrl
                }
            }
        }
    }

    LaunchedEffect(seedKey, homeRetryKey) {
        if (seeds.isEmpty()) {
            recommendationsState = UiState.Empty
            return@LaunchedEffect
        }
        recommendationsState = UiState.Loading
        val known = seeds.map { it.first }.toSet()

        val lists = coroutineScope {
            seeds.map { (id, type) ->
                async {
                    val result = when {
                        type != null -> contentRepository.getMediaDetail(id, type)
                        else -> {
                            val asMovie = contentRepository.getMediaDetail(id, MediaType.MOVIE)
                            if (asMovie is UiState.Success) asMovie
                            else contentRepository.getMediaDetail(id, MediaType.TV)
                        }
                    }
                    (result as? UiState.Success)?.data?.recommendations.orEmpty()
                }
            }.awaitAll()
        }

        val counts = lists.flatten().groupingBy { it.id }.eachCount()
        val maxLen = lists.maxOfOrNull { it.size } ?: 0
        val seen = mutableSetOf<Int>()
        val interleaved = mutableListOf<MediaItem>()

        for (i in 0 until maxLen) {
            for (list in lists) {
                val item = list.getOrNull(i) ?: continue
                if (item.id !in known && seen.add(item.id)) interleaved.add(item)
            }
        }

        val ranked = interleaved
            .sortedByDescending { counts[it.id] ?: 0 }
            .take(20)

        recommendationsState = if (ranked.isEmpty()) UiState.Empty else UiState.Success(ranked)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        if (selectedItem == null && !showFilters) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { headerHeightPx = it.height }
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CineStream TV",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AppAccentLight,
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
                                placeholder = { Text("Search movies & TV...", color = TextHint) },
                                modifier = Modifier
                                    .width(320.dp)
                                    .focusRequester(searchFieldFocusRequester),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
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
                                    .background(AppSurface, RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isBoxFocused) 2.dp else 1.dp,
                                        color = if (isBoxFocused) AppAccentLight else AppBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = searchQuery.ifBlank { "Search movies & TV..." },
                                    color = if (searchQuery.isBlank()) TextHint else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppButton(text = "Filters", onClick = { showFilters = true })
                            AppButton(text = "Profile: ${profile.name}", onClick = onSwitchProfile)
                        }
                    }
                }

                val featured = (trendingState as? UiState.Success)?.data
                    ?.firstOrNull { !it.backdropUrl.isNullOrBlank() }

                if (featured != null && searchQuery.isBlank()) {
                    item {
                        val resumeMs = continueWatching.find { it.movieId == featured.id }?.positionMs ?: 0L
                        Box(
                            modifier = Modifier
                                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp)
                                .onSizeChanged { bannerBoxSize = it }
                                .bringIntoViewResponder(bannerResponder)
                        ) {
                            FeaturedBanner(
                                item = featured,
                                onPlay = { onPlayVideo(featured.id, featured.title, resumeMs) },
                                onMoreInfo = { selectedItem = featured },
                                onFocus = { bannerFocusTick++ }
                            )
                        }
                    }
                }

                if (searchQuery.isNotBlank()) {
                    item {
                        MediaRowSection(
                            title = "Search Results for \"$searchQuery\"",
                            state = searchState,
                            onItemClick = { selectedItem = it },
                            onRetry = { homeRetryKey++ }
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
                                    mediaType = if (saved.mediaType == "TV") MediaType.TV else MediaType.MOVIE,
                                    posterUrl = saved.posterPath,
                                    backdropUrl = saved.posterPath,
                                    overview = "Saved in ${profile.name}'s watchlist.",
                                    rating = 0.0
                                )
                            }
                        )
                    }
                }

                val recommended = (recommendationsState as? UiState.Success)?.data.orEmpty()

                if (recommended.isNotEmpty() && searchQuery.isBlank()) {
                    item {
                        MediaRowSection(
                            title = "Recommended for you",
                            state = recommendationsState,
                            onItemClick = { selectedItem = it },
                            onRetry = { homeRetryKey++ }
                        )
                    }
                }

                item {
                    MediaRowSection(
                        title = "Trending Today",
                        state = trendingState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Trending This Week",
                        state = trendingWeekState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Popular Movies",
                        state = popularMoviesState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Popular TV Shows",
                        state = popularTvState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Latest Movies",
                        state = latestMoviesState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Airing Today",
                        state = airingTodayState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Ongoing Shows",
                        state = ongoingTvState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Top Rated",
                        state = topRatedState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                item {
                    MediaRowSection(
                        title = "Upcoming Movies",
                        state = upcomingState,
                        onItemClick = { selectedItem = it },
                        onRetry = { homeRetryKey++ }
                    )
                }

                if (homeGenres.isNotEmpty() && searchQuery.isBlank()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Browse by Genre",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(homeGenres, key = { it.id }) { genre ->
                                    GenreCard(
                                        name = genre.name,
                                        imageUrl = genreImages[genre.id],
                                        onClick = {
                                            filters = SearchFilters(
                                                mediaType = MediaType.MOVIE,
                                                genreId = genre.id
                                            )
                                            showFilters = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showFilters && selectedItem == null) {
            FilterScreen(
                filters = filters,
                genresState = genresState,
                resultsState = resultsState,
                onFiltersChange = { filters = it },
                onItemClick = { selectedItem = it },
                onRetry = { filterRetryKey++ },
                onClose = { showFilters = false }
            )
        }

        selectedItem?.let { item ->
            val savedProgress = continueWatching.find { it.movieId == item.id }?.positionMs ?: 0L
            val isInMyList = myList.any { it.movieId == item.id }

            var detailState by remember(item.id, item.mediaType) {
                mutableStateOf<UiState<MediaDetail>>(UiState.Loading)
            }
            var retryKey by remember(item.id) { mutableIntStateOf(0) }

            LaunchedEffect(item.id, item.mediaType, retryKey) {
                detailState = UiState.Loading
                detailState = contentRepository.getMediaDetail(item.id, item.mediaType)
            }

            var selectedSeason by remember(item.id) { mutableStateOf<Int?>(null) }
            var episodesState by remember(item.id) {
                mutableStateOf<UiState<List<Episode>>>(UiState.Empty)
            }

            LaunchedEffect(item.id, selectedSeason) {
                val season = selectedSeason ?: return@LaunchedEffect
                episodesState = UiState.Loading
                episodesState = contentRepository.getSeasonEpisodes(item.id, season)
            }

            LaunchedEffect(detailState) {
                val d = (detailState as? UiState.Success)?.data
                if (d != null && item.mediaType == MediaType.TV && selectedSeason == null) {
                    selectedSeason = (d.seasons.firstOrNull { it.number > 0 } ?: d.seasons.firstOrNull())?.number
                }
            }

            DetailsScreen(
                item = item,
                detailState = detailState,
                isInMyList = isInMyList,
                savedProgress = savedProgress,
                selectedSeason = selectedSeason,
                episodesState = episodesState,
                onSeasonSelected = { selectedSeason = it },
                onPlay = {
                    selectedItem = null
                    onPlayVideo(item.id, item.title, savedProgress)
                },
                onToggleMyList = {
                    scope.launch {
                        if (isInMyList) {
                            myListDao.removeFromMyList(profile.id, item.id)
                        } else {
                            myListDao.addToMyList(
                                MyListEntity(
                                    profileId = profile.id,
                                    movieId = item.id,
                                    title = item.title,
                                    posterPath = item.posterUrl,
                                    mediaType = item.mediaType.name
                                )
                            )
                        }
                    }
                },
                onClose = { selectedItem = null },
                onRetry = { retryKey++ },
                onItemClick = { selectedItem = it }
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MediaRowSection(
    title: String,
    state: UiState<List<MediaItem>>,
    onItemClick: (MediaItem) -> Unit,
    onRetry: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp))  {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        when (state) {
            is UiState.Loading -> Box(Modifier.padding(horizontal = 24.dp)) { LoadingState() }
            is UiState.Error -> Box(Modifier.padding(horizontal = 24.dp)) {
                ErrorState(message = state.message, onRetry = onRetry)
            }
            is UiState.Empty -> Box(Modifier.padding(horizontal = 24.dp)) {
                EmptyState(message = "No titles available")
            }
            is UiState.Success -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(state.data, key = { it.id }) { item ->
                        PosterCard(
                            title = item.title,
                            posterUrl = item.posterUrl,
                            onClick = { onItemClick(item) }
                        )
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
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(
            text = "Continue Watching",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(items, key = { it.movieId }) { progress ->
                PosterCard(
                    title = progress.title,
                    posterUrl = posterLookup[progress.movieId],
                    progress = if (progress.durationMs > 0)
                        progress.positionMs.toFloat() / progress.durationMs else null,
                    onClick = { onResumeClick(progress) }
                )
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
    Column(verticalArrangement = Arrangement.spacedBy(0.dp))  {
        Text(
            text = "My List",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(items, key = { it.movieId }) { item ->
                PosterCard(
                    title = item.title,
                    posterUrl = item.posterPath,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}