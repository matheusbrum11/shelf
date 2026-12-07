package com.mns.shelf.ui

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mns.shelf.domain.model.AppError
import com.mns.shelf.domain.model.RefreshResult
import com.mns.shelf.domain.usecase.ExtractCategoriesUseCase
import com.mns.shelf.domain.usecase.FilterCatalogUseCase
import com.mns.shelf.testing.FakeProductRepository
import com.mns.shelf.testing.MainDispatcherRule
import com.mns.shelf.testing.product
import com.mns.shelf.ui.catalog.CatalogContent
import com.mns.shelf.ui.catalog.CatalogEvent
import com.mns.shelf.ui.catalog.CatalogViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    private fun createViewModel() = CatalogViewModel(
        repository = repository,
        filterCatalog = FilterCatalogUseCase(),
        extractCategories = ExtractCategoriesUseCase(),
    )

    @Test
    fun `shows loading until the first sync finishes`() = runTest {
        repository.refreshGate = CompletableDeferred()
        repository.productsAfterRefresh = listOf(product("1"), product("2"))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(awaitItem().content).isEqualTo(CatalogContent.Loading)
            repository.refreshGate?.complete(Unit)
            val loaded = expectMostRecentItem()
            assertThat((loaded.content as CatalogContent.Items).products.map { it.id }).containsExactly("1", "2")
            assertThat(loaded.isShowingCache).isFalse()
        }
    }

    @Test
    fun `shows failure when sync fails without cache`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failure(AppError.NETWORK)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(expectMostRecentItem().content).isEqualTo(CatalogContent.Failure(AppError.NETWORK))
        }
    }

    @Test
    fun `keeps cached products and emits an error event when sync fails`() = runTest {
        repository.emit(listOf(product("1")))
        repository.nextRefreshResult = RefreshResult.Failure(AppError.SERVER)
        val viewModel = createViewModel()

        viewModel.events.test {
            assertThat(awaitItem()).isEqualTo(CatalogEvent.ShowError(AppError.SERVER))
        }
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertThat(state.content).isInstanceOf(CatalogContent.Items::class.java)
            assertThat(state.isShowingCache).isTrue()
        }
    }

    @Test
    fun `filters by query and toggles category selection`() = runTest {
        repository.productsAfterRefresh = listOf(
            product("1", name = "Avocado", category = "Produce"),
            product("2", name = "Sourdough", category = "Bakery"),
        )
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onCategoryClick("Bakery")
            assertThat((expectMostRecentItem().content as CatalogContent.Items).products.map { it.id }).containsExactly("2")

            viewModel.onQueryChange("avocado")
            assertThat(expectMostRecentItem().content).isEqualTo(CatalogContent.Empty)

            viewModel.onCategoryClick("Bakery")
            val state = expectMostRecentItem()
            assertThat(state.selectedCategory).isNull()
            assertThat((state.content as CatalogContent.Items).products.map { it.id }).containsExactly("1")
        }
    }

    @Test
    fun `toggling favorite updates the list`() = runTest {
        repository.productsAfterRefresh = listOf(product("1"))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onToggleFavorite("1")
            val products = (expectMostRecentItem().content as CatalogContent.Items).products
            assertThat(products.single().isFavorite).isTrue()
        }
    }
}
