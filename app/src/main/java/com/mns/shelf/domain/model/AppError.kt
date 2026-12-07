package com.mns.shelf.domain.model

enum class AppError { NETWORK, SERVER, UNKNOWN }

sealed interface RefreshResult {
    data object Success : RefreshResult
    data class Failure(val error: AppError) : RefreshResult
}
