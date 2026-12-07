package com.mns.shelf.data.repository

import com.mns.shelf.data.local.ProductEntity
import com.mns.shelf.data.local.ProductWithFavorite
import com.mns.shelf.data.local.StockMovementEntity
import com.mns.shelf.data.remote.ProductDto
import com.mns.shelf.domain.model.Product
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.StockMovement

fun ProductDto.toEntity(syncedAt: Long): ProductEntity = ProductEntity(
    id = id,
    name = name,
    description = description,
    category = category,
    priceCents = priceCents,
    rating = rating,
    stock = stock,
    emoji = emoji,
    tint = tint,
    syncedAt = syncedAt,
)

fun ProductWithFavorite.toDomain(): Product = Product(
    id = product.id,
    name = product.name,
    description = product.description,
    category = product.category,
    priceCents = product.priceCents,
    rating = product.rating,
    stock = product.stock,
    emoji = product.emoji,
    tintHex = product.tint,
    isFavorite = isFavorite,
    isLocal = product.isLocal,
)

fun ProductDraft.toEntity(id: String, createdAt: Long): ProductEntity = ProductEntity(
    id = id,
    name = name.trim(),
    description = description.trim(),
    category = category.orEmpty(),
    priceCents = priceCents,
    rating = 0f,
    stock = stock,
    emoji = emoji,
    tint = tintHex,
    syncedAt = createdAt,
    isLocal = true,
)

fun StockMovementEntity.toDomain(): StockMovement = StockMovement(
    id = id,
    delta = delta,
    createdAt = createdAt,
)
