package com.mns.shelf.designsystem.effect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

fun Modifier.spotlight(
    color: Color,
    radius: Dp = 180.dp,
    intensity: Float = 0.22f,
): Modifier = composed {
    var position by remember { mutableStateOf(Offset.Unspecified) }
    val alpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                position = down.position
                scope.launch { alpha.animateTo(1f, tween(180)) }
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.firstOrNull()?.let { position = it.position }
                } while (event.changes.any { it.pressed })
                scope.launch { alpha.animateTo(0f, tween(520)) }
            }
        }
        .drawWithContent {
            drawContent()
            if (alpha.value > 0f && position != Offset.Unspecified) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = intensity * alpha.value), Color.Transparent),
                        center = position,
                        radius = radius.toPx(),
                    ),
                    radius = radius.toPx(),
                    center = position,
                )
            }
        }
}
