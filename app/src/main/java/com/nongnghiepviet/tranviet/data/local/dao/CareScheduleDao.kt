package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.CareScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CareScheduleDao {
    @Query("SELECT * FROM care_schedules WHERE isArchived = 0 ORDER BY isCompleted ASC, scheduledDate ASC")
    fun getAll(): Flow<List<CareScheduleEntity>>

    @Query("SELECT * FROM care_schedules WHERE id = :id")
    suspend fun getById(id: Long): CareScheduleEntity?

    @Query("SELECT * FROM care_schedules WHERE isArchived = 0 AND (title LIKE '%' || :query || '%' OR targetName LIKE '%' || :query || '%' OR taskType LIKE '%' || :query || '%') ORDER BY scheduledDate ASC")
    fun search(query: String): Flow<List<CareScheduleEntity>>

    @Query("SELECT * FROM care_schedules WHERE taskType = :status AND isArchived = 0 ORDER BY scheduledDate ASC")
    fun filterByStatus(status: String): Flow<List<CareScheduleEntity>>

    @Query("SELECT COUNT(*) FROM care_schedules WHERE isArchived = 0 AND isCompleted = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CareScheduleEntity): Long

    @Update
    suspend fun update(entity: CareScheduleEntity)

    @Delete
    suspend fun delete(entity: CareScheduleEntity)

    @Query("UPDATE care_schedules SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE care_schedules SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM care_schedules")
    suspend fun getAllSnapshot(): List<CareScheduleEntity>

    @Query("DELETE FROM care_schedules")
    suspend fun deleteAll()
}

