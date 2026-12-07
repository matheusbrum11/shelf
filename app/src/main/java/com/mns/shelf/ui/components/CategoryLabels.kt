package com.mns.shelf.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mns.shelf.R

private val categoryLabels = mapOf(
    "Bakery" to R.string.category_bakery,
    "Dairy" to R.string.category_dairy,
    "Drinks" to R.string.category_drinks,
    "Produce" to R.string.category_produce,
    "Snacks" to R.string.category_snacks,
)

@Composable
fun categoryLabel(category: String): String =
    categoryLabels[category]?.let { stringResource(it) } ?: category
