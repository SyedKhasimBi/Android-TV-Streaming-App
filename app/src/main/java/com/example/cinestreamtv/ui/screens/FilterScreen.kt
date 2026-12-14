package com.example.cinestreamtv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.example.cinestreamtv.domain.model.Genre
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.SearchFilters
import com.example.cinestreamtv.domain.model.SortOption
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.AppButton
import com.example.cinestreamtv.ui.components.EmptyState
import com.example.cinestreamtv.ui.components.ErrorState
import com.example.cinestreamtv.ui.components.LoadingState
import com.example.cinestreamtv.ui.components.PosterCard
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppBackground
import com.example.cinestreamtv.ui.theme.AppBorder
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.Dimension
import com.example.cinestreamtv.ui.theme.TextHint
import com.example.cinestreamtv.ui.theme.TextMuted
import com.example.cinestreamtv.ui.theme.TextPrimary
import com.example.cinestreamtv.ui.theme.TextSecondary

private val RatingOptions = listOf<Pair<Double?, String>>(
    null to "Any", 6.0 to "6+", 7.0 to "7+", 8.0 to "8+"
)

private val SortOptions = listOf(
    SortOption.POPULARITY to "Popular",
    SortOption.RATING to "Top rated",
    SortOption.NEWEST to "Newest"
)

private val ChipShape = RoundedCornerShape(50)
private val ChipFocusBrush = Brush.linearGradient(
    listOf(AppAccent, AppAccentLight, AppAccentTwo)
)

private class ChipSpec(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val requester: FocusRequester? = null
)

private class PanelFocusMemory {
    var last: FocusRequester? = null
}

@OptIn(
    ExperimentalTvMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalComposeUiApi::class
)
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
    val gridEntry = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    val panelMemory = remember { PanelFocusMemory() }

    val gridReady = (resultsState as? UiState.Success)?.data?.isNotEmpty() == true

    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) { runCatching { firstChipFocus.requestFocus() } }
    LaunchedEffect(filters) { gridState.scrollToItem(0) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(
                horizontal = Dimension.HorizontalPadding,
                vertical = Dimension.VerticalPadding
            ),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(AppSurface),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Browse & Filter",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppButton(text = "Close", onClick = onClose)
                        AppButton(
                            text = "Reset",
                            onClick = { onFiltersChange(SearchFilters()) },
                            modifier = Modifier.focusProperties {
                                if (gridReady) right = gridEntry
                            }
                        )
                    }
                }
            }

            item {
                FilterSection(
                    title = "Type",
                    chips = listOf(
                        ChipSpec(
                            "Movies", filters.mediaType == MediaType.MOVIE,
                            onClick = {
                                onFiltersChange(filters.copy(mediaType = MediaType.MOVIE, genreId = null))
                            },
                            requester = firstChipFocus
                        ),
                        ChipSpec(
                            "TV Shows", filters.mediaType == MediaType.TV,
                            onClick = {
                                onFiltersChange(filters.copy(mediaType = MediaType.TV, genreId = null))
                            }
                        )
                    ),
                    gridEntry = gridEntry,
                    gridReady = gridReady,
                    memory = panelMemory
                )
            }

            item {
                FilterSection(
                    title = "Sort by",
                    chips = SortOptions.map { (option, label) ->
                        ChipSpec(label, filters.sortBy == option, onClick = {
                            onFiltersChange(filters.copy(sortBy = option))
                        })
                    },
                    gridEntry = gridEntry,
                    gridReady = gridReady,
                    memory = panelMemory
                )
            }

            item {
                FilterSection(
                    title = "Minimum rating",
                    chips = RatingOptions.map { (value, label) ->
                        ChipSpec(label, filters.minRating == value, onClick = {
                            onFiltersChange(filters.copy(minRating = value))
                        })
                    },
                    gridEntry = gridEntry,
                    gridReady = gridReady,
                    memory = panelMemory
                )
            }

            item {
                val genres = (genresState as? UiState.Success)?.data.orEmpty()
                FilterSection(
                    title = "Genre",
                    chips = listOf(
                        ChipSpec("Any", filters.genreId == null, onClick = {
                            onFiltersChange(filters.copy(genreId = null))
                        })
                    ) + genres.map { genre ->
                        ChipSpec(genre.name, filters.genreId == genre.id, onClick = {
                            onFiltersChange(filters.copy(genreId = genre.id))
                        })
                    },
                    gridEntry = gridEntry,
                    gridReady = gridReady,
                    memory = panelMemory
                )
                when (genresState) {
                    is UiState.Loading -> Text("Loading genres…", color = TextHint, fontSize = 12.sp)
                    is UiState.Error -> Text("Couldn't load genres", color = TextHint, fontSize = 12.sp)
                    else -> Unit
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .focusProperties {
                    exit = { direction ->
                        if (direction == FocusDirection.Left) {
                            panelMemory.last ?: FocusRequester.Default
                        } else {
                            FocusRequester.Default
                        }
                    }
                }
                .focusGroup()
        ) {
            when (resultsState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingState()
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ErrorState(message = resultsState.message, onRetry = onRetry)
                }
                is UiState.Empty -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState("No titles match these filters")
                }
                is UiState.Success -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(gridEntry)
                            .focusRestorer(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(resultsState.data, key = { it.id }) { media ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    title: String,
    chips: List<ChipSpec>,
    gridEntry: FocusRequester,
    gridReady: Boolean,
    memory: PanelFocusMemory
) {
    val bounds = remember { mutableMapOf<Int, Rect>() }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            color = TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.forEachIndexed { index, chip ->
                val requester = chip.requester ?: remember { FocusRequester() }

                DisposableEffect(requester) {
                    onDispose { if (memory.last === requester) memory.last = null }
                }

                FilterChip(
                    label = chip.label,
                    selected = chip.selected,
                    onClick = chip.onClick,
                    modifier = Modifier
                        .focusRequester(requester)
                        .onFocusChanged { if (it.isFocused) memory.last = requester }
                        .onGloballyPositioned { bounds[index] = it.boundsInRoot() }
                        .focusProperties {
                            val me = bounds[index]
                            val hasChipToRight = me != null && bounds.any { (i, r) ->
                                i != index && i < chips.size &&
                                        r.center.y in me.top..me.bottom && r.left > me.left
                            }
                            if (!hasChipToRight && gridReady) right = gridEntry
                        }
                )
            }
        }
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
        shape = ButtonDefaults.shape(shape = ChipShape),
        scale = ButtonDefaults.scale(focusedScale = 1.05f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) AppAccent.copy(alpha = 0.18f) else AppSurfaceVariant,
            contentColor = if (selected) AppAccent else TextSecondary,
            focusedContainerColor = if (selected) AppAccent.copy(alpha = 0.28f) else AppBorder,
            focusedContentColor = if (selected) AppAccent else TextPrimary,
            pressedContainerColor = if (selected) AppAccent.copy(alpha = 0.28f) else AppBorder,
            pressedContentColor = if (selected) AppAccent else TextPrimary
        ),
        border = ButtonDefaults.border(
            border = if (selected) Border(BorderStroke(1.5.dp, AppAccent), shape = ChipShape)
            else Border.None,
            focusedBorder = Border(BorderStroke(2.dp, ChipFocusBrush), shape = ChipShape)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = if (selected) "✓ $label" else label,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}