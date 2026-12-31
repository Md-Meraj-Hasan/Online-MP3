package com.soundcut.mp3studio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_clips")
data class AudioClip(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val bitrateKbps: Int,
    val fileSizeKb: Long,
    val clipType: String,
    val createdAt: Long
)
