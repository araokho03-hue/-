package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AssetEntity
import com.example.data.local.FramixDatabase
import com.example.data.local.SubcategoryEntity
import com.example.data.model.AssetCategory
import com.example.data.prefs.AppPreferences
import com.example.data.remote.CatalogApiService
import com.example.data.repository.FramixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryStats(
    val category: AssetCategory,
    val itemCount: Int,
    val totalViews: Int,
    val totalDownloads: Int
)

data class AdminUiState(
    val isSyncing: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val exportedJson: String? = null
)

data class FramixUiState(
    val allAssets: List<AssetEntity> = emptyList(),
    val visibleAssets: List<AssetEntity> = emptyList(),
    val featuredAssets: List<AssetEntity> = emptyList(),
    val favoriteAssets: List<AssetEntity> = emptyList(),
    val subcategories: List<SubcategoryEntity> = emptyList(),
    val categoryCounts: Map<String, Int> = emptyMap(),
    val categoryStats: List<CategoryStats> = emptyList(),
    val totalViews: Int = 0,
    val totalDownloads: Int = 0,
    val hiddenCount: Int = 0,
    val isDarkTheme: Boolean = true,
    val syncApiUrl: String = "",
    val lastSyncMs: Long = 0L,
    val searchQuery: String = "",
    val searchCategoryFilter: String? = null,
    val isLoading: Boolean = true
)

class FramixViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FramixRepository = FramixRepository(
        dao = FramixDatabase.getInstance(application).framixDao(),
        apiService = CatalogApiService.create(),
        preferences = AppPreferences(application)
    )

    private val searchQuery = MutableStateFlow("")
    private val searchCategoryFilter = MutableStateFlow<String?>(null)
    private val _adminState = MutableStateFlow(AdminUiState())
    val adminState: StateFlow<AdminUiState> = _adminState

    val uiState: StateFlow<FramixUiState> = combine(
        repository.allAssets,
        repository.allSubcategories,
        repository.isDarkTheme,
        repository.syncApiUrl,
        repository.lastSyncMs,
        searchQuery,
        searchCategoryFilter
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val all = values[0] as List<AssetEntity>
        @Suppress("UNCHECKED_CAST")
        val subs = values[1] as List<SubcategoryEntity>
        val dark = values[2] as Boolean
        val syncUrl = values[3] as String
        val lastSync = values[4] as Long
        val query = values[5] as String
        val catFilter = values[6] as String?

        val visible = all.filter { it.isVisible }
        val featured = visible.filter { it.isFeatured }.ifEmpty { visible.take(5) }
        val favorites = visible.filter { it.isFavorite }
        val counts = visible.groupingBy { it.categoryId }.eachCount()
        val stats = AssetCategory.entries.map { cat ->
            val catItems = all.filter { it.categoryId == cat.id }
            CategoryStats(
                category = cat,
                itemCount = catItems.size,
                totalViews = catItems.sumOf { it.viewsCount },
                totalDownloads = catItems.sumOf { it.downloadsCount }
            )
        }

        FramixUiState(
            allAssets = all,
            visibleAssets = visible,
            featuredAssets = featured,
            favoriteAssets = favorites,
            subcategories = subs,
            categoryCounts = counts,
            categoryStats = stats,
            totalViews = all.sumOf { it.viewsCount },
            totalDownloads = all.sumOf { it.downloadsCount },
            hiddenCount = all.count { !it.isVisible },
            isDarkTheme = dark,
            syncApiUrl = syncUrl,
            lastSyncMs = lastSync,
            searchQuery = query,
            searchCategoryFilter = catFilter,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FramixUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setSearchCategoryFilter(categoryId: String?) {
        searchCategoryFilter.value = categoryId
    }

    fun toggleTheme() {
        val next = !uiState.value.isDarkTheme
        viewModelScope.launch { repository.setDarkTheme(next) }
    }

    fun recordView(assetId: String) {
        viewModelScope.launch { repository.incrementViews(assetId) }
    }

    fun recordDownload(assetId: String) {
        viewModelScope.launch { repository.incrementDownloads(assetId) }
    }

    fun toggleFavorite(asset: AssetEntity) {
        viewModelScope.launch { repository.toggleFavorite(asset.id, asset.isFavorite) }
    }

    fun toggleVisible(asset: AssetEntity) {
        viewModelScope.launch { repository.toggleVisible(asset.id, asset.isVisible) }
    }

    fun toggleFeatured(asset: AssetEntity) {
        viewModelScope.launch { repository.toggleFeatured(asset.id, asset.isFeatured) }
    }

    fun deleteAsset(assetId: String) {
        viewModelScope.launch {
            repository.deleteAsset(assetId)
            showAdminMessage("تم حذف الملحق بنجاح", isError = false)
        }
    }

    fun saveAsset(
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
    ) {
        viewModelScope.launch {
            val result = repository.saveAsset(
                existingId = existingId,
                title = title,
                description = description,
                categoryId = categoryId,
                subcategoryName = subcategoryName,
                thumbnailUri = thumbnailUri,
                downloadUrl = downloadUrl,
                fileFormat = fileFormat,
                fileSize = fileSize,
                compatibility = compatibility,
                isFeatured = isFeatured,
                isVisible = isVisible
            )
            result.onSuccess {
                showAdminMessage(
                    if (existingId == null) "تم إضافة الملحق بنجاح" else "تم تحديث الملحق بنجاح",
                    isError = false
                )
                onComplete()
            }.onFailure { err ->
                showAdminMessage(err.message ?: "تعذر حفظ الملحق", isError = true)
            }
        }
    }

    fun addSubcategory(categoryId: String, name: String) {
        viewModelScope.launch {
            val result = repository.addSubcategory(categoryId, name)
            result.onSuccess {
                showAdminMessage("تمت إضافة القسم الفرعي", isError = false)
            }.onFailure { err ->
                showAdminMessage(err.message ?: "تعذر إضافة القسم الفرعي", isError = true)
            }
        }
    }

    fun deleteSubcategory(id: Int) {
        viewModelScope.launch {
            repository.deleteSubcategory(id)
            showAdminMessage("تم حذف القسم الفرعي", isError = false)
        }
    }

    fun syncCatalog(url: String) {
        if (_adminState.value.isSyncing) return
        viewModelScope.launch {
            _adminState.update { it.copy(isSyncing = true, message = null, isError = false) }
            val result = repository.syncFromRemoteUrl(url)
            result.onSuccess { count ->
                _adminState.update {
                    it.copy(
                        isSyncing = false,
                        message = "تمت المزامنة بنجاح وتحديث $count ملحق",
                        isError = false
                    )
                }
            }.onFailure { err ->
                _adminState.update {
                    it.copy(
                        isSyncing = false,
                        message = "تعذرت المزامنة: ${err.localizedMessage ?: "تحقق من الرابط والاتصال"}",
                        isError = true
                    )
                }
            }
        }
    }

    fun saveSyncUrl(url: String) {
        viewModelScope.launch {
            repository.setSyncApiUrl(url)
            showAdminMessage("تم حفظ رابط API للمزامنة", isError = false)
        }
    }

    fun exportJson() {
        viewModelScope.launch {
            val json = repository.exportCatalogJson()
            _adminState.update { it.copy(exportedJson = json) }
        }
    }

    fun clearExportedJson() {
        _adminState.update { it.copy(exportedJson = null) }
    }

    fun clearAdminMessage() {
        _adminState.update { it.copy(message = null, isError = false) }
    }

    private fun showAdminMessage(msg: String, isError: Boolean) {
        _adminState.update { it.copy(message = msg, isError = isError) }
    }
}
