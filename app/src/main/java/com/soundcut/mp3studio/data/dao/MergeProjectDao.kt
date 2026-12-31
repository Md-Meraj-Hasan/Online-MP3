package com.soundcut.mp3studio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundcut.mp3studio.data.entity.MergeProject
import kotlinx.coroutines.flow.Flow

@Dao
interface MergeProjectDao {
    @Query("SELECT * FROM merge_projects")
    fun observeAll(): Flow<List<MergeProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MergeProject)

    @Delete
    suspend fun delete(item: MergeProject)
}
