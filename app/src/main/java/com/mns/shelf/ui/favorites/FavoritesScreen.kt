package com.mns.shelf.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.designsystem.component.layout.MnsScaffold
import com.mns.designsystem.component.layout.MnsTopBar
import com.mns.designsystem.component.status.MnsEmptyState
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.designsystem.component.ShelfStateSwitcher
import com.mns.shelf.designsystem.motion.rememberStaggerState
import com.mns.shelf.designsystem.motion.staggeredEntrance
import com.mns.shelf.ui.components.ProductCard

@Composable
fun FavoritesScreen(
    onProductClick: (String) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val count = (state as? FavoritesUiState.Items)?.products?.size ?: 0

    MnsScaffold(
        topBar = {
            MnsTopBar(
                title = stringResource(R.string.favorites_title),
                subtitle = if (count > 0) pluralStringResource(R.plurals.favorites_count, count, count) else null,
            )
        },
    ) { padding ->
        ShelfStateSwitcher(
            targetState = state,
            contentKey = { it::class },
            modifier = Modifier.fillMaxSize(),
        ) { current ->
            when (current) {
                FavoritesUiState.Loading -> Unit
                FavoritesUiState.Empty -> MnsEmptyState(
                    title = stringResource(R.string.favorites_empty_title),
                    description = stringResource(R.string.favorites_empty_description),
                    icon = Icons.Filled.FavoriteBorder,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
                is FavoritesUiState.Items -> {
                    val stagger = rememberStaggerState()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = MnsTheme.spacing.screenHorizontal,
                            end = MnsTheme.spacing.screenHorizontal,
                            top = padding.calculateTopPadding() + MnsTheme.spacing.sm,
                            bottom = padding.calculateBottomPadding() + MnsTheme.spacing.base,
                        ),
                        verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
                    ) {
                        itemsIndexed(current.products, key = { _, product -> product.id }) { index, product ->
                            ProductCard(
                                product = product,
                                origin = "favorites",
                                onClick = { onProductClick(product.id) },
                                onToggleFavorite = { viewModel.onToggleFavorite(product.id) },
                                modifier = Modifier
                                    .animateItem()
                                    .staggeredEntrance(stagger, product.id, index),
                            )
                        }
                    }
                }
            }
        }
    }
}
