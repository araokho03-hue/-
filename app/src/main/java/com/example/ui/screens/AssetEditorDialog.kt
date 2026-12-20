package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.AssetEntity
import com.example.data.local.SubcategoryEntity
import com.example.data.model.AssetCategory

@Composable
fun AssetEditorDialog(
    initialAsset: AssetEntity?,
    defaultCategoryId: String,
    allSubcategories: List<SubcategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (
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
        isVisible: Boolean
    ) -> Unit
) {
    val context = LocalContext.current

    var selectedCategoryId by remember {
        mutableStateOf(initialAsset?.categoryId ?: defaultCategoryId)
    }
    var title by remember { mutableStateOf(initialAsset?.title ?: "") }
    var description by remember { mutableStateOf(initialAsset?.description ?: "") }
    var subcategoryName by remember { mutableStateOf(initialAsset?.subcategoryName ?: "") }
    var thumbnailUri by remember { mutableStateOf(initialAsset?.thumbnailUri ?: "") }
    var downloadUrl by remember { mutableStateOf(initialAsset?.downloadUrl ?: "") }
    var fileFormat by remember {
        mutableStateOf(
            initialAsset?.fileFormat ?: AssetCategory.fromId(selectedCategoryId).defaultFormat
        )
    }
    var fileSize by remember { mutableStateOf(initialAsset?.fileSize ?: "2.0 MB") }
    var compatibility by remember { mutableStateOf(initialAsset?.compatibility ?: "Alight Motion • Android") }
    var isFeatured by remember { mutableStateOf(initialAsset?.isFeatured ?: false) }
    var isVisible by remember { mutableStateOf(initialAsset?.isVisible ?: true) }

    val availableSubcats = remember(allSubcategories, selectedCategoryId) {
        allSubcategories.filter { it.categoryId == selectedCategoryId }.map { it.name }.distinct()
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            thumbnailUri = uri.toString()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            downloadUrl = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialAsset == null) {
                        stringResource(R.string.add_asset)
                    } else {
                        stringResource(R.string.edit_asset)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "القسم الرئيسي",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(AssetCategory.entries, key = { it.id }) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = {
                                selectedCategoryId = cat.id
                                if (initialAsset == null) {
                                    fileFormat = cat.defaultFormat
                                }
                            },
                            label = { Text(cat.titleAr) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الملحق *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف الملحق") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (availableSubcats.isNotEmpty()) {
                    Text(
                        text = "القسم الفرعي",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(availableSubcats) { sub ->
                            FilterChip(
                                selected = subcategoryName == sub,
                                onClick = { subcategoryName = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = subcategoryName,
                    onValueChange = { subcategoryName = it },
                    label = { Text("اسم القسم الفرعي") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = fileFormat,
                        onValueChange = { fileFormat = it },
                        label = { Text("الصيغة") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fileSize,
                        onValueChange = { fileSize = it },
                        label = { Text("الحجم") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = compatibility,
                    onValueChange = { compatibility = it },
                    label = { Text("التوافق") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Thumbnail picker + URL
                OutlinedTextField(
                    value = thumbnailUri,
                    onValueChange = { thumbnailUri = it },
                    label = { Text("رابط الصورة المصغرة (أو اختر من الجهاز)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("اختيار صورة من الجهاز")
                }

                // File / Download link picker + URL
                OutlinedTextField(
                    value = downloadUrl,
                    onValueChange = { downloadUrl = it },
                    label = { Text("رابط التحميل المباشر (أو اختر ملفاً)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        filePickerLauncher.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("إرفاق ملف أو مشروع من الجهاز")
                }

                // Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("عرض ضمن المختارات المميزة", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إظهار العنصر للمستخدمين", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isVisible,
                        onCheckedChange = { isVisible = it }
                    )
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = {
                            onSave(
                                initialAsset?.id,
                                title,
                                description,
                                selectedCategoryId,
                                subcategoryName,
                                thumbnailUri,
                                downloadUrl,
                                fileFormat,
                                fileSize,
                                compatibility,
                                isFeatured,
                                isVisible
                            )
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("editor_save_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    }
}
