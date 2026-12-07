package com.mns.shelf.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mns.designsystem.component.layout.MnsBottomNavBar
import com.mns.designsystem.component.layout.MnsNavItem
import com.mns.designsystem.theme.MnsTheme
import com.mns.shelf.R
import com.mns.shelf.ui.catalog.CatalogScreen
import com.mns.shelf.ui.components.LocalNavAnimatedVisibilityScope
import com.mns.shelf.ui.components.LocalSharedTransitionScope
import com.mns.shelf.ui.detail.ProductDetailScreen
import com.mns.shelf.ui.favorites.FavoritesScreen
import com.mns.shelf.ui.navigation.CatalogRoute
import com.mns.shelf.ui.navigation.FavoritesRoute
import com.mns.shelf.ui.navigation.ProductDetailRoute
import com.mns.shelf.ui.navigation.ProductFormRoute
import com.mns.shelf.ui.form.ProductFormScreen
import com.mns.shelf.ui.navigation.SettingsRoute
import com.mns.shelf.ui.settings.SettingsScreen

private enum class TopLevelDestination(val id: String, val route: Any) {
    CATALOG("catalog", CatalogRoute),
    FAVORITES("favorites", FavoritesRoute),
    SETTINGS("settings", SettingsRoute),
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ShelfApp(favoritesCount: Int) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val current = destination.topLevel()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MnsTheme.colors.background),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    NavHost(
                        navController = navController,
                        startDestination = CatalogRoute,
                        enterTransition = { fadeIn(tween(320)) + scaleIn(tween(320), initialScale = 0.98f) },
                        exitTransition = { fadeOut(tween(200)) },
                        popEnterTransition = { fadeIn(tween(320)) },
                        popExitTransition = { fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.98f) },
                    ) {
                        shelfGraph(navController)
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = current != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            ShelfBottomBar(
                selected = current ?: TopLevelDestination.CATALOG,
                favoritesCount = favoritesCount,
                onSelect = { navController.navigateTopLevel(it) },
            )
        }
    }
}

private fun NavGraphBuilder.shelfGraph(navController: NavHostController) {
    val openProduct: (String, String) -> Unit = { id, origin ->
        navController.navigate(ProductDetailRoute(productId = id, origin = origin))
    }
    composable<CatalogRoute> {
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            CatalogScreen(
                onProductClick = { openProduct(it, "catalog") },
                onAddProduct = { navController.navigate(ProductFormRoute) },
            )
        }
    }
    composable<FavoritesRoute> {
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            FavoritesScreen(onProductClick = { openProduct(it, "favorites") })
        }
    }
    composable<SettingsRoute> {
        SettingsScreen()
    }
    composable<ProductFormRoute> {
        ProductFormScreen(
            onBack = { navController.popBackStack() },
            onSaved = { id ->
                navController.navigate(ProductDetailRoute(productId = id, origin = "form")) {
                    popUpTo<ProductFormRoute> { inclusive = true }
                }
            },
        )
    }
    composable<ProductDetailRoute> {
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
            ProductDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun ShelfBottomBar(
    selected: TopLevelDestination,
    favoritesCount: Int,
    onSelect: (TopLevelDestination) -> Unit,
) {
    val items = listOf(
        MnsNavItem(
            id = TopLevelDestination.CATALOG.id,
            label = stringResource(R.string.nav_catalog),
            icon = Icons.Outlined.Home,
            selectedIcon = Icons.Filled.Home,
        ),
        MnsNavItem(
            id = TopLevelDestination.FAVORITES.id,
            label = stringResource(R.string.nav_favorites),
            icon = Icons.Filled.FavoriteBorder,
            selectedIcon = Icons.Filled.Favorite,
            badgeCount = favoritesCount.takeIf { it > 0 },
        ),
        MnsNavItem(
            id = TopLevelDestination.SETTINGS.id,
            label = stringResource(R.string.nav_settings),
            icon = Icons.Outlined.Settings,
            selectedIcon = Icons.Filled.Settings,
        ),
    )
    MnsBottomNavBar(
        items = items,
        selectedId = selected.id,
        onSelect = { item -> TopLevelDestination.entries.first { it.id == item.id }.let(onSelect) },
        containerColor = MnsTheme.colors.surface,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun NavDestination?.topLevel(): TopLevelDestination? = when {
    this == null -> TopLevelDestination.CATALOG
    hasRoute<CatalogRoute>() -> TopLevelDestination.CATALOG
    hasRoute<FavoritesRoute>() -> TopLevelDestination.FAVORITES
    hasRoute<SettingsRoute>() -> TopLevelDestination.SETTINGS
    else -> null
}

private fun NavHostController.navigateTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
