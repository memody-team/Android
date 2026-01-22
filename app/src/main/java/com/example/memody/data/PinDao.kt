package com.example.memody.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PinDao {

    @Query("SELECT * FROM pins ORDER BY createdAt DESC")
    fun observeAllPins(): Flow<List<PinEntity>>

    @Query("SELECT * FROM pins WHERE id = :pinId LIMIT 1")
    suspend fun getPin(pinId: Long): PinEntity?

    @Query("SELECT * FROM pins")
    suspend fun getAllPinsOnce(): List<PinEntity>

    @Query("DELETE FROM pins WHERE id = :pinId")
    suspend fun deleteById(pinId: Long)

    @Insert
    suspend fun insert(pin: PinEntity): Long

    @Update
    suspend fun update(pin: PinEntity)
}
