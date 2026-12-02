package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StampDao {
    @Query("SELECT * FROM stamps ORDER BY timestamp DESC")
    fun getAllStamps(): Flow<List<StampEntity>>

    @Query("SELECT * FROM stamps WHERE id = :stampId")
    suspend fun getStampById(stampId: Long): StampEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStamp(stamp: StampEntity): Long

    @Query("DELETE FROM stamps WHERE id = :stampId")
    suspend fun deleteStamp(stampId: Long)
}
