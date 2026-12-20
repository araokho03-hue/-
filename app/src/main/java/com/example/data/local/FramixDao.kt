package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FramixDao {

    @Query("SELECT * FROM assets ORDER BY createdAt DESC")
    fun observeAllAssets(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE isVisible = 1 ORDER BY createdAt DESC")
    fun observeVisibleAssets(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE id = :id LIMIT 1")
    fun observeAssetById(id: String): Flow<AssetEntity?>

    @Query("SELECT COUNT(*) FROM assets")
    suspend fun getAssetCount(): Int

    @Query("SELECT * FROM assets")
    suspend fun getAllAssetsOnce(): List<AssetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<AssetEntity>)

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Query("DELETE FROM assets WHERE id = :id")
    suspend fun deleteAssetById(id: String)

    @Query("UPDATE assets SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: String)

    @Query("UPDATE assets SET downloadsCount = downloadsCount + 1 WHERE id = :id")
    suspend fun incrementDownloads(id: String)

    @Query("UPDATE assets SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE assets SET isVisible = :visible WHERE id = :id")
    suspend fun setVisible(id: String, visible: Boolean)

    @Query("UPDATE assets SET isFeatured = :featured WHERE id = :id")
    suspend fun setFeatured(id: String, featured: Boolean)

    @Query("SELECT * FROM subcategories ORDER BY createdAt ASC")
    fun observeAllSubcategories(): Flow<List<SubcategoryEntity>>

    @Query("SELECT * FROM subcategories")
    suspend fun getAllSubcategoriesOnce(): List<SubcategoryEntity>

    @Query("SELECT COUNT(*) FROM subcategories")
    suspend fun getSubcategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategory(subcategory: SubcategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategories(subcategories: List<SubcategoryEntity>)

    @Query("DELETE FROM subcategories WHERE id = :id")
    suspend fun deleteSubcategoryById(id: Int)
}
