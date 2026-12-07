package com.mns.shelf.testing

import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.model.StockAdjustmentResult
import com.mns.shelf.domain.model.StockMovement
import com.mns.shelf.domain.repository.ProductRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeProductRepository : ProductRepository {

    private val products = MutableStateFlow<List<Product>>(emptyList())
    var nextRefreshResult: RefreshResult = RefreshResult.Success
    var productsAfterRefresh: List<Product>? = null
    var refreshGate: CompletableDeferred<Unit>? = null
    var refreshCalls = 0
        private set
    val createdDrafts = mutableListOf<ProductDraft>()

    fun emit(items: List<Product>) {
        products.value = items
    }

    override fun observeProducts(): Flow<List<Product>> = products

    override fun observeProduct(id: String): Flow<Product?> = products.map { list -> list.firstOrNull { it.id == id } }

    override fun observeFavorites(): Flow<List<Product>> = products.map { list -> list.filter { it.isFavorite } }

    override fun observeStockMovements(productId: String): Flow<List<StockMovement>> = flowOf(emptyList())

    override suspend fun refresh(): RefreshResult {
        refreshCalls++
        refreshGate?.await()
        productsAfterRefresh?.let { products.value = it }
        return nextRefreshResult
    }

    override suspend fun toggleFavorite(id: String) {
        products.update { list -> list.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it } }
    }

    override suspend fun createProduct(draft: ProductDraft): String {
        createdDrafts += draft
        return "local-${createdDrafts.size}"
    }

    override suspend fun adjustStock(productId: String, delta: Int): StockAdjustmentResult {
        val product = products.value.firstOrNull { it.id == productId } ?: return StockAdjustmentResult.NotFound
        val updated = product.stock + delta
        if (updated < 0) return StockAdjustmentResult.InsufficientStock(product.stock)
        products.update { list -> list.map { if (it.id == productId) it.copy(stock = updated) else it } }
        return StockAdjustmentResult.Success(updated)
    }
}
