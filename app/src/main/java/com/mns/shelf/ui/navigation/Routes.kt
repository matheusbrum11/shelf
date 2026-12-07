package com.mns.shelf.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CatalogRoute

@Serializable
data object FavoritesRoute

@Serializable
data object SettingsRoute

@Serializable
data class ProductDetailRoute(val productId: String, val origin: String)

@Serializable
data object ProductFormRoute
