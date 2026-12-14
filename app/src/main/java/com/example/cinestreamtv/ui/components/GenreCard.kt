package com.example.cinestreamtv.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppBackground
import com.example.cinestreamtv.ui.theme.AppSurfaceVariant
import com.example.cinestreamtv.ui.theme.TextPrimary

private val CardShape = RoundedCornerShape(12.dp)
private val BorderWidth = 3.dp
private const val BORDER_CYCLE_MS = 3000     // one full colour loop; lower = faster
private const val BORDER_PERIOD_PX = 700f    // length of one colour cycle

private val ZeroState = object : State<Float> { override val value = 0f }

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GenreCard(
    name: String,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    // Runs only while focused. Read in the draw phase below, so no per-frame recomposition.
    val shift: State<Float> =
        if (focused) {
            rememberInfiniteTransition(label = "genreBorder").animateFloat(
                initialValue = 0f,
                targetValue = BORDER_PERIOD_PX,
                animationSpec = infiniteRepeatable(tween(BORDER_CYCLE_MS, easing = LinearEasing)),
                label = "genreBorderShift"
            )
        } else ZeroState

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CardDefaults.shape(shape = CardShape),
        border = CardDefaults.border(focusedBorder = Border.None),   // we draw our own
        modifier = modifier
            .width(240.dp)
            .height(135.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppSurfaceVariant)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                AppBackground.copy(alpha = 0.2f),
                                AppBackground.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )

            // Animated border overlay, drawn last so it sits on top of the image.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawContent()
                        if (!focused) return@drawWithContent
                        val s = shift.value
                        val brush = Brush.linearGradient(
                            colors = listOf(AppAccent, AppAccentLight, AppAccentTwo, AppAccent),
                            start = Offset(s, s),
                            end = Offset(s + BORDER_PERIOD_PX, s + BORDER_PERIOD_PX),
                            tileMode = TileMode.Repeated
                        )
                        val bw = BorderWidth.toPx()
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(bw / 2f, bw / 2f),
                            size = Size(size.width - bw, size.height - bw),
                            cornerRadius = CornerRadius(12.dp.toPx() - bw / 2f),
                            style = Stroke(width = bw)
                        )
                    }
            )
        }
    }
}