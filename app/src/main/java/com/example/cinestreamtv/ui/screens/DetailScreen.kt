package com.example.cinestreamtv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.example.cinestreamtv.domain.model.MediaItem

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DetailsScreen(
    item: MediaItem,
    isInMyList: Boolean,
    savedProgress: Long,
    onPlay: () -> Unit,
    onToggleMyList: () -> Unit,
    onClose: () -> Unit
) {
    val playButtonFocus = remember { FocusRequester() }

    BackHandler(onBack = onClose)

    LaunchedEffect(item) {
        runCatching { playButtonFocus.requestFocus() }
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
                val ratingText = item.rating?.let { String.format("%.1f", it) } ?: "N/A"
                Text(
                    text = "${item.mediaType.name} • Rating: $ratingText / 10",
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
                        onClick = onPlay,
                        modifier = Modifier.focusRequester(playButtonFocus)
                    ) {
                        Text(text = if (savedProgress > 0L) "Resume Play" else "Play Now")
                    }
                    OutlinedButton(onClick = onToggleMyList) {
                        Text(text = if (isInMyList) "✓ In My List" else "+ My List")
                    }
                    OutlinedButton(onClick = onClose) {
                        Text(text = "Close")
                    }
                }
            }
        }
    }
}