package com.mns.shelf.designsystem.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.sparkBurst(
    trigger: Int,
    color: Color,
    sparkCount: Int = 10,
    radius: Dp = 30.dp,
    sparkLength: Dp = 10.dp,
    durationMillis: Int = 480,
): Modifier = composed {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
        }
    }
    drawWithContent {
        drawContent()
        val value = progress.value
        if (value >= 1f) return@drawWithContent
        val distance = radius.toPx() * value
        val length = sparkLength.toPx() * (1f - value)
        repeat(sparkCount) { index ->
            val angle = 2 * PI * index / sparkCount
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(
                color = color.copy(alpha = 1f - value),
                start = center + direction * distance,
                end = center + direction * (distance + length),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
