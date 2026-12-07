package com.example.cinestreamtv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cinestreamtv.data.local.entity.MyListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MyListDao {
    @Query("SELECT * FROM my_list WHERE profileId = :profileId")
    fun getMyList(profileId: Int): Flow<List<MyListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToMyList(item: MyListEntity)

    @Query("DELETE FROM my_list WHERE profileId = :profileId AND movieId = :movieId")
    suspend fun removeFromMyList(profileId: Int, movieId: Int)

    @Query("DELETE FROM my_list WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: Int)
}