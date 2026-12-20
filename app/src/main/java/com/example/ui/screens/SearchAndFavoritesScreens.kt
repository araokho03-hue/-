package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AssetEntity
import com.example.data.model.AssetCategory
import com.example.ui.components.AssetListCard
import com.example.ui.components.EmptyStateView
import com.example.ui.viewmodel.FramixUiState

@Composable
fun SearchScreen(
    uiState: FramixUiState,
    onQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onAssetClick: (AssetEntity) -> Unit,
    onToggleFavorite: (AssetEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val filteredAssets = remember(uiState.visibleAssets, uiState.searchQuery, uiState.searchCategoryFilter) {
        val q = uiState.searchQuery.trim().lowercase()
        uiState.visibleAssets.filter { asset ->
            val matchesCat = uiState.searchCategoryFilter == null || asset.categoryId == uiState.searchCategoryFilter
            val catTitle = AssetCategory.fromId(asset.categoryId).titleAr.lowercase()
            val matchesQuery = q.isEmpty() ||
                asset.title.lowercase().contains(q) ||
                asset.description.lowercase().contains(q) ||
                asset.subcategoryName.lowercase().contains(q) ||
                asset.fileFormat.lowercase().contains(q) ||
                catTitle.contains(q)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding() + 12.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_search),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("search_input"),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "مسح البحث"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.searchCategoryFilter == null,
                    onClick = { onCategoryFilterChange(null) },
                    label = { Text("الكل") },
                    modifier = Modifier.testTag("search_filter_all")
                )
            }
            items(AssetCategory.entries, key = { it.id }) { cat ->
                FilterChip(
                    selected = uiState.searchCategoryFilter == cat.id,
                    onClick = {
                        onCategoryFilterChange(
                            if (uiState.searchCategoryFilter == cat.id) null else cat.id
                        )
                    },
                    label = { Text(cat.titleAr) },
                    modifier = Modifier.testTag("search_filter_${cat.id}")
                )
            }
        }

        Text(
            text = "${filteredAssets.size} نتيجة",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (filteredAssets.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.SearchOff,
                title = stringResource(R.string.empty_search_title),
                description = stringResource(R.string.empty_search_desc)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAssets, key = { it.id }) { asset ->
                    AssetListCard(
                        asset = asset,
                        onClick = { onAssetClick(asset) },
                        onToggleFavorite = { onToggleFavorite(asset) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    uiState: FramixUiState,
    onAssetClick: (AssetEntity) -> Unit,
    onToggleFavorite: (AssetEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding() + 12.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_favorites),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Text(
            text = "${uiState.favoriteAssets.size} ملحقات محفوظة",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (uiState.favoriteAssets.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.BookmarkBorder,
                title = stringResource(R.string.empty_favorites_title),
                description = stringResource(R.string.empty_favorites_desc),
                modifier = Modifier.padding(top = 48.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.favoriteAssets, key = { it.id }) { asset ->
                    AssetListCard(
                        asset = asset,
                        onClick = { onAssetClick(asset) },
                        onToggleFavorite = { onToggleFavorite(asset) }
                    )
                }
            }
        }
    }
}
