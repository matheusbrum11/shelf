package com.mns.shelf.ui.form

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.ProductDraftValidation
import com.mns.shelf.domain.repository.ProductRepository
import com.mns.shelf.domain.usecase.ExtractCategoriesUseCase
import com.mns.shelf.domain.usecase.ValidateProductDraftUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductFormUiState(
    val draft: ProductDraft = ProductDraft(),
    val categories: List<String> = emptyList(),
    val validation: ProductDraftValidation = ProductDraftValidation(),
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    val invalidSubmits: Int = 0,
)

sealed interface ProductFormEvent {
    data class Saved(val productId: String) : ProductFormEvent
}

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val validate: ValidateProductDraftUseCase,
    extractCategories: ExtractCategoriesUseCase,
) : ViewModel() {

    private val form = MutableStateFlow(ProductFormUiState())
    private val eventChannel = Channel<ProductFormEvent>(Channel.BUFFERED)

    val events: Flow<ProductFormEvent> = eventChannel.receiveAsFlow()

    var name by mutableStateOf("")
        private set

    var description by mutableStateOf("")
        private set

    val uiState: StateFlow<ProductFormUiState> = combine(form, repository.observeProducts()) { state, products ->
        val categories = (DEFAULT_CATEGORIES + extractCategories(products)).distinct().sorted()
        state.copy(categories = categories, validation = validate(state.draft))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductFormUiState(categories = DEFAULT_CATEGORIES))

    fun onNameChange(value: String) {
        name = value
        updateDraft { it.copy(name = value) }
    }

    fun onDescriptionChange(value: String) {
        description = value
        updateDraft { it.copy(description = value) }
    }

    fun onCategorySelect(value: String) = updateDraft { it.copy(category = value) }

    fun onPriceChange(cents: Long) = updateDraft { it.copy(priceCents = cents) }

    fun onStockChange(value: Int) = updateDraft {
        it.copy(stock = value.coerceIn(0, ValidateProductDraftUseCase.MAX_STOCK))
    }

    fun onEmojiSelect(emoji: String, tintHex: String) = updateDraft { it.copy(emoji = emoji, tintHex = tintHex) }

    fun onSave() {
        val current = form.value
        if (current.isSaving) return
        if (!validate(current.draft).isValid) {
            form.update { it.copy(showErrors = true, invalidSubmits = it.invalidSubmits + 1) }
            return
        }
        viewModelScope.launch {
            form.update { it.copy(isSaving = true) }
            val id = repository.createProduct(current.draft)
            form.update { it.copy(isSaving = false) }
            eventChannel.send(ProductFormEvent.Saved(id))
        }
    }

    private fun updateDraft(transform: (ProductDraft) -> ProductDraft) {
        form.update { it.copy(draft = transform(it.draft)) }
    }

    private companion object {
        val DEFAULT_CATEGORIES = listOf("Bakery", "Dairy", "Drinks", "Produce", "Snacks")
    }
}
