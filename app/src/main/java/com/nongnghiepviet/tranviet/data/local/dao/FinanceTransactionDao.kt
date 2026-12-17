package com.nongnghiepviet.tranviet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nongnghiepviet.tranviet.data.local.entity.FinanceTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceTransactionDao {
    @Query("SELECT * FROM finance_transactions WHERE isArchived = 0 ORDER BY transactionDate DESC")
    fun getAll(): Flow<List<FinanceTransactionEntity>>

    @Query("SELECT * FROM finance_transactions WHERE id = :id")
    suspend fun getById(id: Long): FinanceTransactionEntity?

    @Query("SELECT * FROM finance_transactions WHERE isArchived = 0 AND (title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') ORDER BY transactionDate DESC")
    fun search(query: String): Flow<List<FinanceTransactionEntity>>

    @Query("SELECT * FROM finance_transactions WHERE type = :status AND isArchived = 0 ORDER BY transactionDate DESC")
    fun filterByStatus(status: String): Flow<List<FinanceTransactionEntity>>

    @Query("SELECT COUNT(*) FROM finance_transactions WHERE isArchived = 0")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FinanceTransactionEntity): Long

    @Update
    suspend fun update(entity: FinanceTransactionEntity)

    @Delete
    suspend fun delete(entity: FinanceTransactionEntity)

    @Query("UPDATE finance_transactions SET isArchived = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun archive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE finance_transactions SET isArchived = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unarchive(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM finance_transactions")
    suspend fun getAllSnapshot(): List<FinanceTransactionEntity>

    @Query("DELETE FROM finance_transactions")
    suspend fun deleteAll()
}

