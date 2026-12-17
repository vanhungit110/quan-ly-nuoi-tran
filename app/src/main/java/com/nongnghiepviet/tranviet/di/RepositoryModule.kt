package com.nongnghiepviet.tranviet.di

import com.nongnghiepviet.tranviet.data.repository.BackupRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.BreedingRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.EnclosureRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.FinanceRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.InventoryRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.PythonRepositoryImpl
import com.nongnghiepviet.tranviet.data.repository.ScheduleRepositoryImpl
import com.nongnghiepviet.tranviet.domain.repository.BackupRepository
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.FinanceRepository
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindPythonRepository(impl: PythonRepositoryImpl): PythonRepository

    @Binds @Singleton
    abstract fun bindEnclosureRepository(impl: EnclosureRepositoryImpl): EnclosureRepository

    @Binds @Singleton
    abstract fun bindBreedingRepository(impl: BreedingRepositoryImpl): BreedingRepository

    @Binds @Singleton
    abstract fun bindInventoryRepository(impl: InventoryRepositoryImpl): InventoryRepository

    @Binds @Singleton
    abstract fun bindFinanceRepository(impl: FinanceRepositoryImpl): FinanceRepository

    @Binds @Singleton
    abstract fun bindScheduleRepository(impl: ScheduleRepositoryImpl): ScheduleRepository

    @Binds @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository
}

