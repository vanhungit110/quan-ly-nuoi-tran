package com.nongnghiepviet.tranviet.data.repository

import androidx.room.withTransaction
import com.nongnghiepviet.tranviet.data.local.dao.CareScheduleDao
import com.nongnghiepviet.tranviet.data.local.dao.FinanceTransactionDao
import com.nongnghiepviet.tranviet.data.local.dao.SupplyDao
import com.nongnghiepviet.tranviet.data.local.dao.SupplyTransactionDao
import com.nongnghiepviet.tranviet.data.local.database.AppDatabase
import com.nongnghiepviet.tranviet.data.local.entity.CareScheduleEntity
import com.nongnghiepviet.tranviet.data.local.entity.FinanceTransactionEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyTransactionEntity
import com.nongnghiepviet.tranviet.domain.model.CareScheduleModel
import com.nongnghiepviet.tranviet.domain.model.FinanceTransactionModel
import com.nongnghiepviet.tranviet.domain.model.SupplyModel
import com.nongnghiepviet.tranviet.domain.model.SupplyTransactionModel
import com.nongnghiepviet.tranviet.domain.repository.FinanceRepository
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class InventoryRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val supplyDao: SupplyDao,
    private val supplyTransactionDao: SupplyTransactionDao
) : InventoryRepository {

    override fun getAll(): Flow<List<SupplyModel>> =
        supplyDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<SupplyModel>> =
        supplyDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun getLowStockCount(): Flow<Int> = supplyDao.getLowStockCount()

    override suspend fun saveSupply(model: SupplyModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        supplyDao.insert(
            model.toEntity().copy(
                updatedAt = now,
                createdAt = if (model.id == 0L) now else model.createdAt
            )
        )
    }

    override suspend fun archiveSupply(id: Long): Result<Unit> = runCatching {
        supplyDao.archive(id)
    }

    override suspend fun unarchiveSupply(id: Long): Result<Unit> = runCatching {
        supplyDao.unarchive(id)
    }

    override fun getAllTransactions(): Flow<List<SupplyTransactionModel>> =
        supplyTransactionDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getTransactionsBySupply(supplyId: Long): Flow<List<SupplyTransactionModel>> =
        supplyTransactionDao.getBySupplyId(supplyId).map { list -> list.map { it.toDomain() } }

    override suspend fun recordStockTransaction(
        supplyId: Long,
        type: String,
        quantity: Double,
        notes: String
    ): Result<Unit> = runCatching {
        require(quantity > 0.0) { "Số lượng giao dịch phải lớn hơn 0" }
        database.withTransaction {
            val supply = supplyDao.getById(supplyId)
                ?: throw IllegalStateException("Không tìm thấy vật tư")
            val newQty = if (type == "Nhập kho") {
                supply.quantity + quantity
            } else {
                if (quantity > supply.quantity) {
                    throw IllegalArgumentException("Số lượng xuất vượt quá tồn kho hiện có")
                }
                supply.quantity - quantity
            }
            val now = System.currentTimeMillis()
            supplyDao.update(supply.copy(quantity = newQty, updatedAt = now))
            supplyTransactionDao.insert(
                SupplyTransactionEntity(
                    supplyId = supplyId,
                    type = type,
                    quantity = quantity,
                    totalCost = (quantity * supply.unitPrice).toLong(),
                    transactionDate = now,
                    notes = notes,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }
}

class FinanceRepositoryImpl @Inject constructor(
    private val financeDao: FinanceTransactionDao
) : FinanceRepository {

    override fun getAll(): Flow<List<FinanceTransactionModel>> =
        financeDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<FinanceTransactionModel>> =
        financeDao.search(query).map { list -> list.map { it.toDomain() } }

    override suspend fun save(model: FinanceTransactionModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        financeDao.insert(
            model.toEntity().copy(
                updatedAt = now,
                createdAt = if (model.id == 0L) now else model.createdAt
            )
        )
    }

    override suspend fun archive(id: Long): Result<Unit> = runCatching {
        financeDao.archive(id)
    }

    override suspend fun unarchive(id: Long): Result<Unit> = runCatching {
        financeDao.unarchive(id)
    }
}

class ScheduleRepositoryImpl @Inject constructor(
    private val scheduleDao: CareScheduleDao
) : ScheduleRepository {

    override fun getAll(): Flow<List<CareScheduleModel>> =
        scheduleDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<CareScheduleModel>> =
        scheduleDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun getPendingCount(): Flow<Int> = scheduleDao.getCount()

    override suspend fun save(model: CareScheduleModel): Result<Long> = runCatching {
        val now = System.currentTimeMillis()
        scheduleDao.insert(
            model.toEntity().copy(
                updatedAt = now,
                createdAt = if (model.id == 0L) now else model.createdAt
            )
        )
    }

    override suspend fun toggleCompleted(model: CareScheduleModel): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        scheduleDao.update(
            model.toEntity().copy(isCompleted = !model.isCompleted, updatedAt = now)
        )
    }

    override suspend fun archive(id: Long): Result<Unit> = runCatching {
        scheduleDao.archive(id)
    }

    override suspend fun unarchive(id: Long): Result<Unit> = runCatching {
        scheduleDao.unarchive(id)
    }
}

fun SupplyEntity.toDomain() = SupplyModel(
    id, name, category, unit, quantity, minThreshold, unitPrice, notes, isArchived, createdAt, updatedAt
)

fun SupplyModel.toEntity() = SupplyEntity(
    id, name, category, unit, quantity, minThreshold, unitPrice, notes, isArchived, createdAt, updatedAt
)

fun SupplyTransactionEntity.toDomain() = SupplyTransactionModel(
    id, supplyId, type, quantity, totalCost, transactionDate, notes, isArchived, createdAt, updatedAt
)

fun FinanceTransactionEntity.toDomain() = FinanceTransactionModel(
    id, type, amount, category, title, transactionDate, notes, isArchived, createdAt, updatedAt
)

fun FinanceTransactionModel.toEntity() = FinanceTransactionEntity(
    id, type, amount, category, title, transactionDate, notes, isArchived, createdAt, updatedAt
)

fun CareScheduleEntity.toDomain() = CareScheduleModel(
    id, title, taskType, targetName, targetPythonId, scheduledDate, isCompleted, notes, isArchived, createdAt, updatedAt
)

fun CareScheduleModel.toEntity() = CareScheduleEntity(
    id, title, taskType, targetName, targetPythonId, scheduledDate, isCompleted, notes, isArchived, createdAt, updatedAt
)

