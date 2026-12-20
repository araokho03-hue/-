package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AssetEntity::class, SubcategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FramixDatabase : RoomDatabase() {
    abstract fun framixDao(): FramixDao

    companion object {
        @Volatile
        private var INSTANCE: FramixDatabase? = null

        fun getInstance(context: Context): FramixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FramixDatabase::class.java,
                    "framix_studio.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
