package com.mns.shelf.ui.components

import androidx.annotation.StringRes
import com.mns.shelf.R
import com.mns.shelf.domain.model.AppError

@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NETWORK -> R.string.error_network
    AppError.SERVER -> R.string.error_server
    AppError.UNKNOWN -> R.string.error_unknown
}
