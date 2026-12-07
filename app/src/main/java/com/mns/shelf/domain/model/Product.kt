package com.mns.shelf.domain.model

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val priceCents: Long,
    val rating: Float,
    val stock: Int,
    val emoji: String,
    val tintHex: String,
    val isFavorite: Boolean,
    val isLocal: Boolean = false,
) {
    val isOutOfStock: Boolean get() = stock <= 0
    val isLowStock: Boolean get() = stock in 1..LOW_STOCK_THRESHOLD

    companion object {
        const val LOW_STOCK_THRESHOLD = 5
    }
}
