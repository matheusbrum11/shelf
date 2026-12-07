package com.mns.shelf.designsystem.text

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme

@Composable
fun RevealText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MnsTheme.typography.headlineLarge,
    color: Color = MnsTheme.colors.textPrimary,
    millisPerChar: Int = 28,
    fadeWindow: Float = 6f,
) {
    val progress = remember(text) { Animatable(0f) }
    LaunchedEffect(text) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (text.length * millisPerChar).coerceAtLeast(300),
                easing = LinearEasing,
            ),
        )
    }
    val head = progress.value * (text.length + fadeWindow)
    val annotated = buildAnnotatedString {
        text.forEachIndexed { index, char ->
            val alpha = ((head - index) / fadeWindow).coerceIn(0f, 1f)
            withStyle(SpanStyle(color = color.copy(alpha = color.alpha * alpha))) {
                append(char)
            }
        }
    }
    MnsText(
        text = annotated,
        modifier = modifier.graphicsLayer { translationY = (1f - progress.value) * 12f },
        style = style,
    )
}
