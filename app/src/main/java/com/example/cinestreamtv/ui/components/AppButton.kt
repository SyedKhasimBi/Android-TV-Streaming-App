package com.example.cinestreamtv.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.example.cinestreamtv.ui.theme.AppAccent
import com.example.cinestreamtv.ui.theme.AppAccentLight
import com.example.cinestreamtv.ui.theme.AppAccentTwo
import com.example.cinestreamtv.ui.theme.AppBorder
import com.example.cinestreamtv.ui.theme.AppSurface
import com.example.cinestreamtv.ui.theme.TextPrimary

private val ButtonShape = RoundedCornerShape(50)
private val BorderWidth = 3.dp
private const val SHIFT_CYCLE_MS = 2500
private const val SHIFT_PERIOD_PX = 500f
private const val FILL_ALPHA = 0.30f

private val ZeroState = object : State<Float> { override val value = 0f }

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    val shift: State<Float> =
        if (focused) {
            rememberInfiniteTransition(label = "btnShift").animateFloat(
                initialValue = 0f,
                targetValue = SHIFT_PERIOD_PX,
                animationSpec = infiniteRepeatable(tween(SHIFT_CYCLE_MS, easing = LinearEasing)),
                label = "btnShiftValue"
            )
        } else ZeroState

    Button(
        onClick = onClick,
        modifier = modifier,
        interactionSource = interactionSource,
        shape = ButtonDefaults.shape(shape = ButtonShape),
        scale = ButtonDefaults.scale(focusedScale = 1.06f),
        colors = ButtonDefaults.colors(
            containerColor = AppSurface,
            contentColor = TextPrimary,
            focusedContainerColor = AppSurface,
            focusedContentColor = TextPrimary,
            pressedContainerColor = AppSurface,
            pressedContentColor = TextPrimary
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(1.dp, AppBorder), shape = ButtonShape),
            focusedBorder = Border.None
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .drawWithContent {
                    if (focused) {
                        val s = shift.value
                        val brush = Brush.linearGradient(
                            colors = listOf(AppAccent, AppAccentLight, AppAccentTwo, AppAccent),
                            start = Offset(s, s),
                            end = Offset(s + SHIFT_PERIOD_PX, s + SHIFT_PERIOD_PX),
                            tileMode = TileMode.Repeated
                        )
                        val bw = BorderWidth.toPx()
                        drawRoundRect(
                            brush = brush,
                            cornerRadius = CornerRadius(size.height / 2f),
                            alpha = FILL_ALPHA
                        )
                        drawContent()

                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(bw / 2f, bw / 2f),
                            size = Size(size.width - bw, size.height - bw),
                            cornerRadius = CornerRadius(size.height / 2f - bw / 2f),
                            style = Stroke(width = bw)
                        )
                    } else {
                        drawContent()
                    }
                }
                .padding(horizontal = 24.dp, vertical = 10.dp)
        ) {
            Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}