package com.mns.shelf.ui

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mns.shelf.domain.model.FieldError
import com.mns.shelf.domain.usecase.ExtractCategoriesUseCase
import com.mns.shelf.domain.usecase.ValidateProductDraftUseCase
import com.mns.shelf.testing.FakeProductRepository
import com.mns.shelf.testing.MainDispatcherRule
import com.mns.shelf.testing.product
import com.mns.shelf.ui.form.ProductFormEvent
import com.mns.shelf.ui.form.ProductFormViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ProductFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeProductRepository()

    private fun createViewModel() = ProductFormViewModel(
        repository = repository,
        validate = ValidateProductDraftUseCase(),
        extractCategories = ExtractCategoriesUseCase(),
    )

    @Test
    fun `invalid submit reveals errors and does not save`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(awaitItem().showErrors).isFalse()
            viewModel.onSave()
            val state = expectMostRecentItem()
            assertThat(state.showErrors).isTrue()
            assertThat(state.invalidSubmits).isEqualTo(1)
            assertThat(state.validation.name).isEqualTo(FieldError.REQUIRED)
        }
        assertThat(repository.createdDrafts).isEmpty()
    }

    @Test
    fun `valid submit saves the draft and emits the new id`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNameChange("Watermelon")
        viewModel.onCategorySelect("Produce")
        viewModel.onPriceChange(990)
        viewModel.onStockChange(5_000)

        viewModel.events.test {
            viewModel.onSave()
            assertThat(awaitItem()).isEqualTo(ProductFormEvent.Saved("local-1"))
        }
        val saved = repository.createdDrafts.single()
        assertThat(saved.name).isEqualTo("Watermelon")
        assertThat(saved.stock).isEqualTo(ValidateProductDraftUseCase.MAX_STOCK)
    }

    @Test
    fun `offers default and existing categories`() = runTest {
        repository.emit(listOf(product("1", category = "Frozen")))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertThat(expectMostRecentItem().categories).containsAtLeast("Bakery", "Frozen", "Produce")
        }
    }
}
