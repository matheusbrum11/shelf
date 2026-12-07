package com.mns.shelf.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

private const val PRODUCT_COLUMNS = """
    p.id, p.name, p.description, p.category, p.priceCents, p.rating,
    p.stock + COALESCE((SELECT SUM(m.delta) FROM stock_movements m WHERE m.productId = p.id), 0) AS stock,
    p.emoji, p.tint, p.syncedAt, p.isLocal
"""

@Dao
abstract class ProductDao {

    @Query(
        """
        SELECT $PRODUCT_COLUMNS, (f.productId IS NOT NULL) AS is_favorite
        FROM products p LEFT JOIN favorites f ON f.productId = p.id
        ORDER BY p.name
        """,
    )
    abstract fun observeAll(): Flow<List<ProductWithFavorite>>

    @Query(
        """
        SELECT $PRODUCT_COLUMNS, (f.productId IS NOT NULL) AS is_favorite
        FROM products p LEFT JOIN favorites f ON f.productId = p.id
        WHERE p.id = :id
        """,
    )
    abstract fun observeById(id: String): Flow<ProductWithFavorite?>

    @Query(
        """
        SELECT $PRODUCT_COLUMNS, 1 AS is_favorite
        FROM products p INNER JOIN favorites f ON f.productId = p.id
        ORDER BY f.createdAt DESC
        """,
    )
    abstract fun observeFavorites(): Flow<List<ProductWithFavorite>>

    @Upsert
    abstract suspend fun upsert(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE isLocal = 0 AND id NOT IN (:ids)")
    abstract suspend fun deleteRemoteNotIn(ids: List<String>)

    @Transaction
    open suspend fun replaceRemote(products: List<ProductEntity>) {
        upsert(products)
        deleteRemoteNotIn(products.map { it.id })
    }

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :id)")
    abstract suspend fun isFavorite(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :id")
    abstract suspend fun deleteFavorite(id: String)

    @Transaction
    open suspend fun toggleFavorite(id: String, now: Long) {
        if (isFavorite(id)) deleteFavorite(id) else insertFavorite(FavoriteEntity(id, now))
    }

    @Query(
        """
        SELECT p.stock + COALESCE((SELECT SUM(m.delta) FROM stock_movements m WHERE m.productId = p.id), 0)
        FROM products p WHERE p.id = :id
        """,
    )
    abstract suspend fun currentStock(id: String): Int?

    @Insert
    abstract suspend fun insertMovement(movement: StockMovementEntity)

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC, id DESC LIMIT :limit")
    abstract fun observeMovements(productId: String, limit: Int): Flow<List<StockMovementEntity>>

    @Transaction
    open suspend fun applyMovement(movement: StockMovementEntity): StockChange {
        val current = currentStock(movement.productId) ?: return StockChange.Missing
        val updated = current + movement.delta
        if (updated < 0) return StockChange.Insufficient(current)
        insertMovement(movement)
        return StockChange.Applied(updated)
    }
}

sealed interface StockChange {
    data class Applied(val stock: Int) : StockChange
    data class Insufficient(val available: Int) : StockChange
    data object Missing : StockChange
}
