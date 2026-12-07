package com.mns.shelf.domain.model

data class StockMovement(
    val id: Long,
    val delta: Int,
    val createdAt: Long,
)

sealed interface StockAdjustmentResult {
    data class Success(val stock: Int) : StockAdjustmentResult
    data class InsufficientStock(val available: Int) : StockAdjustmentResult
    data object NotFound : StockAdjustmentResult
}

data class ProductDraft(
    val name: String = "",
    val description: String = "",
    val category: String? = null,
    val priceCents: Long = 0L,
    val stock: Int = 0,
    val emoji: String = "📦",
    val tintHex: String = "#8C9EFF",
)

enum class FieldError { REQUIRED, TOO_SHORT, TOO_LONG, MUST_BE_POSITIVE }

data class ProductDraftValidation(
    val name: FieldError? = null,
    val description: FieldError? = null,
    val category: FieldError? = null,
    val price: FieldError? = null,
) {
    val isValid: Boolean get() = name == null && description == null && category == null && price == null
}
