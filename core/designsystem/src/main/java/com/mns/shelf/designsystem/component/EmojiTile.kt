package com.mns.shelf.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme

@Composable
fun EmojiTile(
    emoji: String,
    tint: Color,
    modifier: Modifier = Modifier,
    shape: Shape = MnsTheme.shapes.image,
    emojiSize: TextUnit = 40.sp,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.95f), tint.copy(alpha = 0.45f)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        MnsText(text = emoji, style = TextStyle(fontSize = emojiSize))
    }
}

fun String.toColorOr(fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(this))
}.getOrDefault(fallback)
