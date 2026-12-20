package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AssetEntity
import com.example.data.model.AssetCategory
import com.example.ui.components.AssetListCard
import com.example.ui.components.EmptyStateView
import com.example.ui.viewmodel.FramixUiState

private enum class CategorySortOption(val label: String) {
    NEWEST("الأحدث"),
    DOWNLOADS("الأكثر تحميلاً"),
    FEATURED("المميزة")
}

@Composable
fun CategoryDetailScreen(
    category: AssetCategory,
    uiState: FramixUiState,
    onBack: () -> Unit,
    onAssetClick: (AssetEntity) -> Unit,
    onToggleFavorite: (AssetEntity) -> Unit,
    onOpenAdmin: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var selectedSubcategory by remember(category.id) { mutableStateOf<String?>(null) }
    var sortOption by remember(category.id) { mutableStateOf(CategorySortOption.NEWEST) }

    val subcategories = remember(uiState.subcategories, category.id) {
        uiState.subcategories
            .filter { it.categoryId == category.id }
            .map { it.name }
            .distinct()
    }

    val items = remember(uiState.visibleAssets, category.id, selectedSubcategory, sortOption) {
        val base = uiState.visibleAssets.filter { asset ->
            asset.categoryId == category.id &&
                (selectedSubcategory == null || asset.subcategoryName == selectedSubcategory)
        }
        when (sortOption) {
            CategorySortOption.NEWEST -> base.sortedByDescending { it.createdAt }
            CategorySortOption.DOWNLOADS -> base.sortedByDescending { it.downloadsCount }
            CategorySortOption.FEATURED -> base.sortedWith(
                compareByDescending<AssetEntity> { it.isFeatured }.thenByDescending { it.downloadsCount }
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Artwork Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = category.coverRes),
                    contentDescription = category.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    category.secondaryColor.copy(alpha = 0.72f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(top = contentPadding.calculateTopPadding() + 8.dp, start = 12.dp)
                        .align(Alignment.TopStart)
                        .clip(CircleShape)
                        .background(Color(0x880B0B10))
                        .testTag("category_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(category.accentColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = category.titleAr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${category.subtitleAr} • ${items.size} عنصر",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Subcategory Filters
        if (subcategories.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubcategory == null,
                            onClick = { selectedSubcategory = null },
                            label = { Text("الكل") },
                            modifier = Modifier.testTag("subcat_chip_all")
                        )
                    }
                    items(subcategories) { sub ->
                        FilterChip(
                            selected = selectedSubcategory == sub,
                            onClick = {
                                selectedSubcategory = if (selectedSubcategory == sub) null else sub
                            },
                            label = { Text(sub) }
                        )
                    }
                }
            }
        }

        // Sort Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CategorySortOption.entries) { option ->
                    Surface(
                        onClick = { sortOption = option },
                        shape = RoundedCornerShape(50),
                        color = if (sortOption == option) {
                            category.accentColor.copy(alpha = 0.22f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sortOption == option) category.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Items List or Empty State
        if (items.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.FolderOpen,
                    title = stringResource(R.string.empty_category_title),
                    description = stringResource(R.string.empty_category_desc),
                    action = {
                        Button(onClick = onOpenAdmin) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.add_asset))
                        }
                    }
                )
            }
        } else {
            items(items, key = { it.id }) { asset ->
                AssetListCard(
                    asset = asset,
                    onClick = { onAssetClick(asset) },
                    onToggleFavorite = { onToggleFavorite(asset) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
