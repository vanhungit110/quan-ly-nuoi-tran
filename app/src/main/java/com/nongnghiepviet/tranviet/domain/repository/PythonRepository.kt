package com.nongnghiepviet.tranviet.domain.repository

import com.nongnghiepviet.tranviet.domain.model.PythonLogModel
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import kotlinx.coroutines.flow.Flow

interface PythonRepository {
    fun getAll(): Flow<List<PythonModel>>
    fun observeById(id: Long): Flow<PythonModel?>
    suspend fun getById(id: Long): Result<PythonModel?>
    fun search(query: String): Flow<List<PythonModel>>
    fun filterByStatus(status: String): Flow<List<PythonModel>>
    fun getByEnclosure(enclosureId: Long): Flow<List<PythonModel>>
    fun getCount(): Flow<Int>
    suspend fun save(model: PythonModel): Result<Long>
    suspend fun archive(id: Long): Result<Unit>
    suspend fun unarchive(id: Long): Result<Unit>
    suspend fun deletePermanently(model: PythonModel): Result<Unit>

    fun getAllLogs(): Flow<List<PythonLogModel>>
    fun getLogsByPython(pythonId: Long): Flow<List<PythonLogModel>>
    suspend fun addLog(log: PythonLogModel): Result<Long>
    suspend fun deleteLog(log: PythonLogModel): Result<Unit>
}

