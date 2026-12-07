package com.mns.shelf.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.designsystem.R
import com.mns.shelf.designsystem.effect.AuroraBackground
import com.mns.shelf.designsystem.text.CountUpCurrency
import com.mns.shelf.designsystem.text.RevealText
import com.mns.shelf.designsystem.text.ShinyText
import com.mns.shelf.designsystem.theme.ShelfTheme

@Preview(showBackground = true)
@Composable
private fun ShowcasePreview() {
    ShelfTheme(darkTheme = false) {
        var favorite by remember { mutableStateOf(false) }
        AuroraBackground(modifier = Modifier.fillMaxWidth().height(320.dp)) {
            Column(
                modifier = Modifier.padding(MnsTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
            ) {
                RevealText(text = stringResource(R.string.shelf_preview_title))
                ShinyText(text = stringResource(R.string.shelf_preview_tagline))
                CountUpCurrency(cents = 12_990)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiTile(emoji = "🥑", tint = Color(0xFF7BC47F), modifier = Modifier.size(72.dp))
                    FavoriteButton(isFavorite = favorite, onToggle = { favorite = !favorite }, contentDescription = stringResource(R.string.shelf_preview_favorite))
                }
                SkeletonProductRow()
            }
        }
    }
}
