package com.mns.shelf.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val priceCents: Long,
    val rating: Float,
    val stock: Int,
    val emoji: String,
    val tint: String,
    val syncedAt: Long,
    @ColumnInfo(defaultValue = "0") val isLocal: Boolean = false,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val createdAt: Long,
)

@Entity(tableName = "stock_movements", indices = [Index("productId")])
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val delta: Int,
    val createdAt: Long,
)

data class ProductWithFavorite(
    @Embedded val product: ProductEntity,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean,
)
