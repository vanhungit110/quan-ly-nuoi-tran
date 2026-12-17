package com.nongnghiepviet.tranviet.domain.repository

import com.nongnghiepviet.tranviet.domain.model.EnclosureLogModel
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import kotlinx.coroutines.flow.Flow

interface EnclosureRepository {
    fun getAll(): Flow<List<EnclosureModel>>
    fun observeById(id: Long): Flow<EnclosureModel?>
    suspend fun getById(id: Long): Result<EnclosureModel?>
    fun search(query: String): Flow<List<EnclosureModel>>
    fun filterByStatus(status: String): Flow<List<EnclosureModel>>
    fun getCount(): Flow<Int>
    suspend fun save(model: EnclosureModel): Result<Long>
    suspend fun archive(id: Long): Result<Unit>
    suspend fun unarchive(id: Long): Result<Unit>

    fun getLogsByEnclosure(enclosureId: Long): Flow<List<EnclosureLogModel>>
    suspend fun addLog(log: EnclosureLogModel): Result<Long>
    suspend fun deleteLog(log: EnclosureLogModel): Result<Unit>
}

