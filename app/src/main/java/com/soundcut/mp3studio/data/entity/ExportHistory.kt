package com.soundcut.mp3studio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "export_history")
data class ExportHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val clipId: Long,
    val outputName: String,
    val exportFormat: String,
    val isRingtone: Boolean,
    val exportedAt: Long
)
