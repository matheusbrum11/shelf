package com.mns.shelf.domain.repository

import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.model.StockAdjustmentResult
import com.mns.shelf.domain.model.StockMovement
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
    fun observeProduct(id: String): Flow<Product?>
    fun observeFavorites(): Flow<List<Product>>
    fun observeStockMovements(productId: String): Flow<List<StockMovement>>
    suspend fun refresh(): RefreshResult
    suspend fun toggleFavorite(id: String)
    suspend fun createProduct(draft: ProductDraft): String
    suspend fun adjustStock(productId: String, delta: Int): StockAdjustmentResult
}
