package com.mns.shelf.designsystem.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme

@Composable
fun ShinyText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MnsTheme.typography.labelLarge,
    baseColor: Color = MnsTheme.colors.textSecondary,
    shineColor: Color = MnsTheme.colors.primary,
    durationMillis: Int = 2400,
) {
    var width by remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "shinyText")
    val sweep by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "shinySweep",
    )
    val band = (width * 0.35f).coerceAtLeast(1f)
    val center = width * sweep
    val brush = Brush.linearGradient(
        colors = listOf(baseColor, shineColor, baseColor),
        start = Offset(center - band, 0f),
        end = Offset(center + band, 0f),
    )
    MnsText(
        text = text,
        modifier = modifier.onSizeChanged { width = it.width.toFloat() },
        style = style.copy(brush = brush),
    )
}
