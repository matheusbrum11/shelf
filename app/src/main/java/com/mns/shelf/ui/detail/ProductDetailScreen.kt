package com.mns.shelf.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsButtonSize
import com.mns.designsystem.component.action.MnsButtonVariant
import com.mns.designsystem.component.layout.MnsScaffold
import com.mns.designsystem.component.layout.MnsTopBar
import com.mns.designsystem.component.status.MnsEmptyState
import com.mns.designsystem.component.status.MnsRating
import com.mns.designsystem.component.text.MnsHeading
import com.mns.designsystem.component.text.MnsHeadingLevel
import com.mns.designsystem.component.text.MnsText
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.designsystem.component.EmojiTile
import com.mns.shelf.designsystem.component.FavoriteButton
import com.mns.shelf.designsystem.component.toColorOr
import com.mns.shelf.designsystem.motion.rememberStaggerState
import com.mns.shelf.designsystem.motion.staggeredEntrance
import com.mns.shelf.designsystem.text.CountUpCurrency
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.StockMovement
import com.mns.shelf.ui.components.StockTag
import com.mns.shelf.ui.components.categoryLabel
import com.mns.shelf.ui.components.productSharedKey
import com.mns.shelf.ui.components.sharedBounds
import com.mns.shelf.ui.components.sharedElement

@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val product = (state as? ProductDetailUiState.Content)?.product
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ProductDetailEvent.InsufficientStock -> snackbarHostState.showSnackbar(
                    context.resources.getQuantityString(R.plurals.inventory_insufficient, event.available, event.available),
                )
            }
        }
    }

    MnsScaffold(
        topBar = {
            MnsTopBar(
                onNavigateBack = onBack,
                actions = {
                    if (product != null) {
                        FavoriteButton(
                            isFavorite = product.isFavorite,
                            onToggle = viewModel::onToggleFavorite,
                            contentDescription = stringResource(R.string.product_favorite, product.name),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val current = state) {
                ProductDetailUiState.Loading -> Unit
                ProductDetailUiState.NotFound -> MnsEmptyState(
                    title = stringResource(R.string.product_not_found),
                    icon = Icons.Filled.Info,
                )
                is ProductDetailUiState.Content -> ProductDetailContent(
                    product = current.product,
                    movements = current.movements,
                    origin = viewModel.origin,
                    onToggleFavorite = viewModel::onToggleFavorite,
                    onAdjustStock = viewModel::onAdjustStock,
                )
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            )
        }
    }
}

@Composable
private fun ProductDetailContent(
    product: Product,
    movements: List<StockMovement>,
    origin: String,
    onToggleFavorite: () -> Unit,
    onAdjustStock: (Int) -> Unit,
) {
    val stagger = rememberStaggerState()
    val spacing = MnsTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .sharedBounds(productSharedKey(origin, product.id, "card"))
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.base),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        EmojiTile(
            emoji = product.emoji,
            tint = product.tintHex.toColorOr(MnsTheme.colors.primaryContainer),
            emojiSize = 120.sp,
            shape = MnsTheme.shapes.extraLarge,
            modifier = Modifier
                .sharedElement(productSharedKey(origin, product.id, "image"))
                .fillMaxWidth()
                .height(280.dp),
        )
        Column(
            modifier = Modifier.staggeredEntrance(stagger, "title", 1),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            MnsText(
                text = categoryLabel(product.category).uppercase(),
                style = MnsTheme.typography.overline,
                color = MnsTheme.colors.textSecondary,
            )
            MnsHeading(
                text = product.name,
                level = MnsHeadingLevel.H1,
                modifier = Modifier.sharedElement(productSharedKey(origin, product.id, "name")),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (product.rating > 0f) MnsRating(rating = product.rating)
                StockTag(product)
            }
        }
        CountUpCurrency(
            cents = product.priceCents,
            style = MnsTheme.typography.displaySmall,
            modifier = Modifier.staggeredEntrance(stagger, "price", 2),
        )
        InventoryCard(
            product = product,
            movements = movements,
            onAdjust = onAdjustStock,
            modifier = Modifier.staggeredEntrance(stagger, "inventory", 3),
        )
        Column(
            modifier = Modifier.staggeredEntrance(stagger, "about", 4),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            MnsHeading(text = stringResource(R.string.product_about), level = MnsHeadingLevel.H3)
            MnsText(
                text = product.description.ifBlank { stringResource(R.string.product_no_description) },
                style = MnsTheme.typography.bodyLarge,
                color = MnsTheme.colors.textSecondary,
            )
        }
        AnimatedContent(
            targetState = product.isFavorite,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.staggeredEntrance(stagger, "action", 5),
            label = "favoriteAction",
        ) { isFavorite ->
            MnsButton(
                text = stringResource(if (isFavorite) R.string.product_remove_favorite else R.string.product_add_favorite),
                onClick = onToggleFavorite,
                variant = if (isFavorite) MnsButtonVariant.OUTLINED else MnsButtonVariant.PRIMARY,
                size = MnsButtonSize.LARGE,
                leadingIcon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                fillMaxWidth = true,
            )
        }
    }
}
