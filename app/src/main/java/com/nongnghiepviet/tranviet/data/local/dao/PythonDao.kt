package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.PythonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PythonDao {
    @Query("SELECT * FROM pythons WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<PythonEntity>>

    @Query("SELECT * FROM pythons WHERE id = :id")
    suspend fun getById(id: Long): PythonEntity?

    @Query("SELECT * FROM pythons WHERE id = :id")
    fun observeById(id: Long): Flow<PythonEntity?>

    @Query("SELECT * FROM pythons WHERE isArchived = 0 AND (name LIKE '%' || :query || '%' OR code LIKE '%' || :query || '%' OR species LIKE '%' || :query || '%' OR genus LIKE '%' || :query || '%') ORDER BY name ASC")
    fun search(query: String): Flow<List<PythonEntity>>

    @Query("SELECT * FROM pythons WHERE status = :status AND isArchived = 0 ORDER BY updatedAt DESC")
    fun filterByStatus(status: String): Flow<List<PythonEntity>>

    @Query("SELECT * FROM pythons WHERE enclosureId = :enclosureId AND isArchived = 0 ORDER BY name ASC")
    fun getByEnclosure(enclosureId: Long): Flow<List<PythonEntity>>

    @Query("SELECT COUNT(*) FROM pythons WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PythonEntity): Long

    @Update
    suspend fun update(entity: PythonEntity)

    @Delete
    suspend fun delete(entity: PythonEntity)

    @Query("UPDATE pythons SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE pythons SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM pythons")
    suspend fun getAllSnapshot(): List<PythonEntity>

    @Query("DELETE FROM pythons")
    suspend fun deleteAll()
}

