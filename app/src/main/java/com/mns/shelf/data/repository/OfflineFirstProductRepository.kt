package com.mns.shelf.data.repository

import com.mns.shelf.core.observability.LogLevel
import com.mns.shelf.core.observability.Logger
import com.mns.shelf.core.observability.warn
import com.mns.shelf.data.local.ProductDao
import com.mns.shelf.data.local.StockChange
import com.mns.shelf.data.local.StockMovementEntity
import com.mns.shelf.data.remote.ProductApi
import com.mns.shelf.di.IoDispatcher
import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.model.StockAdjustmentResult
import com.mns.shelf.domain.model.StockMovement
import com.mns.shelf.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

class OfflineFirstProductRepository @Inject constructor(
    private val api: ProductApi,
    private val dao: ProductDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val logger: Logger,
) : ProductRepository {

    override fun observeProducts(): Flow<List<Product>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }.distinctUntilChanged()

    override fun observeProduct(id: String): Flow<Product?> =
        dao.observeById(id).map { it?.toDomain() }.distinctUntilChanged()

    override fun observeFavorites(): Flow<List<Product>> =
        dao.observeFavorites().map { rows -> rows.map { it.toDomain() } }.distinctUntilChanged()

    override suspend fun refresh(): RefreshResult = withContext(ioDispatcher) {
        try {
            val now = System.currentTimeMillis()
            val products = api.getProducts().products.map { it.toEntity(now) }
            dao.replaceRemote(products)
            logger.event("catalog_synced", mapOf("products" to products.size))
            RefreshResult.Success
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: IOException) {
            failure(AppError.NETWORK, exception)
        } catch (exception: HttpException) {
            failure(AppError.SERVER, exception)
        } catch (exception: SerializationException) {
            failure(AppError.SERVER, exception)
        } catch (exception: Exception) {
            failure(AppError.UNKNOWN, exception)
        }
    }

    override suspend fun toggleFavorite(id: String) = withContext(ioDispatcher) {
        dao.toggleFavorite(id, System.currentTimeMillis())
    }

    override fun observeStockMovements(productId: String): Flow<List<StockMovement>> =
        dao.observeMovements(productId, MOVEMENTS_LIMIT).map { rows -> rows.map { it.toDomain() } }

    override suspend fun createProduct(draft: ProductDraft): String = withContext(ioDispatcher) {
        val id = "local-${UUID.randomUUID()}"
        dao.insertProduct(draft.toEntity(id, System.currentTimeMillis()))
        logger.event("product_created", mapOf("id" to id, "category" to draft.category))
        id
    }

    override suspend fun adjustStock(productId: String, delta: Int): StockAdjustmentResult =
        withContext(ioDispatcher) {
            val movement = StockMovementEntity(
                productId = productId,
                delta = delta,
                createdAt = System.currentTimeMillis(),
            )
            when (val change = dao.applyMovement(movement)) {
                is StockChange.Applied -> {
                    logger.event("stock_adjusted", mapOf("id" to productId, "delta" to delta, "stock" to change.stock))
                    StockAdjustmentResult.Success(change.stock)
                }
                is StockChange.Insufficient -> {
                    logger.warn(TAG, "Rejected movement $delta for $productId, only ${change.available} available")
                    StockAdjustmentResult.InsufficientStock(change.available)
                }
                StockChange.Missing -> {
                    logger.warn(TAG, "Stock movement for unknown product $productId")
                    StockAdjustmentResult.NotFound
                }
            }
        }

    private fun failure(error: AppError, exception: Exception): RefreshResult {
        val level = if (error == AppError.NETWORK) LogLevel.WARN else LogLevel.ERROR
        logger.log(level, TAG, "Catalog sync failed with $error", exception)
        return RefreshResult.Failure(error)
    }

    private companion object {
        const val TAG = "ProductRepository"
        const val MOVEMENTS_LIMIT = 8
    }
}
