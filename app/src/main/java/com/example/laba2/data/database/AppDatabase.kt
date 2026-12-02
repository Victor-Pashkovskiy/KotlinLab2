package com.example.laba2.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.laba2.data.database.dao.PlaylistsDao
import com.example.laba2.data.database.dao.TracksDao
import com.example.laba2.data.database.entity.PlaylistEntity
import com.example.laba2.data.database.entity.PlaylistTrackEntity
import com.example.laba2.data.database.entity.TrackEntity

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tracksDao(): TracksDao
    abstract fun playlistsDao(): PlaylistsDao
}
