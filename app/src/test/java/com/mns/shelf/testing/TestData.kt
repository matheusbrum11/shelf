package com.mns.shelf.testing

import com.mns.shelf.domain.model.Product

fun product(
    id: String,
    name: String = "Product $id",
    category: String = "Produce",
    stock: Int = 10,
    isFavorite: Boolean = false,
) = Product(
    id = id,
    name = name,
    description = "Description $id",
    category = category,
    priceCents = 1_000,
    rating = 4.5f,
    stock = stock,
    emoji = "🍎",
    tintHex = "#FF0000",
    isFavorite = isFavorite,
)
