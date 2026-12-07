package com.mns.shelf.domain.usecase

import com.mns.shelf.domain.model.Product
import javax.inject.Inject

class FilterCatalogUseCase @Inject constructor() {

    operator fun invoke(products: List<Product>, query: String, category: String?): List<Product> {
        val normalized = query.trim()
        return products.filter { product ->
            val matchesCategory = category == null || product.category == category
            val matchesQuery = normalized.isEmpty() ||
                product.name.contains(normalized, ignoreCase = true) ||
                product.category.contains(normalized, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }
}
