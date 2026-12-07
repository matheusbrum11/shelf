package com.mns.shelf.designsystem.effect

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.mns.designsystem.theme.MnsTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        MnsTheme.colors.primary,
        MnsTheme.colors.accent,
        MnsTheme.colors.secondary,
    ),
    intensity: Float = 0.35f,
    content: @Composable BoxScope.() -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "auroraPhase",
    )
    Box(
        modifier = modifier.drawBehind {
            colors.forEachIndexed { index, color ->
                drawBlob(color.copy(alpha = intensity), phase + index * 2.1f, index)
            }
        },
        content = content,
    )
}

private fun DrawScope.drawBlob(color: Color, phase: Float, index: Int) {
    val radius = size.maxDimension * (0.55f + 0.08f * index)
    val center = Offset(
        x = size.width * (0.5f + 0.38f * cos(phase + index)),
        y = size.height * (0.3f + 0.3f * sin(phase * 0.8f + index)),
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
        radius = radius,
        center = center,
    )
}
