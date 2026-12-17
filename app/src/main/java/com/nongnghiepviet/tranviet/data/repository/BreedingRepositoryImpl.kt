package com.nongnghiepviet.tranviet.data.repository

import com.nongnghiepviet.tranviet.data.local.dao.BreedingBatchDao
import com.nongnghiepviet.tranviet.data.local.dao.BreedingLogDao
import com.nongnghiepviet.tranviet.data.local.entity.BreedingBatchEntity
import com.nongnghiepviet.tranviet.data.local.entity.BreedingLogEntity
import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.BreedingLogModel
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BreedingRepositoryImpl @Inject constructor(
    private val batchDao: BreedingBatchDao,
    private val logDao: BreedingLogDao
) : BreedingRepository {

    override fun getAll(): Flow<List<BreedingBatchModel>> =
        batchDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<BreedingBatchModel?> =
        batchDao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): Result<BreedingBatchModel?> = runCatching {
        batchDao.getById(id)?.toDomain()
    }

    override fun search(query: String): Flow<List<BreedingBatchModel>> =
        batchDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun filterByStatus(status: String): Flow<List<BreedingBatchModel>> =
        batchDao.filterByStatus(status).map { list -> list.map { it.toDomain() } }

    override fun getCount(): Flow<Int> = batchDao.getCount()

    override suspend fun save(model: BreedingBatchModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        batchDao.insert(
            model.toEntity().copy(
                updatedAt = now,
                createdAt = if (model.id == 0L) now else model.createdAt
            )
        )
    }

    override suspend fun archive(id: Long): Result<Unit> = runCatching {
        batchDao.archive(id)
    }

    override suspend fun unarchive(id: Long): Result<Unit> = runCatching {
        batchDao.unarchive(id)
    }

    override fun getLogsByBatch(batchId: Long): Flow<List<BreedingLogModel>> =
        logDao.getByBatchId(batchId).map { list -> list.map { it.toDomain() } }

    override suspend fun addLog(log: BreedingLogModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        logDao.insert(log.toEntity().copy(createdAt = now, updatedAt = now))
    }

    override suspend fun deleteLog(log: BreedingLogModel): Result<Unit> = runCatching {
        logDao.delete(log.toEntity())
    }
}

fun BreedingBatchEntity.toDomain() = BreedingBatchModel(
    id = id,
    batchCode = batchCode,
    malePythonName = malePythonName,
    femalePythonName = femalePythonName,
    genus = genus,
    matingDate = matingDate,
    layDate = layDate,
    expectedHatchDate = expectedHatchDate,
    totalEggs = totalEggs,
    fertileEggs = fertileEggs,
    hatchedCount = hatchedCount,
    incubationTempC = incubationTempC,
    status = status,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BreedingBatchModel.toEntity() = BreedingBatchEntity(
    id = id,
    batchCode = batchCode,
    malePythonName = malePythonName,
    femalePythonName = femalePythonName,
    genus = genus,
    matingDate = matingDate,
    layDate = layDate,
    expectedHatchDate = expectedHatchDate,
    totalEggs = totalEggs,
    fertileEggs = fertileEggs,
    hatchedCount = hatchedCount,
    incubationTempC = incubationTempC,
    status = status,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BreedingLogEntity.toDomain() = BreedingLogModel(
    id = id,
    batchId = batchId,
    eventType = eventType,
    eventDate = eventDate,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BreedingLogModel.toEntity() = BreedingLogEntity(
    id = id,
    batchId = batchId,
    eventType = eventType,
    eventDate = eventDate,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

