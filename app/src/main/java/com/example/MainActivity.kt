package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AssetCategory
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AssetDetailScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.FramixTheme
import com.example.ui.viewmodel.FramixViewModel

private object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val ADMIN = "admin"
    const val CATEGORY = "category/{categoryId}"
    const val DETAIL = "detail/{assetId}"

    fun category(id: String) = "category/$id"
    fun detail(id: String) = "detail/$id"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelTabs = listOf(
    BottomNavTab(
        route = Routes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    BottomNavTab(
        route = Routes.SEARCH,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_tab_search"
    ),
    BottomNavTab(
        route = Routes.FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_favorites"
    ),
    BottomNavTab(
        route = Routes.ADMIN,
        labelRes = R.string.nav_admin,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_tab_admin"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FramixViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val adminState by viewModel.adminState.collectAsStateWithLifecycle()

            FramixTheme(darkTheme = uiState.isDarkTheme) {
                FramixApp(
                    viewModel = viewModel,
                    uiState = uiState,
                    adminState = adminState
                )
            }
        }
    }
}

@Composable
private fun FramixApp(
    viewModel: FramixViewModel,
    uiState: com.example.ui.viewmodel.FramixUiState,
    adminState: com.example.ui.viewmodel.AdminUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopLevelTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(top = innerPadding.calculateTopPadding()),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f),
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(240)
                        ) + fadeIn(tween(220))
                    },
                    popExitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onCategoryClick = { cat -> navController.navigate(Routes.category(cat.id)) },
                            onAssetClick = { asset -> navController.navigate(Routes.detail(asset.id)) },
                            onSearchBarClick = { navigateToTopLevel(Routes.SEARCH) },
                            onOpenAdminClick = { navigateToTopLevel(Routes.ADMIN) },
                            onToggleTheme = viewModel::toggleTheme,
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.SEARCH) {
                        SearchScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::updateSearchQuery,
                            onCategoryFilterChange = viewModel::setSearchCategoryFilter,
                            onAssetClick = { asset -> navController.navigate(Routes.detail(asset.id)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.FAVORITES) {
                        FavoritesScreen(
                            uiState = uiState,
                            onAssetClick = { asset -> navController.navigate(Routes.detail(asset.id)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            contentPadding = innerPadding
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminScreen(
                            uiState = uiState,
                            adminState = adminState,
                            onSaveAsset = viewModel::saveAsset,
                            onDeleteAsset = viewModel::deleteAsset,
                            onToggleVisible = viewModel::toggleVisible,
                            onToggleFeatured = viewModel::toggleFeatured,
                            onAddSubcategory = viewModel::addSubcategory,
                            onDeleteSubcategory = viewModel::deleteSubcategory,
                            onSaveSyncUrl = viewModel::saveSyncUrl,
                            onSyncNow = viewModel::syncCatalog,
                            onExportJson = viewModel::exportJson,
                            onClearExportedJson = viewModel::clearExportedJson,
                            onClearMessage = viewModel::clearAdminMessage,
                            onToggleTheme = viewModel::toggleTheme,
                            contentPadding = innerPadding
                        )
                    }

                    composable(
                        route = Routes.CATEGORY,
                        arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                    ) { entry ->
                        val catId = entry.arguments?.getString("categoryId") ?: AssetCategory.FONTS.id
                        CategoryDetailScreen(
                            category = AssetCategory.fromId(catId),
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAssetClick = { asset -> navController.navigate(Routes.detail(asset.id)) },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onOpenAdmin = { navigateToTopLevel(Routes.ADMIN) },
                            contentPadding = innerPadding
                        )
                    }

                    composable(
                        route = Routes.DETAIL,
                        arguments = listOf(navArgument("assetId") { type = NavType.StringType })
                    ) { entry ->
                        val assetId = entry.arguments?.getString("assetId") ?: return@composable
                        val asset = uiState.allAssets.firstOrNull { it.id == assetId }
                        if (asset != null) {
                            AssetDetailScreen(
                                asset = asset,
                                onBack = { navController.popBackStack() },
                                onRecordView = viewModel::recordView,
                                onRecordDownload = viewModel::recordDownload,
                                onToggleFavorite = viewModel::toggleFavorite,
                                contentPadding = innerPadding
                            )
                        }
                    }
                }
            }
        }
    }
}
