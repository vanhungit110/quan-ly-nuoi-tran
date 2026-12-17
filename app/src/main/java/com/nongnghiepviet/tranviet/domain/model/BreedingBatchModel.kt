package com.nongnghiepviet.tranviet.domain.model

data class BreedingBatchModel(
    val id: Long = 0,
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

data class BreedingLogModel(
    val id: Long = 0,
    val batchId: Long,
    val eventType: String,
    val eventDate: Long,
    val temperatureC: Double? = null,
    val humidityPercent: Double? = null,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

