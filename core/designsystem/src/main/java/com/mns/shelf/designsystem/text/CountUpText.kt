package com.mns.shelf.designsystem.text

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.format.MnsCurrencyFormatter
import com.mns.designsystem.theme.MnsTheme
import kotlin.math.roundToLong

@Composable
fun CountUpText(
    target: Long,
    modifier: Modifier = Modifier,
    from: Long = 0L,
    durationMillis: Int = 900,
    style: TextStyle = MnsTheme.typography.headlineMedium,
    color: Color = MnsTheme.colors.textPrimary,
    formatter: (Long) -> String = { it.toString() },
) {
    val animatable = remember { Animatable(from.toFloat()) }
    LaunchedEffect(target) {
        animatable.animateTo(
            targetValue = target.toFloat(),
            animationSpec = tween(durationMillis, easing = FastOutSlowInEasing),
        )
    }
    MnsText(
        text = formatter(animatable.value.roundToLong()),
        modifier = modifier,
        style = style,
        color = color,
    )
}

@Composable
fun CountUpCurrency(
    cents: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = MnsTheme.typography.headlineMedium,
    color: Color = MnsTheme.colors.primary,
) {
    CountUpText(
        target = cents,
        modifier = modifier,
        style = style,
        color = color,
        formatter = { MnsCurrencyFormatter.formatCents(it) },
    )
}
