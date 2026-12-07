package com.example.data.repository

import com.example.data.local.SermonDao
import com.example.data.model.SermonEntity
import kotlinx.coroutines.flow.Flow

class SermonRepository(private val sermonDao: SermonDao) {

    val allSermons: Flow<List<SermonEntity>> = sermonDao.getAllSermons()

    fun getSermonById(id: Long): Flow<SermonEntity?> = sermonDao.getSermonById(id)

    suspend fun getSermonByIdOnce(id: Long): SermonEntity? = sermonDao.getSermonByIdOnce(id)

    suspend fun getLatestSermon(): SermonEntity? = sermonDao.getLatestSermon()

    suspend fun getSermonCount(): Int = sermonDao.getSermonCount()

    suspend fun saveSermon(sermon: SermonEntity): Long = sermonDao.insertSermon(sermon)

    suspend fun deleteSermon(sermon: SermonEntity) = sermonDao.deleteSermon(sermon)

    suspend fun deleteSermonById(id: Long) = sermonDao.deleteSermonById(id)
}
