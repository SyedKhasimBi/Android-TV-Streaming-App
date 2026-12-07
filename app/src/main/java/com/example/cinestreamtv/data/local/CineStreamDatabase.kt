package com.example.cinestreamtv.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.cinestreamtv.data.local.dao.MyListDao
import com.example.cinestreamtv.data.local.dao.ProfileDao
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.MyListEntity
import com.example.cinestreamtv.data.local.entity.ProfileEntity
import com.example.cinestreamtv.data.local.entity.WatchProgressEntity

@Database(
    entities = [ProfileEntity::class, MyListEntity::class, WatchProgressEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CineStreamDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun myListDao(): MyListDao
    abstract fun watchProgressDao(): WatchProgressDao

    companion object {
        @Volatile
        private var INSTANCE: CineStreamDatabase? = null

        fun getDatabase(context: Context): CineStreamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CineStreamDatabase::class.java,
                    "cinestream_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}