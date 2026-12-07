package com.mns.shelf.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Stable
class StaggerState internal constructor() {
    private val revealed = mutableSetOf<Any>()

    internal fun shouldAnimate(key: Any): Boolean = revealed.add(key)
}

@Composable
fun rememberStaggerState(): StaggerState = remember { StaggerState() }

fun Modifier.staggeredEntrance(
    state: StaggerState,
    key: Any,
    index: Int,
): Modifier = composed {
    val animate = remember(key) { state.shouldAnimate(key) }
    val progress = remember(key) { Animatable(if (animate) 0f else 1f) }
    val offsetPx = with(LocalDensity.current) { 28.dp.toPx() }
    LaunchedEffect(key) {
        if (progress.value < 1f) {
            delay(ShelfMotion.STAGGER_MILLIS * index.coerceAtMost(ShelfMotion.MAX_STAGGERED_ITEMS))
            launch { progress.animateTo(1f, ShelfMotion.gentle()) }
        }
    }
    graphicsLayer {
        val value = progress.value
        alpha = value
        translationY = (1f - value) * offsetPx
        val scale = 0.94f + 0.06f * value
        scaleX = scale
        scaleY = scale
    }
}
