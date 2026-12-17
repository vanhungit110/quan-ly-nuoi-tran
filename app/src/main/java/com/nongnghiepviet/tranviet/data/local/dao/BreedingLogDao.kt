package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.BreedingLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedingLogDao {
    @Query("SELECT * FROM breeding_logs WHERE isArchived = 0 ORDER BY eventDate DESC")
    fun getAll(): Flow<List<BreedingLogEntity>>

    @Query("SELECT * FROM breeding_logs WHERE batchId = :batchId AND isArchived = 0 ORDER BY eventDate DESC")
    fun getByBatchId(batchId: Long): Flow<List<BreedingLogEntity>>

    @Query("SELECT * FROM breeding_logs WHERE id = :id")
    suspend fun getById(id: Long): BreedingLogEntity?

    @Query("SELECT * FROM breeding_logs WHERE isArchived = 0 AND (eventType LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%')")
    fun search(query: String): Flow<List<BreedingLogEntity>>

    @Query("SELECT * FROM breeding_logs WHERE eventType = :status AND isArchived = 0 ORDER BY eventDate DESC")
    fun filterByStatus(status: String): Flow<List<BreedingLogEntity>>

    @Query("SELECT COUNT(*) FROM breeding_logs WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BreedingLogEntity): Long

    @Update
    suspend fun update(entity: BreedingLogEntity)

    @Delete
    suspend fun delete(entity: BreedingLogEntity)

    @Query("UPDATE breeding_logs SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT * FROM breeding_logs")
    suspend fun getAllSnapshot(): List<BreedingLogEntity>

    @Query("DELETE FROM breeding_logs")
    suspend fun deleteAll()
}

