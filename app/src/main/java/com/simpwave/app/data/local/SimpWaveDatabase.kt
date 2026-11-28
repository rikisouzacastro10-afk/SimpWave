package com.simpwave.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class,
        RecentlyPlayedEntity::class,
        SearchHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SimpWaveDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao

    companion object {
        fun create(context: Context): SimpWaveDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                SimpWaveDatabase::class.java,
                "simpwave.db"
            ).fallbackToDestructiveMigration().build()
        }
    }
}
