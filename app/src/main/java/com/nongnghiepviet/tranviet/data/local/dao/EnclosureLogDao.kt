package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnclosureLogDao {
    @Query("SELECT * FROM enclosure_logs WHERE isArchived = 0 ORDER BY eventDate DESC")
    fun getAll(): Flow<List<EnclosureLogEntity>>

    @Query("SELECT * FROM enclosure_logs WHERE enclosureId = :enclosureId AND isArchived = 0 ORDER BY eventDate DESC")
    fun getByEnclosureId(enclosureId: Long): Flow<List<EnclosureLogEntity>>

    @Query("SELECT * FROM enclosure_logs WHERE id = :id")
    suspend fun getById(id: Long): EnclosureLogEntity?

    @Query("SELECT * FROM enclosure_logs WHERE isArchived = 0 AND (actionType LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%')")
    fun search(query: String): Flow<List<EnclosureLogEntity>>

    @Query("SELECT * FROM enclosure_logs WHERE actionType = :status AND isArchived = 0 ORDER BY eventDate DESC")
    fun filterByStatus(status: String): Flow<List<EnclosureLogEntity>>

    @Query("SELECT COUNT(*) FROM enclosure_logs WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EnclosureLogEntity): Long

    @Update
    suspend fun update(entity: EnclosureLogEntity)

    @Delete
    suspend fun delete(entity: EnclosureLogEntity)

    @Query("UPDATE enclosure_logs SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT * FROM enclosure_logs")
    suspend fun getAllSnapshot(): List<EnclosureLogEntity>

    @Query("DELETE FROM enclosure_logs")
    suspend fun deleteAll()
}

