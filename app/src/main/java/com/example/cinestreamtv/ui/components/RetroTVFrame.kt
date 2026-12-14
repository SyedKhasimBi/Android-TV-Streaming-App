package com.example.cinestreamtv.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.cinestreamtv.ui.theme.AppSilver

private val SidePad = 8.dp
private val TopPad = 18.dp
private val BottomPad = 17.dp
private val Gap = 2.dp
private val Bezel = 4.dp

private const val SWEEP_MS = 2200

private val ZeroState = object : State<Float> { override val value = 0f }

@Composable
fun RetroTvFrame(
    focused: Boolean,
    modifier: Modifier = Modifier,
    focusedScale: Float = 1.12f,
    content: @Composable () -> Unit
) {

    val visibility: State<Float> = animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "frameVisibility"
    )

    val showFrame by remember { derivedStateOf { focused || visibility.value > 0.01f } }

    val sweep: State<Float> =
        if (showFrame) {
            rememberInfiniteTransition(label = "tvShimmer").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(SWEEP_MS, easing = LinearEasing)
                ),
                label = "sweep"
            )
        } else ZeroState

    Box(
        modifier = modifier
            .zIndex(if (showFrame) 1f else 0f)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val side = SidePad.toPx()
                val top = TopPad.toPx()
                val bottom = BottomPad.toPx()
                val gap = Gap.toPx()
                val bezel = Bezel.toPx()
                val band = w * 0.7f
                val clear = Color.White.copy(alpha = 0f)

                onDrawWithContent {
                    val v = visibility.value
                    val s = 1f + (focusedScale - 1f) * v
                    withTransform({ scale(s, s, pivot = center) }) {
                        this@onDrawWithContent.drawContent()
                        if (v > 0f) {
                            val base = SolidColor(AppSilver.copy(alpha = 0.55f * v))
                            val x = -band + sweep.value * (w + 2 * band)
                            val highlight = Brush.linearGradient(
                                0.00f to clear,
                                0.25f to Color.White.copy(alpha = 0.25f * v),
                                0.50f to Color.White.copy(alpha = 0.90f * v),
                                0.75f to Color.White.copy(alpha = 0.25f * v),
                                1.00f to clear,
                                start = Offset(x - band, 0f),
                                end = Offset(x + band, h * 0.4f)
                            )
                            drawTvFrame(base, w, h, side, top, bottom, gap, bezel)
                            drawTvFrame(highlight, w, h, side, top, bottom, gap, bezel)
                        }
                    }
                }
            }
    ) {
        Box(Modifier.padding(start = SidePad, end = SidePad, top = TopPad, bottom = BottomPad)) {
            content()
        }
    }
}

private fun DrawScope.drawTvFrame(
    brush: Brush,
    w: Float,
    h: Float,
    side: Float,
    top: Float,
    bottom: Float,
    gap: Float,
    bezel: Float
) {

    val inset = gap + bezel / 2f
    drawRoundRect(
        brush = brush,
        topLeft = Offset(side - inset, top - inset),
        size = Size(w - 2 * side + 2 * inset, h - top - bottom + 2 * inset),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(width = bezel)
    )

    // Antennas
    val cx = w / 2f
    val baseY = top - gap - bezel
    listOf(-1f, 1f).forEach { dir ->
        val tip = Offset(cx + dir * 22.dp.toPx(), 3.dp.toPx())
        drawLine(
            brush = brush,
            start = Offset(cx, baseY),
            end = tip,
            strokeWidth = 2.5f.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(brush = brush, radius = 2.5f.dp.toPx(), center = tip)
    }

    // Control strip
    val stripTop = h - bottom + gap + bezel + 1.dp.toPx()
    val stripH = h - 2.dp.toPx() - stripTop
    if (stripH <= 0f) return
    drawRoundRect(
        brush = brush,
        topLeft = Offset(side, stripTop),
        size = Size(w - 2 * side, stripH),
        cornerRadius = CornerRadius(5.dp.toPx()),
        style = Stroke(width = 1.5f.dp.toPx())
    )

    // Two static dials
    val dialY = stripTop + stripH / 2f
    val dialR = stripH * 0.34f
    val pointerAngles = listOf(-45.0, 30.0)
    listOf(w - side - 10.dp.toPx(), w - side - 24.dp.toPx()).forEachIndexed { i, dx ->
        drawCircle(
            brush = brush,
            radius = dialR,
            center = Offset(dx, dialY),
            style = Stroke(width = 1.dp.toPx())
        )
        val a = Math.toRadians(pointerAngles[i] - 90.0)
        drawLine(
            brush = brush,
            start = Offset(dx, dialY),
            end = Offset(
                dx + dialR * Math.cos(a).toFloat(),
                dialY + dialR * Math.sin(a).toFloat()
            ),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Speaker grille
    for (i in 0 until 4) {
        val gx = side + 8.dp.toPx() + i * 5.dp.toPx()
        drawLine(
            brush = brush,
            start = Offset(gx, dialY - stripH * 0.28f),
            end = Offset(gx, dialY + stripH * 0.28f),
            strokeWidth = 1.5f.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}