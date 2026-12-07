package com.mns.shelf.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsButtonSize
import com.mns.designsystem.component.action.MnsButtonVariant
import com.mns.designsystem.component.action.MnsIconButton
import com.mns.designsystem.component.layout.MnsCard
import com.mns.designsystem.component.layout.MnsCardVariant
import com.mns.designsystem.component.layout.MnsDivider
import com.mns.designsystem.component.media.MnsIcons
import com.mns.designsystem.component.status.MnsTag
import com.mns.designsystem.component.text.MnsHeading
import com.mns.designsystem.component.text.MnsHeadingLevel
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme
import com.mns.designsystem.token.MnsStatus
import com.mns.shelf.R
import com.mns.shelf.designsystem.text.CountUpText
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.StockMovement
import java.text.DateFormat
import java.util.Date

@Composable
fun InventoryCard(
    product: Product,
    movements: List<StockMovement>,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MnsTheme.spacing
    MnsCard(
        variant = MnsCardVariant.OUTLINED,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        MnsHeading(text = stringResource(R.string.inventory_title), level = MnsHeadingLevel.H3)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MnsIconButton(
                icon = MnsIcons.Minus,
                contentDescription = stringResource(R.string.inventory_remove_one),
                onClick = { onAdjust(-1) },
                variant = MnsButtonVariant.OUTLINED,
                enabled = product.stock > 0,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val initial = rememberSaveable(product.id) { product.stock.toLong() }
                CountUpText(
                    target = product.stock.toLong(),
                    from = initial,
                    durationMillis = 350,
                    style = MnsTheme.typography.displaySmall,
                    color = when {
                        product.isOutOfStock -> MnsTheme.colors.danger
                        product.isLowStock -> MnsTheme.colors.warning
                        else -> MnsTheme.colors.textPrimary
                    },
                )
                MnsText(
                    text = stringResource(R.string.inventory_units),
                    style = MnsTheme.typography.bodySmall,
                    color = MnsTheme.colors.textSecondary,
                )
            }
            MnsIconButton(
                icon = Icons.Filled.Add,
                contentDescription = stringResource(R.string.inventory_add_one),
                onClick = { onAdjust(1) },
                variant = MnsButtonVariant.PRIMARY,
            )
        }
        MnsButton(
            text = stringResource(R.string.inventory_restock),
            onClick = { onAdjust(RESTOCK_AMOUNT) },
            variant = MnsButtonVariant.SECONDARY,
            size = MnsButtonSize.SMALL,
            fillMaxWidth = true,
        )
        MnsDivider()
        MnsText(
            text = stringResource(R.string.inventory_history),
            style = MnsTheme.typography.labelLarge,
            color = MnsTheme.colors.textSecondary,
        )
        if (movements.isEmpty()) {
            MnsText(
                text = stringResource(R.string.inventory_history_empty),
                style = MnsTheme.typography.bodySmall,
                color = MnsTheme.colors.textTertiary,
            )
        }
        movements.forEach { movement ->
            key(movement.id) { MovementRow(movement) }
        }
    }
}

@Composable
private fun MovementRow(movement: StockMovement) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    val formatter = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
    AnimatedVisibility(visibleState = visible, enter = expandVertically() + fadeIn()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val isEntry = movement.delta > 0
            MnsTag(
                text = stringResource(if (isEntry) R.string.inventory_entry else R.string.inventory_exit),
                status = if (isEntry) MnsStatus.SUCCESS else MnsStatus.DANGER,
            )
            MnsText(
                text = if (isEntry) "+${movement.delta}" else movement.delta.toString(),
                style = MnsTheme.typography.titleSmall,
                color = if (isEntry) MnsTheme.colors.success else MnsTheme.colors.danger,
            )
            MnsText(
                text = formatter.format(Date(movement.createdAt)),
                style = MnsTheme.typography.bodySmall,
                color = MnsTheme.colors.textSecondary,
            )
        }
    }
}

private const val RESTOCK_AMOUNT = 10
