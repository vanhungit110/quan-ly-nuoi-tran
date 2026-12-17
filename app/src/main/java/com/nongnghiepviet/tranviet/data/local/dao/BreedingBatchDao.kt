package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.BreedingBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedingBatchDao {
    @Query("SELECT * FROM breeding_batches WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<BreedingBatchEntity>>

    @Query("SELECT * FROM breeding_batches WHERE id = :id")
    suspend fun getById(id: Long): BreedingBatchEntity?

    @Query("SELECT * FROM breeding_batches WHERE id = :id")
    fun observeById(id: Long): Flow<BreedingBatchEntity?>

    @Query("SELECT * FROM breeding_batches WHERE isArchived = 0 AND (batchCode LIKE '%' || :query || '%' OR malePythonName LIKE '%' || :query || '%' OR femalePythonName LIKE '%' || :query || '%' OR genus LIKE '%' || :query || '%')")
    fun search(query: String): Flow<List<BreedingBatchEntity>>

    @Query("SELECT * FROM breeding_batches WHERE status = :status AND isArchived = 0 ORDER BY updatedAt DESC")
    fun filterByStatus(status: String): Flow<List<BreedingBatchEntity>>

    @Query("SELECT COUNT(*) FROM breeding_batches WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BreedingBatchEntity): Long

    @Update
    suspend fun update(entity: BreedingBatchEntity)

    @Delete
    suspend fun delete(entity: BreedingBatchEntity)

    @Query("UPDATE breeding_batches SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE breeding_batches SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM breeding_batches")
    suspend fun getAllSnapshot(): List<BreedingBatchEntity>

    @Query("DELETE FROM breeding_batches")
    suspend fun deleteAll()
}

