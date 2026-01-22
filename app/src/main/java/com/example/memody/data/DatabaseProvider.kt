package com.example.memody.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile private var INSTANCE: AppDatabase? = null

    fun get(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "memody.db"
            ).build()
            INSTANCE = db
            db
        }
    }
}
