package com.nongnghiepviet.tranviet.domain.repository

import com.nongnghiepviet.tranviet.domain.model.CareScheduleModel
import com.nongnghiepviet.tranviet.domain.model.FinanceTransactionModel
import com.nongnghiepviet.tranviet.domain.model.SupplyModel
import com.nongnghiepviet.tranviet.domain.model.SupplyTransactionModel
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    fun getAll(): Flow<List<SupplyModel>>
    fun search(query: String): Flow<List<SupplyModel>>
    fun getLowStockCount(): Flow<Int>
    suspend fun saveSupply(model: SupplyModel): Result<Long>
    suspend fun archiveSupply(id: Long): Result<Unit>
    suspend fun unarchiveSupply(id: Long): Result<Unit>
    fun getAllTransactions(): Flow<List<SupplyTransactionModel>>
    fun getTransactionsBySupply(supplyId: Long): Flow<List<SupplyTransactionModel>>
    suspend fun recordStockTransaction(
        supplyId: Long,
        type: String,
        quantity: Double,
        notes: String
    ): Result<Unit>
}

interface FinanceRepository {
    fun getAll(): Flow<List<FinanceTransactionModel>>
    fun search(query: String): Flow<List<FinanceTransactionModel>>
    suspend fun save(model: FinanceTransactionModel): Result<Long>
    suspend fun archive(id: Long): Result<Unit>
    suspend fun unarchive(id: Long): Result<Unit>
}

interface ScheduleRepository {
    fun getAll(): Flow<List<CareScheduleModel>>
    fun search(query: String): Flow<List<CareScheduleModel>>
    fun getPendingCount(): Flow<Int>
    suspend fun save(model: CareScheduleModel): Result<Long>
    suspend fun toggleCompleted(model: CareScheduleModel): Result<Unit>
    suspend fun archive(id: Long): Result<Unit>
    suspend fun unarchive(id: Long): Result<Unit>
}

interface BackupRepository {
    suspend fun exportToJson(): Result<String>
    suspend fun importFromJson(jsonText: String): Result<Unit>
    suspend fun clearAllData(): Result<Unit>
}

