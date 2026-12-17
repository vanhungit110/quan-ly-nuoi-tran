package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breeding_batches")
data class BreedingBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchCode: String,
    val malePythonName: String,
    val femalePythonName: String,
    val genus: String,
    val matingDate: Long,
    val layDate: Long? = null,
    val expectedHatchDate: Long? = null,
    val totalEggs: Int = 0,
    val fertileEggs: Int = 0,
    val hatchedCount: Int = 0,
    val incubationTempC: Double = 31.5,
    val status: String,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

