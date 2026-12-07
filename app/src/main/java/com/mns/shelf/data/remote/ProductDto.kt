package com.mns.shelf.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductsResponse(
    @SerialName("products") val products: List<ProductDto>,
)

@Serializable
data class ProductDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String,
    @SerialName("category") val category: String,
    @SerialName("price_cents") val priceCents: Long,
    @SerialName("rating") val rating: Float,
    @SerialName("stock") val stock: Int,
    @SerialName("emoji") val emoji: String,
    @SerialName("tint") val tint: String,
)
