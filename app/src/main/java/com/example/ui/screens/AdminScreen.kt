package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AssetEntity
import com.example.data.model.AssetCategory
import com.example.ui.components.formatCompactCount
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.CategoryStats
import com.example.ui.viewmodel.FramixUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminScreen(
    uiState: FramixUiState,
    adminState: AdminUiState,
    onSaveAsset: (
        existingId: String?,
        title: String,
        description: String,
        categoryId: String,
        subcategoryName: String,
        thumbnailUri: String,
        downloadUrl: String,
        fileFormat: String,
        fileSize: String,
        compatibility: String,
        isFeatured: Boolean,
        isVisible: Boolean,
        onComplete: () -> Unit
    ) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onToggleVisible: (AssetEntity) -> Unit,
    onToggleFeatured: (AssetEntity) -> Unit,
    onAddSubcategory: (String, String) -> Unit,
    onDeleteSubcategory: (Int) -> Unit,
    onSaveSyncUrl: (String) -> Unit,
    onSyncNow: (String) -> Unit,
    onExportJson: () -> Unit,
    onClearExportedJson: () -> Unit,
    onClearMessage: () -> Unit,
    onToggleTheme: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingAsset by remember { mutableStateOf<AssetEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<AssetEntity?>(null) }
    var contentCategoryFilter by remember { mutableStateOf<String?>(null) }

    val tabs = listOf(
        stringResource(R.string.admin_tab_overview),
        stringResource(R.string.admin_tab_content),
        stringResource(R.string.admin_tab_subcategories),
        stringResource(R.string.admin_tab_sync)
    )

    LaunchedEffect(adminState.message) {
        adminState.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onClearMessage()
        }
    }

    LaunchedEffect(adminState.exportedJson) {
        val json = adminState.exportedJson
        if (json != null) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("framix_catalog_json", json))
            Toast.makeText(context, "تم نسخ ملف JSON للكتالوج إلى الحافظة", Toast.LENGTH_LONG).show()
            onClearExportedJson()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding() + 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.admin_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.admin_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = {
                    editingAsset = null
                    showEditor = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("admin_add_asset_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(4.dp))
                Text("إضافة")
            }
        }

        Spacer(Modifier.height(10.dp))

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(
                uiState = uiState,
                contentPadding = contentPadding
            )
            1 -> AdminContentTab(
                uiState = uiState,
                selectedCategoryId = contentCategoryFilter,
                onCategoryFilterChange = { contentCategoryFilter = it },
                onEdit = {
                    editingAsset = it
                    showEditor = true
                },
                onDelete = { deleteCandidate = it },
                onToggleVisible = onToggleVisible,
                onToggleFeatured = onToggleFeatured,
                contentPadding = contentPadding
            )
            2 -> AdminSubcategoriesTab(
                uiState = uiState,
                onAddSubcategory = onAddSubcategory,
                onDeleteSubcategory = onDeleteSubcategory,
                contentPadding = contentPadding
            )
            3 -> AdminSyncTab(
                uiState = uiState,
                adminState = adminState,
                onSaveSyncUrl = onSaveSyncUrl,
                onSyncNow = onSyncNow,
                onExportJson = onExportJson,
                onToggleTheme = onToggleTheme,
                contentPadding = contentPadding
            )
        }
    }

    if (showEditor) {
        AssetEditorDialog(
            initialAsset = editingAsset,
            defaultCategoryId = contentCategoryFilter ?: AssetCategory.FONTS.id,
            allSubcategories = uiState.subcategories,
            onDismiss = { showEditor = false },
            onSave = { id, title, desc, catId, sub, thumb, dl, fmt, size, compat, feat, vis ->
                onSaveAsset(id, title, desc, catId, sub, thumb, dl, fmt, size, compat, feat, vis) {
                    showEditor = false
                }
            }
        )
    }

    deleteCandidate?.let { asset ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("تأكيد الحذف") },
            text = { Text("هل تريد حذف الملحق \"${asset.title}\" نهائياً؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAsset(asset.id)
                        deleteCandidate = null
                    }
                ) {
                    Text(stringResource(R.string.delete_asset), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    uiState: FramixUiState,
    contentPadding: PaddingValues
) {
    val topAssets = remember(uiState.allAssets) {
        uiState.allAssets.sortedByDescending { it.downloadsCount }.take(5)
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "إجمالي الملحقات",
                    value = "${uiState.allAssets.size}",
                    icon = Icons.Rounded.Inventory2,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "عناصر مخفية",
                    value = "${uiState.hiddenCount}",
                    icon = Icons.Rounded.VisibilityOff,
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "إجمالي المشاهدات",
                    value = formatCompactCount(uiState.totalViews),
                    icon = Icons.Rounded.Visibility,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "إجمالي التحميلات",
                    value = formatCompactCount(uiState.totalDownloads),
                    icon = Icons.Rounded.Download,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Downloads per Category Chart
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "التحميلات حسب الأقسام العشرة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    CategoryDownloadsBarChart(stats = uiState.categoryStats)
                }
            }
        }

        item {
            Text(
                text = "الأكثر تحميلاً",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(topAssets, key = { it.id }) { asset ->
            val cat = AssetCategory.fromId(asset.categoryId)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = asset.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cat.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = cat.accentColor
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${formatCompactCount(asset.downloadsCount)} تحميل",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDownloadsBarChart(stats: List<CategoryStats>) {
    val maxVal = (stats.maxOfOrNull { it.totalDownloads } ?: 1).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            if (stats.isEmpty()) return@Canvas
            val barCount = stats.size
            val gap = 8.dp.toPx()
            val barWidth = (size.width - gap * (barCount - 1)) / barCount
            stats.forEachIndexed { idx, item ->
                val ratio = item.totalDownloads.toFloat() / maxVal.toFloat()
                val barHeight = (size.height * ratio).coerceAtLeast(8f)
                val x = idx * (barWidth + gap)
                val y = size.height - barHeight
                drawRoundRect(
                    color = item.category.accentColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        stats.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { stat ->
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(stat.category.accentColor, RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = stat.category.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatCompactCount(stat.totalDownloads),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminContentTab(
    uiState: FramixUiState,
    selectedCategoryId: String?,
    onCategoryFilterChange: (String?) -> Unit,
    onEdit: (AssetEntity) -> Unit,
    onDelete: (AssetEntity) -> Unit,
    onToggleVisible: (AssetEntity) -> Unit,
    onToggleFeatured: (AssetEntity) -> Unit,
    contentPadding: PaddingValues
) {
    val filtered = remember(uiState.allAssets, selectedCategoryId) {
        if (selectedCategoryId == null) uiState.allAssets
        else uiState.allAssets.filter { it.categoryId == selectedCategoryId }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onCategoryFilterChange(null) },
                        label = { Text("الكل (${uiState.allAssets.size})") }
                    )
                }
                items(AssetCategory.entries, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = {
                            onCategoryFilterChange(if (selectedCategoryId == cat.id) null else cat.id)
                        },
                        label = { Text(cat.titleAr) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { asset ->
            val cat = AssetCategory.fromId(asset.categoryId)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (asset.isVisible) MaterialTheme.colorScheme.outlineVariant
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = asset.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cat.titleAr} • ${asset.subcategoryName} • ${if (asset.isVisible) "ظاهر" else "مخفي"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (asset.isVisible) cat.accentColor else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleFeatured(asset) }) {
                            Icon(
                                imageVector = if (asset.isFeatured) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "تمييز العنصر",
                                tint = if (asset.isFeatured) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleVisible(asset) }) {
                            Icon(
                                imageVector = if (asset.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "إظهار أو إخفاء",
                                tint = if (asset.isVisible) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            )
                        }
                        IconButton(onClick = { onEdit(asset) }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "تعديل",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDelete(asset) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "حذف",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSubcategoriesTab(
    uiState: FramixUiState,
    onAddSubcategory: (String, String) -> Unit,
    onDeleteSubcategory: (Int) -> Unit,
    contentPadding: PaddingValues
) {
    var selectedCategory by remember { mutableStateOf(AssetCategory.FONTS) }
    var newSubName by remember { mutableStateOf("") }

    val subs = remember(uiState.subcategories, selectedCategory) {
        uiState.subcategories.filter { it.categoryId == selectedCategory.id }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AssetCategory.entries, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.titleAr) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newSubName,
                    onValueChange = { newSubName = it },
                    label = { Text("قسم فرعي جديد لـ ${selectedCategory.titleAr}") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddSubcategory(selectedCategory.id, newSubName)
                        newSubName = ""
                    },
                    enabled = newSubName.isNotBlank(),
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة قسم فرعي")
                }
            }
        }
        items(subs, key = { it.id }) { sub ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sub.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { onDeleteSubcategory(sub.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "حذف القسم الفرعي",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSyncTab(
    uiState: FramixUiState,
    adminState: AdminUiState,
    onSaveSyncUrl: (String) -> Unit,
    onSyncNow: (String) -> Unit,
    onExportJson: () -> Unit,
    onToggleTheme: () -> Unit,
    contentPadding: PaddingValues
) {
    var apiUrl by remember(uiState.syncApiUrl) { mutableStateOf(uiState.syncApiUrl) }
    val lastSyncText = remember(uiState.lastSyncMs) {
        if (uiState.lastSyncMs == 0L) "لم تتم مزامنة خارجية بعد"
        else SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(uiState.lastSyncMs))
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مزامنة لوحة التحكم الخارجية (API / JSON)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "اربط التطبيق برابط API أو ملف JSON مستضاف خارجياً لسحب التحديثات الجديدة وإضافتها تلقائياً دون الحاجة لتحديث التطبيق. تُحفظ جميع التعديلات المحلية على الجهاز باستخدام Room.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = apiUrl,
                        onValueChange = { apiUrl = it },
                        label = { Text("رابط API (https://.../catalog.json)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "آخر مزامنة: $lastSyncText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSaveSyncUrl(apiUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("حفظ الرابط")
                        }
                        Button(
                            onClick = { onSyncNow(apiUrl) },
                            enabled = !adminState.isSyncing && apiUrl.isNotBlank(),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (adminState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(stringResource(R.string.sync_now))
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تصدير الكتالوج للرفع على الويب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "انسخ جميع الأقسام والملحقات الحالية بصيغة JSON لرفعها على لوحة التحكم الخاصة بك أو على استضافة خارجية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.export_json))
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (uiState.isDarkTheme) stringResource(R.string.dark_mode) else stringResource(R.string.light_mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Switch(
                        checked = uiState.isDarkTheme,
                        onCheckedChange = { onToggleTheme() }
                    )
                }
            }
        }
    }
}
