package com.example.cinestreamtv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.example.cinestreamtv.domain.model.Episode
import com.example.cinestreamtv.domain.model.MediaDetail
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.ui.UiState
import com.example.cinestreamtv.ui.components.AppButton
import com.example.cinestreamtv.ui.components.PosterCard
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppBackgroundDeep
import com.example.cinestreamtv.ui.theme.AppError
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.AppTeal
import com.example.cinestreamtv.ui.theme.Dimension
import com.example.cinestreamtv.ui.theme.TextHint
import com.example.cinestreamtv.ui.theme.TextMuted
import com.example.cinestreamtv.ui.theme.TextPrimary
import com.example.cinestreamtv.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private val CastShape = RoundedCornerShape(12.dp)
private val CastBorderBrush = Brush.linearGradient(
    listOf(AppAccent, AppAccentLight, AppAccentTwo)
)

@Suppress("DEPRECATION")
@OptIn(
    ExperimentalTvMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalComposeUiApi::class
)
@Composable
fun DetailsScreen(
    item: MediaItem,
    detailState: UiState<MediaDetail>,
    isInMyList: Boolean,
    savedProgress: Long,
    onPlay: () -> Unit,
    onToggleMyList: () -> Unit,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    selectedSeason: Int?,
    episodesState: UiState<List<Episode>>,
    onSeasonSelected: (Int) -> Unit
) {
    val playFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val detail = (detailState as? UiState.Success)?.data

    val castFirst = remember { FocusRequester() }
    val recsFirst = remember { FocusRequester() }
    val seasonsFirst = remember { FocusRequester() }

    var topSize by remember { mutableStateOf(IntSize.Zero) }
    val topResponder = remember {
        object : BringIntoViewResponder {
            override fun calculateRectForParent(localRect: Rect): Rect =
                Rect(Offset.Zero, Size(topSize.width.toFloat(), topSize.height.toFloat()))

            override suspend fun bringChildIntoView(localRect: () -> Rect?) {}
        }
    }

    var topFocusTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(topFocusTick) {
        if (topFocusTick > 0) {
            delay(100)
            listState.animateScrollToItem(0)
        }
    }

    BackHandler(onBack = onClose)
    LaunchedEffect(item.id) { runCatching { playFocus.requestFocus() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackgroundDeep)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = Dimension.HorizontalPadding,
                vertical = Dimension.VerticalPadding
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { topSize = it }
                        .bringIntoViewResponder(topResponder),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    AsyncImage(
                        model = detail?.posterUrl ?: item.posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 200.dp, height = 300.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppSurfaceVariant)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = detail?.title ?: item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        val meta = listOfNotNull(
                            (detail?.mediaType ?: item.mediaType).name,
                            detail?.releaseDate?.take(4),
                            detail?.runtimeMinutes?.let { "$it min" },
                            (detail?.rating ?: item.rating)?.let { "★ " + String.format("%.1f", it) }
                        ).joinToString(" • ")
                        Text(text = meta, color = AppAccentLight, fontSize = 16.sp)

                        detail?.tagline?.takeIf { it.isNotBlank() }?.let {
                            Text(text = it, color = TextMuted, fontSize = 14.sp)
                        }
                        if (!detail?.genres.isNullOrEmpty()) {
                            Text(
                                text = detail!!.genres.joinToString(" • ") { it.name },
                                color = AppTeal,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = (detail?.overview ?: item.overview)
                                .ifBlank { "No description available." },
                            color = TextSecondary,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AppButton(
                                text = if (savedProgress > 0L) "▶  Resume" else "▶  Play Now",
                                onClick = onPlay,
                                modifier = Modifier
                                    .focusRequester(playFocus)
                                    .onFocusChanged { if (it.hasFocus) topFocusTick++ }
                            )
                            AppButton(
                                text = if (isInMyList) "✓  In My List" else "+  My List",
                                onClick = onToggleMyList,
                                modifier = Modifier
                                    .onFocusChanged { if (it.hasFocus) topFocusTick++ }
                            )
                            AppButton(
                                text = "Close",
                                onClick = onClose,
                                modifier = Modifier
                                    .onFocusChanged { if (it.hasFocus) topFocusTick++ }
                            )
                        }
                    }
                }
            }

            when (detailState) {
                is UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppAccent)
                    }
                }
                is UiState.Error -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Couldn't load full details", color = TextPrimary)
                        Text(detailState.message, color = AppError)
                        OutlinedButton(onClick = onRetry) { Text("Retry") }
                    }
                }
                is UiState.Empty -> item {
                    Text("No extra details available", color = TextHint)
                }
                is UiState.Success -> {
                    val d = detailState.data

                    if (d.cast.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    "Cast",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                LazyRow(
                                    modifier = Modifier.focusRestorer { castFirst },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    itemsIndexed(
                                        d.cast.take(20),
                                        key = { _, person -> person.id }
                                    ) { index, person ->
                                        Card(
                                            onClick = {},
                                            shape = CardDefaults.shape(shape = CastShape),
                                            border = CardDefaults.border(
                                                focusedBorder = Border(
                                                    border = BorderStroke(3.dp, CastBorderBrush),
                                                    shape = CastShape
                                                )
                                            ),
                                            modifier = Modifier
                                                .width(120.dp)
                                                .then(
                                                    if (index == 0) Modifier.focusRequester(castFirst)
                                                    else Modifier
                                                )
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(AppSurface)
                                                    .padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                AsyncImage(
                                                    model = person.photoUrl,
                                                    contentDescription = person.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(72.dp)
                                                        .clip(CircleShape)
                                                        .background(AppSurfaceVariant)
                                                )
                                                Text(
                                                    person.name,
                                                    color = TextPrimary,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    person.character,
                                                    color = TextHint,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (d.recommendations.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                                Text(
                                    "Recommendations",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )

                                LazyRow(
                                    modifier = Modifier.focusRestorer { recsFirst },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 18.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    itemsIndexed(
                                        d.recommendations,
                                        key = { _, rec -> rec.id }
                                    ) { index, rec ->
                                        PosterCard(
                                            title = rec.title,
                                            posterUrl = rec.posterUrl,
                                            onClick = { onItemClick(rec) },
                                            modifier = if (index == 0) Modifier.focusRequester(recsFirst)
                                            else Modifier
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (d.seasons.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    "Seasons",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                LazyRow(
                                    modifier = Modifier.focusRestorer { seasonsFirst },
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    itemsIndexed(
                                        d.seasons,
                                        key = { _, season -> season.number }
                                    ) { index, season ->
                                        val label = season.name.ifBlank { "Season ${season.number}" }
                                        val btnModifier =
                                            if (index == 0) Modifier.focusRequester(seasonsFirst)
                                            else Modifier
                                        if (season.number == selectedSeason) {
                                            Button(
                                                onClick = { onSeasonSelected(season.number) },
                                                modifier = btnModifier
                                            ) { Text(label) }
                                        } else {
                                            OutlinedButton(
                                                onClick = { onSeasonSelected(season.number) },
                                                modifier = btnModifier
                                            ) { Text(label) }
                                        }
                                    }
                                }
                            }
                        }

                        when (episodesState) {
                            is UiState.Loading -> item {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = AppAccent)
                                }
                            }
                            is UiState.Error -> item {
                                Text(episodesState.message, color = AppError)
                            }
                            is UiState.Empty -> item {
                                Text("No episodes available", color = TextHint)
                            }
                            is UiState.Success -> {
                                items(episodesState.data, key = { it.id }) { ep ->
                                    Card(onClick = onPlay, modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(AppSurface)
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            AsyncImage(
                                                model = ep.stillUrl,
                                                contentDescription = ep.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(width = 200.dp, height = 112.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(AppSurfaceVariant)
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    "${ep.number}. ${ep.title}",
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val info = listOfNotNull(
                                                    ep.airDate,
                                                    ep.runtimeMinutes?.let { "$it min" }
                                                ).joinToString(" • ")
                                                if (info.isNotBlank()) {
                                                    Text(info, color = AppAccentLight, fontSize = 12.sp)
                                                }
                                                Text(
                                                    ep.overview.ifBlank { "No description available." },
                                                    color = TextSecondary,
                                                    fontSize = 13.sp,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}