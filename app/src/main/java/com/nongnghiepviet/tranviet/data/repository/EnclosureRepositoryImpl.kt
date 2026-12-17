package com.nongnghiepviet.tranviet.data.repository

import com.nongnghiepviet.tranviet.data.local.dao.EnclosureDao
import com.nongnghiepviet.tranviet.data.local.dao.EnclosureLogDao
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureEntity
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureLogEntity
import com.nongnghiepviet.tranviet.domain.model.EnclosureLogModel
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class EnclosureRepositoryImpl @Inject constructor(
    private val enclosureDao: EnclosureDao,
    private val enclosureLogDao: EnclosureLogDao
) : EnclosureRepository {

    override fun getAll(): Flow<List<EnclosureModel>> =
        enclosureDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<EnclosureModel?> =
        enclosureDao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): Result<EnclosureModel?> = runCatching {
        enclosureDao.getById(id)?.toDomain()
    }

    override fun search(query: String): Flow<List<EnclosureModel>> =
        enclosureDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun filterByStatus(status: String): Flow<List<EnclosureModel>> =
        enclosureDao.filterByStatus(status).map { list -> list.map { it.toDomain() } }

    override fun getCount(): Flow<Int> = enclosureDao.getCount()

    override suspend fun save(model: EnclosureModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        enclosureDao.insert(
            model.toEntity().copy(
                updatedAt = now,
                createdAt = if (model.id == 0L) now else model.createdAt
            )
        )
    }

    override suspend fun archive(id: Long): Result<Unit> = runCatching {
        enclosureDao.archive(id)
    }

    override suspend fun unarchive(id: Long): Result<Unit> = runCatching {
        enclosureDao.unarchive(id)
    }

    override fun getLogsByEnclosure(enclosureId: Long): Flow<List<EnclosureLogModel>> =
        enclosureLogDao.getByEnclosureId(enclosureId).map { list -> list.map { it.toDomain() } }

    override suspend fun addLog(log: EnclosureLogModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        val id = enclosureLogDao.insert(log.toEntity().copy(createdAt = now, updatedAt = now))
        val enc = enclosureDao.getById(log.enclosureId)
        if (enc != null) {
            enclosureDao.update(
                enc.copy(
                    temperatureC = log.temperatureC ?: enc.temperatureC,
                    humidityPercent = log.humidityPercent ?: enc.humidityPercent,
                    safetyVerified = if (log.actionType == "Kiểm tra chốt khóa") true else enc.safetyVerified,
                    updatedAt = now
                )
            )
        }
        id
    }

    override suspend fun deleteLog(log: EnclosureLogModel): Result<Unit> = runCatching {
        enclosureLogDao.delete(log.toEntity())
    }
}

fun EnclosureEntity.toDomain() = EnclosureModel(
    id = id,
    code = code,
    name = name,
    sizeDescription = sizeDescription,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    lockType = lockType,
    safetyVerified = safetyVerified,
    status = status,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun EnclosureModel.toEntity() = EnclosureEntity(
    id = id,
    code = code,
    name = name,
    sizeDescription = sizeDescription,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    lockType = lockType,
    safetyVerified = safetyVerified,
    status = status,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun EnclosureLogEntity.toDomain() = EnclosureLogModel(
    id = id,
    enclosureId = enclosureId,
    actionType = actionType,
    eventDate = eventDate,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun EnclosureLogModel.toEntity() = EnclosureLogEntity(
    id = id,
    enclosureId = enclosureId,
    actionType = actionType,
    eventDate = eventDate,
    temperatureC = temperatureC,
    humidityPercent = humidityPercent,
    notes = notes,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

