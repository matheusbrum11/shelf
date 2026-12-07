package com.mns.shelf.ui.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.repository.ProductRepository
import com.mns.shelf.domain.usecase.ExtractCategoriesUseCase
import com.mns.shelf.domain.usecase.FilterCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val filterCatalog: FilterCatalogUseCase,
    private val extractCategories: ExtractCategoriesUseCase,
) : ViewModel() {

    private data class SyncState(
        val isRefreshing: Boolean = false,
        val completedOnce: Boolean = false,
        val error: AppError? = null,
    )

    private data class Filters(val query: String = "", val category: String? = null)

    private val filters = MutableStateFlow(Filters())
    private val sync = MutableStateFlow(SyncState())
    private val eventChannel = Channel<CatalogEvent>(Channel.BUFFERED)

    val events: Flow<CatalogEvent> = eventChannel.receiveAsFlow()

    var query by mutableStateOf("")
        private set

    val uiState: StateFlow<CatalogUiState> = combine(
        repository.observeProducts(),
        filters,
        sync,
    ) { products, filters, sync -> reduce(products, filters, sync) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CatalogUiState())

    init {
        refresh()
    }

    fun onQueryChange(value: String) {
        query = value
        filters.update { it.copy(query = value) }
    }

    fun onCategoryClick(category: String) {
        filters.update { it.copy(category = if (it.category == category) null else category) }
    }

    fun onToggleFavorite(productId: String) {
        viewModelScope.launch { repository.toggleFavorite(productId) }
    }

    fun refresh() {
        if (sync.value.isRefreshing) return
        viewModelScope.launch {
            sync.update { it.copy(isRefreshing = true) }
            when (val result = repository.refresh()) {
                RefreshResult.Success -> sync.value = SyncState(completedOnce = true)
                is RefreshResult.Failure -> {
                    sync.value = SyncState(completedOnce = true, error = result.error)
                    eventChannel.send(CatalogEvent.ShowError(result.error))
                }
            }
        }
    }

    private fun reduce(products: List<Product>, filters: Filters, sync: SyncState): CatalogUiState {
        val visible = filterCatalog(products, filters.query, filters.category)
        val content = when {
            products.isEmpty() && (sync.error != null) -> CatalogContent.Failure(sync.error)
            products.isEmpty() && !sync.completedOnce -> CatalogContent.Loading
            visible.isEmpty() -> CatalogContent.Empty
            else -> CatalogContent.Items(visible)
        }
        return CatalogUiState(
            content = content,
            categories = extractCategories(products),
            selectedCategory = filters.category,
            isRefreshing = sync.isRefreshing && products.isNotEmpty(),
            isShowingCache = sync.error != null && products.isNotEmpty(),
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
