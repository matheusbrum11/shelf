package com.mns.shelf.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.shake(trigger: Int, amplitude: Dp = 10.dp): Modifier = composed {
    val offset = remember { Animatable(0f) }
    val amplitudePx = with(LocalDensity.current) { amplitude.toPx() }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            offset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    -amplitudePx at 60
                    amplitudePx at 130
                    -amplitudePx * 0.7f at 200
                    amplitudePx * 0.5f at 270
                    -amplitudePx * 0.25f at 340
                },
            )
        }
    }
    graphicsLayer { translationX = offset.value }
}
