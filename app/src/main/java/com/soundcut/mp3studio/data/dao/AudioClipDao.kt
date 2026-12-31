package com.soundcut.mp3studio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundcut.mp3studio.data.entity.AudioClip
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioClipDao {
    @Query("SELECT * FROM audio_clips")
    fun observeAll(): Flow<List<AudioClip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AudioClip)

    @Delete
    suspend fun delete(item: AudioClip)
}
