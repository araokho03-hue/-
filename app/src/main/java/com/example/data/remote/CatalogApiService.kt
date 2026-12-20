package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteCatalogResponse(
    val version: Int = 1,
    val subcategories: List<RemoteSubcategory> = emptyList(),
    val assets: List<RemoteAsset> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RemoteSubcategory(
    val categoryId: String,
    val name: String
)

@JsonClass(generateAdapter = true)
data class RemoteAsset(
    val id: String,
    val title: String,
    val description: String = "",
    val categoryId: String,
    val subcategoryName: String = "",
    val thumbnailUri: String = "",
    val downloadUrl: String = "",
    val fileFormat: String = "XML",
    val fileSize: String = "2.0 MB",
    val compatibility: String = "Android",
    val isFeatured: Boolean = false,
    val isVisible: Boolean = true,
    val viewsCount: Int = 0,
    val downloadsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

interface CatalogApiService {
    @GET
    suspend fun fetchCatalog(@Url fullUrl: String): RemoteCatalogResponse

    companion object {
        val moshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        fun create(): CatalogApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://example.com/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(CatalogApiService::class.java)
        }
    }
}
