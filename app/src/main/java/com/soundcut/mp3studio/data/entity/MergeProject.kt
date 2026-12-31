package com.soundcut.mp3studio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "merge_projects")
data class MergeProject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectName: String,
    val trackCount: Int,
    val crossfadeSec: Int,
    val totalDurationMs: Long,
    val outputFormat: String,
    val outputPath: String? = null,
    val status: String,
    val updatedAt: Long
)
