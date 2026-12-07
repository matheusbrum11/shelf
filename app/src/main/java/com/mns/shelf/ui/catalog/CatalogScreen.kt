package com.mns.shelf.ui.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mns.designsystem.component.action.MnsButton
import com.mns.designsystem.component.action.MnsFab
import com.mns.designsystem.component.input.MnsChip
import com.mns.designsystem.component.input.MnsSearchField
import com.mns.designsystem.component.status.MnsAlert
import com.mns.designsystem.component.status.MnsEmptyState
import com.mns.designsystem.theme.MnsTheme
import com.mns.designsystem.token.MnsStatus
import com.mns.shelf.R
import com.mns.shelf.designsystem.component.ShelfStateSwitcher
import com.mns.shelf.designsystem.component.SkeletonProductRow
import com.mns.shelf.designsystem.effect.AuroraBackground
import com.mns.shelf.designsystem.motion.rememberStaggerState
import com.mns.shelf.designsystem.motion.staggeredEntrance
import com.mns.shelf.designsystem.text.RevealText
import com.mns.shelf.designsystem.text.ShinyText
import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.Product
import com.mns.shelf.ui.components.ProductCard
import com.mns.shelf.ui.components.categoryLabel
import com.mns.shelf.ui.components.messageRes

@Composable
fun CatalogScreen(
    onProductClick: (String) -> Unit,
    onAddProduct: () -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CatalogEvent.ShowError -> snackbarHostState.showSnackbar(context.getString(event.error.messageRes()))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CatalogContent(
            state = state,
            query = viewModel.query,
            onQueryChange = viewModel::onQueryChange,
            onCategoryClick = viewModel::onCategoryClick,
            onRefresh = viewModel::refresh,
            onProductClick = onProductClick,
            onToggleFavorite = viewModel::onToggleFavorite,
        )
        MnsFab(
            icon = Icons.Filled.Add,
            contentDescription = stringResource(R.string.catalog_new_product),
            label = stringResource(R.string.catalog_new_product),
            expanded = true,
            onClick = onAddProduct,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(MnsTheme.spacing.base),
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogContent(
    state: CatalogUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogHeader(
            query = query,
            onQueryChange = onQueryChange,
        )
        CategoryRow(
            categories = state.categories,
            selected = state.selectedCategory,
            onClick = onCategoryClick,
        )
        AnimatedVisibility(
            visible = state.isShowingCache,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            MnsAlert(
                title = stringResource(R.string.catalog_offline_title),
                message = stringResource(R.string.catalog_offline_message),
                status = MnsStatus.WARNING,
                icon = Icons.Filled.Warning,
                modifier = Modifier.padding(
                    horizontal = MnsTheme.spacing.screenHorizontal,
                    vertical = MnsTheme.spacing.sm,
                ),
            )
        }
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
        ) {
            ShelfStateSwitcher(
                targetState = state.content,
                contentKey = { it::class },
                modifier = Modifier.fillMaxSize(),
            ) { content ->
                when (content) {
                    CatalogContent.Loading -> LoadingList()
                    is CatalogContent.Failure -> FailureState(content.error, onRefresh)
                    CatalogContent.Empty -> MnsEmptyState(
                        title = stringResource(R.string.catalog_empty_title),
                        description = stringResource(R.string.catalog_empty_description),
                        icon = Icons.Filled.Search,
                    )
                    is CatalogContent.Items -> ProductList(
                        products = content.products,
                        onProductClick = onProductClick,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(query: String, onQueryChange: (String) -> Unit) {
    AuroraBackground(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(
                    horizontal = MnsTheme.spacing.screenHorizontal,
                    vertical = MnsTheme.spacing.base,
                ),
            verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
        ) {
            RevealText(text = stringResource(R.string.catalog_greeting))
            ShinyText(text = stringResource(R.string.catalog_tagline))
            MnsSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.catalog_search_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MnsTheme.spacing.sm),
            )
        }
    }
}

@Composable
private fun CategoryRow(categories: List<String>, selected: String?, onClick: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(
            horizontal = MnsTheme.spacing.screenHorizontal,
            vertical = MnsTheme.spacing.sm,
        ),
        horizontalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
    ) {
        items(categories, key = { it }) { category ->
            MnsChip(
                label = categoryLabel(category),
                selected = category == selected,
                onClick = { onClick(category) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun ProductList(
    products: List<Product>,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val stagger = rememberStaggerState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = MnsTheme.spacing.screenHorizontal,
            end = MnsTheme.spacing.screenHorizontal,
            top = MnsTheme.spacing.sm,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.md),
    ) {
        itemsIndexed(products, key = { _, (id) -> id }) { index, product ->
            ProductCard(
                product = product,
                origin = "catalog",
                onClick = { onProductClick(product.id) },
                onToggleFavorite = { onToggleFavorite(product.id) },
                modifier = Modifier
                    .animateItem()
                    .staggeredEntrance(stagger, product.id, index),
            )
        }
    }
}

@Composable
private fun LoadingList() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = MnsTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(MnsTheme.spacing.sm),
    ) {
        repeat(6) { SkeletonProductRow() }
    }
}

@Composable
private fun FailureState(error: AppError, onRetry: () -> Unit) {
    MnsEmptyState(
        title = stringResource(R.string.catalog_error_title),
        description = stringResource(error.messageRes()),
        icon = Icons.Filled.Warning,
        action = {
            MnsButton(
                text = stringResource(R.string.catalog_retry),
                onClick = onRetry,
                leadingIcon = Icons.Filled.Refresh,
            )
        },
    )
}
