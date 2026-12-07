package com.mns.shelf.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.StockAdjustmentResult
import com.mns.shelf.domain.model.StockMovement
import com.mns.shelf.domain.repository.ProductRepository
import com.mns.shelf.ui.navigation.ProductDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data object NotFound : ProductDetailUiState
    data class Content(val product: Product, val movements: List<StockMovement>) : ProductDetailUiState
}

sealed interface ProductDetailEvent {
    data class InsufficientStock(val available: Int) : ProductDetailEvent
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProductRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<ProductDetailRoute>()
    private val eventChannel = Channel<ProductDetailEvent>(Channel.BUFFERED)

    val origin: String = route.origin

    val events: Flow<ProductDetailEvent> = eventChannel.receiveAsFlow()

    val uiState: StateFlow<ProductDetailUiState> = combine(
        repository.observeProduct(route.productId),
        repository.observeStockMovements(route.productId),
    ) { product, movements ->
        product?.let { ProductDetailUiState.Content(it, movements) } ?: ProductDetailUiState.NotFound
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductDetailUiState.Loading)

    fun onToggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(route.productId) }
    }

    fun onAdjustStock(delta: Int) {
        viewModelScope.launch {
            val result = repository.adjustStock(route.productId, delta)
            if (result is StockAdjustmentResult.InsufficientStock) {
                eventChannel.send(ProductDetailEvent.InsufficientStock(result.available))
            }
        }
    }
}
