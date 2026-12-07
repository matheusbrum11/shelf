package com.mns.shelf.domain

import com.google.common.truth.Truth.assertThat
import com.mns.shelf.domain.model.FieldError
import com.mns.shelf.domain.model.ProductDraft
import com.mns.shelf.domain.usecase.ValidateProductDraftUseCase
import org.junit.Test

class ValidateProductDraftUseCaseTest {

    private val validate = ValidateProductDraftUseCase()
    private val valid = ProductDraft(name = "Watermelon", category = "Produce", priceCents = 990)

    @Test
    fun `accepts a complete draft`() {
        assertThat(validate(valid).isValid).isTrue()
    }

    @Test
    fun `flags every missing required field`() {
        val result = validate(ProductDraft())
        assertThat(result.name).isEqualTo(FieldError.REQUIRED)
        assertThat(result.category).isEqualTo(FieldError.REQUIRED)
        assertThat(result.price).isEqualTo(FieldError.MUST_BE_POSITIVE)
        assertThat(result.isValid).isFalse()
    }

    @Test
    fun `trims the name before checking its length`() {
        assertThat(validate(valid.copy(name = "  ab  ")).name).isEqualTo(FieldError.TOO_SHORT)
        assertThat(validate(valid.copy(name = "x".repeat(41))).name).isEqualTo(FieldError.TOO_LONG)
    }

    @Test
    fun `limits description length`() {
        assertThat(validate(valid.copy(description = "x".repeat(201))).description).isEqualTo(FieldError.TOO_LONG)
    }
}
