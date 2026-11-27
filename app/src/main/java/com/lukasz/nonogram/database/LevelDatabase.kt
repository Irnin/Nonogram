package com.lukasz.nonogram.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LevelEntity::class],
    version = 1
)
abstract class LevelDatabase : RoomDatabase() {
    abstract val dao: LevelDao
}