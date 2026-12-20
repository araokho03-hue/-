package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AssetEntity
import com.example.data.model.AssetCategory
import com.example.ui.components.formatCompactCount
import kotlinx.coroutines.delay

@Composable
fun AssetDetailScreen(
    asset: AssetEntity,
    onBack: () -> Unit,
    onRecordView: (String) -> Unit,
    onRecordDownload: (String) -> Unit,
    onToggleFavorite: (AssetEntity) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    val category = AssetCategory.fromId(asset.categoryId)

    var filterIntensity by remember { mutableFloatStateOf(0.65f) }
    var fontPreviewSize by remember { mutableFloatStateOf(28f) }
    var motionPlaying by remember { mutableStateOf(false) }

    val motionScale by animateFloatAsState(
        targetValue = if (motionPlaying) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "motionScale"
    )
    val motionRotate by animateFloatAsState(
        targetValue = if (motionPlaying) -6f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "motionRotate"
    )

    LaunchedEffect(asset.id) {
        onRecordView(asset.id)
    }

    LaunchedEffect(motionPlaying) {
        if (motionPlaying) {
            delay(900)
            motionPlaying = false
        }
    }

    val colorMatrix = remember(filterIntensity, category) {
        val sat = 0.6f + filterIntensity * 1.1f
        ColorMatrix().apply { setToSaturation(sat) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 28.dp)
    ) {
        // Preview Studio Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        ) {
            if (category == AssetCategory.FONTS) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(category.secondaryColor, MaterialTheme.colorScheme.background)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = "إبداع التصميم يبدأ بخط",
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = fontPreviewSize.sp),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "FRAMIX STUDIO • 123456",
                            style = MaterialTheme.typography.titleMedium,
                            color = category.accentColor
                        )
                    }
                }
            } else {
                val imageModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (category == AssetCategory.TEXT_MOTION || category == AssetCategory.AM_RANDOM) {
                            scaleX = motionScale
                            scaleY = motionScale
                            rotationZ = motionRotate
                        }
                    }

                val isFilterCategory = category == AssetCategory.AM_FILTERS ||
                    category == AssetCategory.POLARR ||
                    category == AssetCategory.RAP_FX

                if (asset.thumbnailUri.isNotBlank()) {
                    AsyncImage(
                        model = asset.thumbnailUri,
                        contentDescription = asset.title,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (isFilterCategory) ColorFilter.colorMatrix(colorMatrix) else null,
                        modifier = imageModifier
                    )
                } else {
                    Image(
                        painter = painterResource(id = category.coverRes),
                        contentDescription = asset.title,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (isFilterCategory) ColorFilter.colorMatrix(colorMatrix) else null,
                        modifier = imageModifier
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
                if (category == AssetCategory.TEXT_MOTION || category == AssetCategory.AM_RANDOM) {
                    Text(
                        text = "معاينة الحركة",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                scaleX = motionScale
                                scaleY = motionScale
                                rotationZ = motionRotate
                            }
                    )
                }
            }

            // Top Action Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = contentPadding.calculateTopPadding() + 8.dp, start = 12.dp, end = 12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x990B0B10))
                        .testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { onToggleFavorite(asset) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x990B0B10))
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (asset.isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (asset.isFavorite) MaterialTheme.colorScheme.secondary else Color.White
                        )
                    }
                    IconButton(
                        onClick = { shareAsset(context, asset, category) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x990B0B10))
                            .testTag("detail_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.share_asset),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Body Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badges Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = category.accentColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = category.titleAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = category.accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = asset.subcategoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (asset.isFeatured) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "مميز",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            // Title & Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = asset.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = asset.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Interactive Preview Control Card
            when (category) {
                AssetCategory.FONTS -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "معاينة حجم الخط: ${fontPreviewSize.toInt()}sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Slider(
                                value = fontPreviewSize,
                                onValueChange = { fontPreviewSize = it },
                                valueRange = 18f..38f,
                                colors = SliderDefaults.colors(thumbColor = category.accentColor, activeTrackColor = category.accentColor)
                            )
                        }
                    }
                }
                AssetCategory.AM_FILTERS, AssetCategory.POLARR, AssetCategory.RAP_FX -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "قوة معاينة الفلتر: ${(filterIntensity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Slider(
                                value = filterIntensity,
                                onValueChange = { filterIntensity = it },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = category.accentColor, activeTrackColor = category.accentColor)
                            )
                        }
                    }
                }
                AssetCategory.TEXT_MOTION, AssetCategory.AM_RANDOM -> {
                    OutlinedButton(
                        onClick = { motionPlaying = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_motion_preview_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("تشغيل معاينة الحركة")
                    }
                }
                else -> Unit
            }

            // Stats Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpecStatBox(
                    label = "المشاهدات",
                    value = formatCompactCount(asset.viewsCount),
                    icon = Icons.Rounded.Visibility,
                    modifier = Modifier.weight(1f)
                )
                SpecStatBox(
                    label = "التحميلات",
                    value = formatCompactCount(asset.downloadsCount),
                    icon = Icons.Rounded.Download,
                    modifier = Modifier.weight(1f)
                )
                SpecStatBox(
                    label = "الحجم",
                    value = asset.fileSize,
                    icon = null,
                    modifier = Modifier.weight(1f)
                )
            }

            // Technical Specifications
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpecRow("صيغة الملف", asset.fileFormat)
                    SpecRow("التوافق", asset.compatibility)
                    SpecRow("القسم", category.titleAr)
                    SpecRow("التصنيف الفرعي", asset.subcategoryName)
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onRecordDownload(asset.id)
                        handleDownloadAction(context, asset)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("download_asset_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.download_asset))
                }
                OutlinedButton(
                    onClick = { copyAssetLink(context, asset) },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("copy_link_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.copy_link))
                }
            }
        }
    }
}

@Composable
private fun SpecStatBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun handleDownloadAction(context: Context, asset: AssetEntity) {
    val url = asset.downloadUrl.trim()
    if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("content://")) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "تعذر فتح رابط التحميل، تم نسخه للحافظة", Toast.LENGTH_SHORT).show()
            copyAssetLink(context, asset)
        }
    } else {
        Toast.makeText(
            context,
            "تم تسجيل التحميل! أضف رابط التحميل المباشر من لوحة الإدارة لفتح الملف تلقائياً.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun copyAssetLink(context: Context, asset: AssetEntity) {
    val text = asset.downloadUrl.ifBlank { "${asset.title} (${asset.fileFormat})" }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("framix_asset", text))
    Toast.makeText(context, "تم نسخ الرابط إلى الحافظة", Toast.LENGTH_SHORT).show()
}

private fun shareAsset(context: Context, asset: AssetEntity, category: AssetCategory) {
    val shareText = buildString {
        appendLine("ملحق ${category.titleAr} من فريمكس:")
        appendLine(asset.title)
        if (asset.downloadUrl.isNotBlank()) {
            appendLine(asset.downloadUrl)
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة الملحق"))
}
