package com.example.data

import kotlinx.coroutines.flow.Flow

class StampRepository(private val stampDao: StampDao) {
    val allStamps: Flow<List<StampEntity>> = stampDao.getAllStamps()

    suspend fun getStampById(id: Long): StampEntity? = stampDao.getStampById(id)

    suspend fun saveStamp(stamp: StampEntity): Long = stampDao.insertStamp(stamp)

    suspend fun deleteStamp(id: Long) = stampDao.deleteStamp(id)
}
