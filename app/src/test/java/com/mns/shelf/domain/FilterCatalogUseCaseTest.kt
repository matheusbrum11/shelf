package com.mns.shelf.domain

import com.google.common.truth.Truth.assertThat
import com.mns.shelf.domain.usecase.ExtractCategoriesUseCase
import com.mns.shelf.domain.usecase.FilterCatalogUseCase
import com.mns.shelf.testing.product
import org.junit.Test

class FilterCatalogUseCaseTest {

    private val filter = FilterCatalogUseCase()
    private val products = listOf(
        product("1", name = "Hass Avocado", category = "Produce"),
        product("2", name = "Sourdough Loaf", category = "Bakery"),
        product("3", name = "Butter Croissant", category = "Bakery"),
    )

    @Test
    fun `returns everything when query and category are empty`() {
        assertThat(filter(products, query = "  ", category = null)).isEqualTo(products)
    }

    @Test
    fun `matches name ignoring case`() {
        assertThat(filter(products, query = "avocado", category = null).map { it.id }).containsExactly("1")
    }

    @Test
    fun `combines query and category`() {
        assertThat(filter(products, query = "loaf", category = "Bakery").map { it.id }).containsExactly("2")
        assertThat(filter(products, query = "loaf", category = "Produce")).isEmpty()
    }

    @Test
    fun `extracts sorted distinct categories`() {
        assertThat(ExtractCategoriesUseCase()(products)).containsExactly("Bakery", "Produce").inOrder()
    }
}
