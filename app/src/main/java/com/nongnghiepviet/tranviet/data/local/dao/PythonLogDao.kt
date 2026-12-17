package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.PythonLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PythonLogDao {
    @Query("SELECT * FROM python_logs WHERE isArchived = 0 ORDER BY eventDate DESC")
    fun getAll(): Flow<List<PythonLogEntity>>

    @Query("SELECT * FROM python_logs WHERE pythonId = :pythonId AND isArchived = 0 ORDER BY eventDate DESC")
    fun getByPythonId(pythonId: Long): Flow<List<PythonLogEntity>>

    @Query("SELECT * FROM python_logs WHERE id = :id")
    suspend fun getById(id: Long): PythonLogEntity?

    @Query("SELECT * FROM python_logs WHERE isArchived = 0 AND (preyDescription LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR logType LIKE '%' || :query || '%')")
    fun search(query: String): Flow<List<PythonLogEntity>>

    @Query("SELECT * FROM python_logs WHERE logType = :status AND isArchived = 0 ORDER BY eventDate DESC")
    fun filterByStatus(status: String): Flow<List<PythonLogEntity>>

    @Query("SELECT COUNT(*) FROM python_logs WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PythonLogEntity): Long

    @Update
    suspend fun update(entity: PythonLogEntity)

    @Delete
    suspend fun delete(entity: PythonLogEntity)

    @Query("UPDATE python_logs SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT * FROM python_logs")
    suspend fun getAllSnapshot(): List<PythonLogEntity>

    @Query("DELETE FROM python_logs")
    suspend fun deleteAll()
}

