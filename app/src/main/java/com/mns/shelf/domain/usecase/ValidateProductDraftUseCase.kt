package com.mns.shelf.domain.usecase

import com.mns.shelf.domain.model.FieldError
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.model.ProductDraftValidation
import javax.inject.Inject

class ValidateProductDraftUseCase @Inject constructor() {

    operator fun invoke(draft: ProductDraft): ProductDraftValidation {
        val name = draft.name.trim()
        return ProductDraftValidation(
            name = when {
                name.isEmpty() -> FieldError.REQUIRED
                name.length < NAME_MIN_LENGTH -> FieldError.TOO_SHORT
                name.length > NAME_MAX_LENGTH -> FieldError.TOO_LONG
                else -> null
            },
            description = if (draft.description.trim().length > DESCRIPTION_MAX_LENGTH) FieldError.TOO_LONG else null,
            category = if (draft.category.isNullOrBlank()) FieldError.REQUIRED else null,
            price = if (draft.priceCents <= 0L) FieldError.MUST_BE_POSITIVE else null,
        )
    }

    companion object {
        const val NAME_MIN_LENGTH = 3
        const val NAME_MAX_LENGTH = 40
        const val DESCRIPTION_MAX_LENGTH = 200
        const val MAX_STOCK = 999
    }
}
