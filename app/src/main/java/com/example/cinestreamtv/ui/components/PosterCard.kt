package com.example.cinestreamtv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.AppTeal
import com.example.cinestreamtv.ui.theme.TextPrimary

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PosterCard(
    title: String,
    posterUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(160.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppSurface)
        ) {
            AsyncImage(
                model = posterUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .background(AppSurfaceVariant)
            )
            Text(
                text = title,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 13.sp,
                fontWeight = if (subtitle != null) FontWeight.Bold else null,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = AppTeal,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 6.dp)
                )
            }
        }
    }
}