package com.soundcut.mp3studio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.soundcut.mp3studio.data.entity.AudioClip
import com.soundcut.mp3studio.data.entity.MergeProject
import com.soundcut.mp3studio.data.entity.ExportHistory
import com.soundcut.mp3studio.data.dao.AudioClipDao
import com.soundcut.mp3studio.data.dao.MergeProjectDao
import com.soundcut.mp3studio.data.dao.ExportHistoryDao

@Database(
    entities = [AudioClip::class, MergeProject::class, ExportHistory::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun audioClipDao(): AudioClipDao
    abstract fun mergeProjectDao(): MergeProjectDao
    abstract fun exportHistoryDao(): ExportHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nice_app_factory.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
