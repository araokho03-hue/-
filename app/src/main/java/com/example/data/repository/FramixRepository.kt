package com.example.data.repository

import com.example.data.local.AssetEntity
import com.example.data.local.FramixDao
import com.example.data.local.SeedCatalog
import com.example.data.local.SubcategoryEntity
import com.example.data.prefs.AppPreferences
import com.example.data.remote.CatalogApiService
import com.example.data.remote.RemoteAsset
import com.example.data.remote.RemoteCatalogResponse
import com.example.data.remote.RemoteSubcategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class FramixRepository(
    private val dao: FramixDao,
    private val apiService: CatalogApiService,
    private val preferences: AppPreferences
) {
    val allAssets: Flow<List<AssetEntity>> = dao.observeAllAssets()
    val visibleAssets: Flow<List<AssetEntity>> = dao.observeVisibleAssets()
    val allSubcategories: Flow<List<SubcategoryEntity>> = dao.observeAllSubcategories()
    val isDarkTheme: Flow<Boolean> = preferences.isDarkTheme
    val syncApiUrl: Flow<String> = preferences.syncApiUrl
    val lastSyncMs: Flow<Long> = preferences.lastSyncMs

    fun observeAssetById(id: String): Flow<AssetEntity?> = dao.observeAssetById(id)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getAssetCount() == 0) {
            dao.insertAssets(SeedCatalog.assets())
        }
        if (dao.getSubcategoryCount() == 0) {
            dao.insertSubcategories(SeedCatalog.subcategories())
        }
    }

    suspend fun saveAsset(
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
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty()) { "يرجى إدخال اسم الملحق" }
            val existing = existingId?.let { id ->
                dao.getAllAssetsOnce().firstOrNull { it.id == id }
            }
            val entity = AssetEntity(
                id = existing?.id ?: "asset-${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                description = description.trim().ifEmpty { "ملحق تصميم جاهز للاستخدام والتحميل." },
                categoryId = categoryId,
                subcategoryName = subcategoryName.trim().ifEmpty { "عام" },
                thumbnailUri = thumbnailUri.trim(),
                downloadUrl = downloadUrl.trim(),
                fileFormat = fileFormat.trim().ifEmpty { "XML" },
                fileSize = fileSize.trim().ifEmpty { "1.0 MB" },
                compatibility = compatibility.trim().ifEmpty { "Android" },
                isFeatured = isFeatured,
                isVisible = isVisible,
                isFavorite = existing?.isFavorite ?: false,
                viewsCount = existing?.viewsCount ?: 0,
                downloadsCount = existing?.downloadsCount ?: 0,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            dao.insertAsset(entity)
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAsset(id: String) = withContext(Dispatchers.IO) {
        dao.deleteAssetById(id)
    }

    suspend fun incrementViews(id: String) = withContext(Dispatchers.IO) {
        dao.incrementViews(id)
    }

    suspend fun incrementDownloads(id: String) = withContext(Dispatchers.IO) {
        dao.incrementDownloads(id)
    }

    suspend fun toggleFavorite(id: String, current: Boolean) = withContext(Dispatchers.IO) {
        dao.setFavorite(id, !current)
    }

    suspend fun toggleVisible(id: String, current: Boolean) = withContext(Dispatchers.IO) {
        dao.setVisible(id, !current)
    }

    suspend fun toggleFeatured(id: String, current: Boolean) = withContext(Dispatchers.IO) {
        dao.setFeatured(id, !current)
    }

    suspend fun addSubcategory(categoryId: String, name: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val trimmed = name.trim()
                require(trimmed.isNotEmpty()) { "يرجى إدخال اسم القسم الفرعي" }
                dao.insertSubcategory(
                    SubcategoryEntity(categoryId = categoryId, name = trimmed)
                )
                Result.success(Unit)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteSubcategory(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteSubcategoryById(id)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        preferences.setDarkTheme(enabled)
    }

    suspend fun setSyncApiUrl(url: String) {
        preferences.setSyncApiUrl(url)
    }

    suspend fun syncFromRemoteUrl(url: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val trimmed = url.trim()
            require(trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
                "يرجى إدخال رابط API صحيح يبدأ بـ https://"
            }
            preferences.setSyncApiUrl(trimmed)
            val response = apiService.fetchCatalog(trimmed)
            val existingById = dao.getAllAssetsOnce().associateBy { it.id }

            val mergedAssets = response.assets.map { remote ->
                val local = existingById[remote.id]
                AssetEntity(
                    id = remote.id,
                    title = remote.title,
                    description = remote.description,
                    categoryId = remote.categoryId,
                    subcategoryName = remote.subcategoryName.ifEmpty { "عام" },
                    thumbnailUri = remote.thumbnailUri,
                    downloadUrl = remote.downloadUrl,
                    fileFormat = remote.fileFormat,
                    fileSize = remote.fileSize,
                    compatibility = remote.compatibility,
                    isFeatured = remote.isFeatured,
                    isVisible = remote.isVisible,
                    isFavorite = local?.isFavorite ?: false,
                    viewsCount = maxOf(remote.viewsCount, local?.viewsCount ?: 0),
                    downloadsCount = maxOf(remote.downloadsCount, local?.downloadsCount ?: 0),
                    createdAt = remote.createdAt
                )
            }
            if (mergedAssets.isNotEmpty()) {
                dao.insertAssets(mergedAssets)
            }
            if (response.subcategories.isNotEmpty()) {
                val existingSubs = dao.getAllSubcategoriesOnce()
                    .map { it.categoryId to it.name }
                    .toSet()
                val newSubs = response.subcategories
                    .filterNot { (it.categoryId to it.name) in existingSubs }
                    .map { SubcategoryEntity(categoryId = it.categoryId, name = it.name) }
                if (newSubs.isNotEmpty()) {
                    dao.insertSubcategories(newSubs)
                }
            }
            preferences.setLastSyncMs(System.currentTimeMillis())
            Result.success(mergedAssets.size)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportCatalogJson(): String = withContext(Dispatchers.IO) {
        val assets = dao.getAllAssetsOnce().map {
            RemoteAsset(
                id = it.id,
                title = it.title,
                description = it.description,
                categoryId = it.categoryId,
                subcategoryName = it.subcategoryName,
                thumbnailUri = it.thumbnailUri,
                downloadUrl = it.downloadUrl,
                fileFormat = it.fileFormat,
                fileSize = it.fileSize,
                compatibility = it.compatibility,
                isFeatured = it.isFeatured,
                isVisible = it.isVisible,
                viewsCount = it.viewsCount,
                downloadsCount = it.downloadsCount,
                createdAt = it.createdAt
            )
        }
        val subcategories = dao.getAllSubcategoriesOnce().map {
            RemoteSubcategory(categoryId = it.categoryId, name = it.name)
        }
        val adapter = CatalogApiService.moshi.adapter(RemoteCatalogResponse::class.java).indent("  ")
        adapter.toJson(RemoteCatalogResponse(version = 1, subcategories = subcategories, assets = assets))
    }
}
