package com.example.memody.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PinEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pinDao(): PinDao
}
