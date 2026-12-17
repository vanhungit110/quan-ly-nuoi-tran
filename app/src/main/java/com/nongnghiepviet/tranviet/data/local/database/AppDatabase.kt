package com.nongnghiepviet.tranviet.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nongnghiepviet.tranviet.data.local.dao.BreedingBatchDao
import com.nongnghiepviet.tranviet.data.local.dao.BreedingLogDao
import com.nongnghiepviet.tranviet.data.local.dao.CareScheduleDao
import com.nongnghiepviet.tranviet.data.local.dao.EnclosureDao
import com.nongnghiepviet.tranviet.data.local.dao.EnclosureLogDao
import com.nongnghiepviet.tranviet.data.local.dao.FinanceTransactionDao
import com.nongnghiepviet.tranviet.data.local.dao.PythonDao
import com.nongnghiepviet.tranviet.data.local.dao.PythonLogDao
import com.nongnghiepviet.tranviet.data.local.dao.SupplyDao
import com.nongnghiepviet.tranviet.data.local.dao.SupplyTransactionDao
import com.nongnghiepviet.tranviet.data.local.entity.BreedingBatchEntity
import com.nongnghiepviet.tranviet.data.local.entity.BreedingLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.CareScheduleEntity
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureEntity
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.FinanceTransactionEntity
import com.nongnghiepviet.tranviet.data.local.entity.PythonEntity
import com.nongnghiepviet.tranviet.data.local.entity.PythonLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyTransactionEntity

@Database(
    entities = [
        PythonEntity::class,
        PythonLogEntity::class,
        EnclosureEntity::class,
        EnclosureLogEntity::class,
        BreedingBatchEntity::class,
        BreedingLogEntity::class,
        SupplyEntity::class,
        SupplyTransactionEntity::class,
        FinanceTransactionEntity::class,
        CareScheduleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pythonDao(): PythonDao
    abstract fun pythonLogDao(): PythonLogDao
    abstract fun enclosureDao(): EnclosureDao
    abstract fun enclosureLogDao(): EnclosureLogDao
    abstract fun breedingBatchDao(): BreedingBatchDao
    abstract fun breedingLogDao(): BreedingLogDao
    abstract fun supplyDao(): SupplyDao
    abstract fun supplyTransactionDao(): SupplyTransactionDao
    abstract fun financeTransactionDao(): FinanceTransactionDao
    abstract fun careScheduleDao(): CareScheduleDao
}

