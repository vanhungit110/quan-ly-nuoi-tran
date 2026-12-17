package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnclosureDao {
    @Query("SELECT * FROM enclosures WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<EnclosureEntity>>

    @Query("SELECT * FROM enclosures WHERE id = :id")
    suspend fun getById(id: Long): EnclosureEntity?

    @Query("SELECT * FROM enclosures WHERE id = :id")
    fun observeById(id: Long): Flow<EnclosureEntity?>

    @Query("SELECT * FROM enclosures WHERE isArchived = 0 AND (name LIKE '%' || :query || '%' OR code LIKE '%' || :query || '%') ORDER BY name ASC")
    fun search(query: String): Flow<List<EnclosureEntity>>

    @Query("SELECT * FROM enclosures WHERE status = :status AND isArchived = 0 ORDER BY updatedAt DESC")
    fun filterByStatus(status: String): Flow<List<EnclosureEntity>>

    @Query("SELECT COUNT(*) FROM enclosures WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EnclosureEntity): Long

    @Update
    suspend fun update(entity: EnclosureEntity)

    @Delete
    suspend fun delete(entity: EnclosureEntity)

    @Query("UPDATE enclosures SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE enclosures SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM enclosures")
    suspend fun getAllSnapshot(): List<EnclosureEntity>

    @Query("DELETE FROM enclosures")
    suspend fun deleteAll()
}

