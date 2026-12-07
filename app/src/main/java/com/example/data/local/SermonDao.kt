package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SermonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SermonDao {
    @Query("SELECT * FROM sermons ORDER BY updatedAt DESC")
    fun getAllSermons(): Flow<List<SermonEntity>>

    @Query("SELECT * FROM sermons ORDER BY updatedAt DESC")
    suspend fun getAllSermonsOnce(): List<SermonEntity>

    @Query("SELECT * FROM sermons WHERE id = :id LIMIT 1")
    fun getSermonById(id: Long): Flow<SermonEntity?>

    @Query("SELECT * FROM sermons WHERE id = :id LIMIT 1")
    suspend fun getSermonByIdOnce(id: Long): SermonEntity?

    @Query("SELECT * FROM sermons ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestSermon(): SermonEntity?

    @Query("SELECT COUNT(*) FROM sermons")
    suspend fun getSermonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSermon(sermon: SermonEntity): Long

    @Update
    suspend fun updateSermon(sermon: SermonEntity)

    @Delete
    suspend fun deleteSermon(sermon: SermonEntity)

    @Query("DELETE FROM sermons WHERE id = :id")
    suspend fun deleteSermonById(id: Long)
}
