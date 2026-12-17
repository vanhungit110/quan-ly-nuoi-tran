package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.SupplyTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplyTransactionDao {
    @Query("SELECT * FROM supply_transactions WHERE isArchived = 0 ORDER BY transactionDate DESC")
    fun getAll(): Flow<List<SupplyTransactionEntity>>

    @Query("SELECT * FROM supply_transactions WHERE supplyId = :supplyId AND isArchived = 0 ORDER BY transactionDate DESC")
    fun getBySupplyId(supplyId: Long): Flow<List<SupplyTransactionEntity>>

    @Query("SELECT * FROM supply_transactions WHERE id = :id")
    suspend fun getById(id: Long): SupplyTransactionEntity?

    @Query("SELECT * FROM supply_transactions WHERE isArchived = 0 AND (type LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%')")
    fun search(query: String): Flow<List<SupplyTransactionEntity>>

    @Query("SELECT * FROM supply_transactions WHERE type = :status AND isArchived = 0 ORDER BY transactionDate DESC")
    fun filterByStatus(status: String): Flow<List<SupplyTransactionEntity>>

    @Query("SELECT COUNT(*) FROM supply_transactions WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SupplyTransactionEntity): Long

    @Update
    suspend fun update(entity: SupplyTransactionEntity)

    @Delete
    suspend fun delete(entity: SupplyTransactionEntity)

    @Query("UPDATE supply_transactions SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT * FROM supply_transactions")
    suspend fun getAllSnapshot(): List<SupplyTransactionEntity>

    @Query("DELETE FROM supply_transactions")
    suspend fun deleteAll()
}

