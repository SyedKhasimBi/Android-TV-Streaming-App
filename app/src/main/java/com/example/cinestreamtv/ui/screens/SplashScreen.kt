package com.example.cinestreamtv.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.example.cinestreamtv.R
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppBackgroundDeep
import com.example.cinestreamtv.ui.theme.TextMuted
import com.example.cinestreamtv.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SHINE_MS = 900
private const val TEXT_MS = 600
private const val HOLD_MS = 900L
private const val EXIT_MS = 300

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.85f) }
    val shine = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val exit = remember { Animatable(1f) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        val fade = launch { logoAlpha.animateTo(1f, tween(500)) }
        val pop = launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        fade.join()
        shine.animateTo(1f, tween(SHINE_MS, easing = FastOutSlowInEasing))
        pop.join()
        textAlpha.animateTo(1f, tween(TEXT_MS))
        delay(HOLD_MS)
        exit.animateTo(0f, tween(EXIT_MS))
        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackgroundDeep)
            .graphicsLayer { alpha = exit.value },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.tv_logo),
                contentDescription = "CineStream TV",
                modifier = Modifier
                    .width(300.dp)
                    .graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val p = shine.value
                        if (p > 0f && p < 1f) {
                            val band = size.width * 0.35f
                            val x = -band + p * (size.width + 2 * band)
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.55f),
                                        Color.Transparent
                                    ),
                                    start = Offset(x - band, 0f),
                                    end = Offset(x + band, size.height * 0.4f)
                                ),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
            )

            Spacer(Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = (1f - textAlpha.value) * 24.dp.toPx()
                }
            ) {
                Row {
                    Text(
                        text = "CineStream",
                        color = TextPrimary,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = " TV",
                        color = AppAccentLight,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "MOVIES  •  SHOWS  •  ANYTIME",
                    color = TextMuted,
                    fontSize = 16.sp,
                    letterSpacing = 4.sp
                )
            }
        }
    }
}