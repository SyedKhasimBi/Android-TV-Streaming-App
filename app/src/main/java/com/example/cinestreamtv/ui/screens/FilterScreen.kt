package com.example.cinestreamtv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import com.example.cinestreamtv.domain.model.Genre
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.SearchFilters
import com.example.cinestreamtv.domain.model.SortOption
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.EmptyState
import com.example.cinestreamtv.ui.components.ErrorState
import com.example.cinestreamtv.ui.components.LoadingState
import com.example.cinestreamtv.ui.components.PosterCard
import com.example.cinestreamtv.ui.theme.AppBackground
import com.example.cinestreamtv.ui.theme.Dimension
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.TextPrimary

private val RatingOptions = listOf<Pair<Double?, String>>(
    null to "Any", 6.0 to "6+", 7.0 to "7+", 8.0 to "8+"
)

private val SortOptions = listOf(
    SortOption.POPULARITY to "Popular",
    SortOption.RATING to "Top rated",
    SortOption.NEWEST to "Newest"
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun FilterScreen(
    filters: SearchFilters,
    genresState: UiState<List<Genre>>,
    resultsState: UiState<List<MediaItem>>,
    onFiltersChange: (SearchFilters) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onRetry: () -> Unit,
    onClose: () -> Unit
) {
    val firstChipFocus = remember { FocusRequester() }

    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) { runCatching { firstChipFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = Dimension.HorizontalPadding,
                vertical = Dimension.VerticalPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Browse & Filter",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    OutlinedButton(onClick = onClose) { Text("Close") }
                }
            }

            item {
                ChipRow("Type") {
                    item {
                        FilterChip(
                            "Movies", filters.mediaType == MediaType.MOVIE,
                            onClick = {
                                onFiltersChange(filters.copy(mediaType = MediaType.MOVIE, genreId = null))
                            },
                            modifier = Modifier.focusRequester(firstChipFocus)
                        )
                    }
                    item {
                        FilterChip(
                            "TV Shows", filters.mediaType == MediaType.TV,
                            onClick = {
                                onFiltersChange(filters.copy(mediaType = MediaType.TV, genreId = null))
                            }
                        )
                    }
                }
            }

            item {
                ChipRow("Genre") {
                    item {
                        FilterChip("Any", filters.genreId == null, onClick = {
                            onFiltersChange(filters.copy(genreId = null))
                        })
                    }
                    val genres = (genresState as? UiState.Success)?.data.orEmpty()
                    items(genres, key = { it.id }) { genre ->
                        FilterChip(genre.name, filters.genreId == genre.id, onClick = {
                            onFiltersChange(filters.copy(genreId = genre.id))
                        })
                    }
                }
            }

            item {
                ChipRow("Minimum rating") {
                    items(RatingOptions) { (value, label) ->
                        FilterChip(label, filters.minRating == value, onClick = {
                            onFiltersChange(filters.copy(minRating = value))
                        })
                    }
                }
            }

            item {
                ChipRow("Sort by") {
                    items(SortOptions) { (option, label) ->
                        FilterChip(label, filters.sortBy == option, onClick = {
                            onFiltersChange(filters.copy(sortBy = option))
                        })
                    }
                }
            }

            when (resultsState) {
                is UiState.Loading -> item { LoadingState() }
                is UiState.Error -> item {
                    ErrorState(message = resultsState.message, onRetry = onRetry)
                }
                is UiState.Empty -> item {
                    EmptyState("No titles match these filters")
                }
                is UiState.Success -> {
                    items(resultsState.data.chunked(5)) { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            rowItems.forEach { media ->
                                PosterCard(
                                    title = media.title,
                                    posterUrl = media.posterUrl,
                                    onClick = { onItemClick(media) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipRow(title: String, content: LazyListScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Color(0xFFB8BFD2), fontSize = 14.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.colors(
            containerColor = if (selected) AppAccent else AppSurfaceVariant,
            contentColor = TextPrimary
        )
    ) {
        Text(label)
    }
}