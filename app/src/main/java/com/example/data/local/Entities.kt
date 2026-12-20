package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val subcategoryName: String,
    val thumbnailUri: String = "",
    val downloadUrl: String = "",
    val fileFormat: String = "XML",
    val fileSize: String = "2.4 MB",
    val compatibility: String = "Alight Motion / Android",
    val isFeatured: Boolean = false,
    val isVisible: Boolean = true,
    val isFavorite: Boolean = false,
    val viewsCount: Int = 0,
    val downloadsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subcategories")
data class SubcategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
