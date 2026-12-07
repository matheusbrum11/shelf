package com.mns.shelf.ui.catalog

import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.Product

sealed interface CatalogContent {
    data object Loading : CatalogContent
    data class Failure(val error: AppError) : CatalogContent
    data object Empty : CatalogContent
    data class Items(val products: List<Product>) : CatalogContent
}

data class CatalogUiState(
    val content: CatalogContent = CatalogContent.Loading,
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val isRefreshing: Boolean = false,
    val isShowingCache: Boolean = false,
)

sealed interface CatalogEvent {
    data class ShowError(val error: AppError) : CatalogEvent
}
