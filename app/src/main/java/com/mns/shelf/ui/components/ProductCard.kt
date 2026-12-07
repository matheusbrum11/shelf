package com.mns.shelf.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mns.designsystem.component.layout.MnsCard
import com.mns.designsystem.component.layout.MnsCardVariant
import com.mns.designsystem.component.status.MnsRating
import com.mns.designsystem.component.status.MnsTag
import com.mns.designsystem.token.MnsStatus
import com.mns.designsystem.component.text.MnsCurrencyText
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.designsystem.component.EmojiTile
import com.mns.shelf.designsystem.component.FavoriteButton
import com.mns.shelf.designsystem.component.toColorOr
import com.mns.shelf.designsystem.effect.spotlight
import com.mns.shelf.designsystem.motion.bounceClick
import com.mns.shelf.domain.model.Product

@Composable
fun ProductCard(
    product: Product,
    origin: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MnsTheme.colors
    MnsCard(
        variant = MnsCardVariant.OUTLINED,
        modifier = modifier
            .fillMaxWidth()
            .sharedBounds(productSharedKey(origin, product.id, "card"))
            .bounceClick(pressedScale = 0.97f, onClick = onClick)
            .clip(MnsTheme.shapes.card)
            .spotlight(colors.primary),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EmojiTile(
                emoji = product.emoji,
                tint = product.tintHex.toColorOr(colors.primaryContainer),
                emojiSize = 36.sp,
                modifier = Modifier
                    .sharedElement(productSharedKey(origin, product.id, "image"))
                    .size(76.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.xs),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MnsText(
                        text = product.name,
                        style = MnsTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .sharedElement(productSharedKey(origin, product.id, "name")),
                    )
                    if (product.isLocal) {
                        MnsTag(text = stringResource(R.string.product_local), status = MnsStatus.INFO)
                    }
                }
                if (product.rating > 0f) MnsRating(rating = product.rating)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MnsCurrencyText(
                        cents = product.priceCents,
                        style = MnsTheme.typography.titleSmall,
                        color = colors.primary,
                    )
                    StockTag(product)
                }
            }
            FavoriteButton(
                isFavorite = product.isFavorite,
                onToggle = onToggleFavorite,
                contentDescription = stringResource(R.string.product_favorite, product.name),
            )
        }
    }
}
