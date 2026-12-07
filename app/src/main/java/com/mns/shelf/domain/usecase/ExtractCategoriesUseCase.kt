package com.mns.shelf.domain.usecase

import com.mns.shelf.domain.model.Product
import javax.inject.Inject

class ExtractCategoriesUseCase @Inject constructor() {

    operator fun invoke(products: List<Product>): List<String> =
        products.map { it.category }.distinct().sorted()
}
