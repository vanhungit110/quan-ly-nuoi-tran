package com.nongnghiepviet.tranviet.domain.repository

import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.BreedingLogModel
import kotlinx.coroutines.flow.Flow

interface BreedingRepository {
    fun getAll(): Flow<List<BreedingBatchModel>>
    fun observeById(id: Long): Flow<BreedingBatchModel?>
    suspend fun getById(id: Long): Result<BreedingBatchModel?>
    fun search(query: String): Flow<List<BreedingBatchModel>>
    fun filterByStatus(status: String): Flow<List<BreedingBatchModel>>
    fun getCount(): Flow<Int>
    suspend fun save(model: BreedingBatchModel): Result<Long>
    suspend fun archive(id: Long): Result<Unit>
    suspend fun unarchive(id: Long): Result<Unit>

    fun getLogsByBatch(batchId: Long): Flow<List<BreedingLogModel>>
    suspend fun addLog(log: BreedingLogModel): Result<Long>
    suspend fun deleteLog(log: BreedingLogModel): Result<Unit>
}

