package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.SupplyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplyDao {
    @Query("SELECT * FROM supplies WHERE isArchived = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<SupplyEntity>>

    @Query("SELECT * FROM supplies WHERE id = :id")
    suspend fun getById(id: Long): SupplyEntity?

    @Query("SELECT * FROM supplies WHERE isArchived = 0 AND (name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%') ORDER BY name ASC")
    fun search(query: String): Flow<List<SupplyEntity>>

    @Query("SELECT * FROM supplies WHERE category = :status AND isArchived = 0 ORDER BY name ASC")
    fun filterByStatus(status: String): Flow<List<SupplyEntity>>

    @Query("SELECT COUNT(*) FROM supplies WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM supplies WHERE isArchived = 0 AND quantity < minThreshold")
    fun getLowStockCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SupplyEntity): Long

    @Update
    suspend fun update(entity: SupplyEntity)

    @Delete
    suspend fun delete(entity: SupplyEntity)

    @Query("UPDATE supplies SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE supplies SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM supplies")
    suspend fun getAllSnapshot(): List<SupplyEntity>

    @Query("DELETE FROM supplies")
    suspend fun deleteAll()
}

