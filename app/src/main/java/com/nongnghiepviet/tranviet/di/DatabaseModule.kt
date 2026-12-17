package com.nongnghiepviet.tranviet.di

import android.content.Context
import androidx.room.Room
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
import com.nongnghiepviet.tranviet.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "tranviet_farm.db"
        ).fallbackToDestructiveMigration(false).build()
    }

    @Provides fun providePythonDao(db: AppDatabase): PythonDao = db.pythonDao()
    @Provides fun providePythonLogDao(db: AppDatabase): PythonLogDao = db.pythonLogDao()
    @Provides fun provideEnclosureDao(db: AppDatabase): EnclosureDao = db.enclosureDao()
    @Provides fun provideEnclosureLogDao(db: AppDatabase): EnclosureLogDao = db.enclosureLogDao()
    @Provides fun provideBreedingBatchDao(db: AppDatabase): BreedingBatchDao = db.breedingBatchDao()
    @Provides fun provideBreedingLogDao(db: AppDatabase): BreedingLogDao = db.breedingLogDao()
    @Provides fun provideSupplyDao(db: AppDatabase): SupplyDao = db.supplyDao()
    @Provides fun provideSupplyTransactionDao(db: AppDatabase): SupplyTransactionDao = db.supplyTransactionDao()
    @Provides fun provideFinanceTransactionDao(db: AppDatabase): FinanceTransactionDao = db.financeTransactionDao()
    @Provides fun provideCareScheduleDao(db: AppDatabase): CareScheduleDao = db.careScheduleDao()
}

