package com.nongnghiepviet.tranviet.data.repository

import com.nongnghiepviet.tranviet.data.local.dao.PythonDao
import com.nongnghiepviet.tranviet.data.local.dao.PythonLogDao
import com.nongnghiepviet.tranviet.data.local.entity.PythonEntity
import com.nongnghiepviet.tranviet.data.local.entity.PythonLogEntity
import com.nongnghiepviet.tranviet.domain.model.PythonLogModel
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PythonRepositoryImpl @Inject constructor(
    private val pythonDao: PythonDao,
    private val pythonLogDao: PythonLogDao
) : PythonRepository {

    override fun getAll(): Flow<List<PythonModel>> =
        pythonDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<PythonModel?> =
        pythonDao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): Result<PythonModel?> = runCatching {
        pythonDao.getById(id)?.toDomain()
    }

    override fun search(query: String): Flow<List<PythonModel>> =
        pythonDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun filterByStatus(status: String): Flow<List<PythonModel>> =
        pythonDao.filterByStatus(status).map { list -> list.map { it.toDomain() } }

    override fun getByEnclosure(enclosureId: Long): Flow<List<PythonModel>> =
        pythonDao.getByEnclosure(enclosureId).map { list -> list.map { it.toDomain() } }

    override fun getCount(): Flow<Int> = pythonDao.getCount()

    override suspend fun save(model: PythonModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        val entity = model.toEntity().copy(
            updatedAt = now,
            createdAt = if (model.id == 0L) now else model.createdAt
        )
        pythonDao.insert(entity)
    }

    override suspend fun archive(id: Long): Result<Unit> = runCatching {
        pythonDao.archive(id)
    }

    override suspend fun unarchive(id: Long): Result<Unit> = runCatching {
        pythonDao.unarchive(id)
    }

    override suspend fun deletePermanently(model: PythonModel): Result<Unit> = runCatching {
        pythonDao.delete(model.toEntity())
    }

    override fun getAllLogs(): Flow<List<PythonLogModel>> =
        pythonLogDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getLogsByPython(pythonId: Long): Flow<List<PythonLogModel>> =
        pythonLogDao.getByPythonId(pythonId).map { list -> list.map { it.toDomain() } }

    override suspend fun addLog(log: PythonLogModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        val insertedId = pythonLogDao.insert(
            log.toEntity().copy(createdAt = now, updatedAt = now)
        )
        // Sync latest weight/length/fed/shed timestamp back to python record
        val existing = pythonDao.getById(log.pythonId)
        if (existing != null) {
            val updated = existing.copy(
                currentWeightKg = log.weightKg ?: existing.currentWeightKg,
                lengthMeters = log.lengthMeters ?: existing.lengthMeters,
                lastFedAt = if (log.logType == "Cho ăn") log.eventDate else existing.lastFedAt,
                lastShedAt = if (log.logType == "Lột xác") log.eventDate else existing.lastShedAt,
                updatedAt = now
            )
            pythonDao.update(updated)
        }
        insertedId
    }

    override suspend fun deleteLog(log: PythonLogModel): Result<Unit> = runCatching {
        pythonLogDao.delete(log.toEntity())
    }
}

fun PythonEntity.toDomain() = PythonModel(
    id = id,
    code = code,
    name = name,
    genus = genus,
    species = species,
    gender = gender,
    birthDate = birthDate,
    initialWeightKg = initialWeightKg,
    currentWeightKg = currentWeightKg,
    lengthMeters = lengthMeters,
    enclosureId = enclosureId,
    status = status,
    lastFedAt = lastFedAt,
    lastShedAt = lastShedAt,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PythonModel.toEntity() = PythonEntity(
    id = id,
    code = code,
    name = name,
    genus = genus,
    species = species,
    gender = gender,
    birthDate = birthDate,
    initialWeightKg = initialWeightKg,
    currentWeightKg = currentWeightKg,
    lengthMeters = lengthMeters,
    enclosureId = enclosureId,
    status = status,
    lastFedAt = lastFedAt,
    lastShedAt = lastShedAt,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PythonLogEntity.toDomain() = PythonLogModel(
    id = id,
    pythonId = pythonId,
    logType = logType,
    eventDate = eventDate,
    weightKg = weightKg,
    lengthMeters = lengthMeters,
    preyDescription = preyDescription,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PythonLogModel.toEntity() = PythonLogEntity(
    id = id,
    pythonId = pythonId,
    logType = logType,
    eventDate = eventDate,
    weightKg = weightKg,
    lengthMeters = lengthMeters,
    preyDescription = preyDescription,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

