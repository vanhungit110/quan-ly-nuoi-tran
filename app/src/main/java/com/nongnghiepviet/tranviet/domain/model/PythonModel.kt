package com.nongnghiepviet.tranviet.domain.model

data class PythonModel(
    val id: Long = 0,
    val code: String,
    val name: String,
    val genus: String,
    val species: String,
    val gender: String,
    val birthDate: Long,
    val initialWeightKg: Double,
    val currentWeightKg: Double,
    val lengthMeters: Double,
    val enclosureId: Long? = null,
    val status: String,
    val lastFedAt: Long? = null,
    val lastShedAt: Long? = null,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class PythonLogModel(
    val id: Long = 0,
    val pythonId: Long,
    val logType: String,
    val eventDate: Long,
    val weightKg: Double? = null,
    val lengthMeters: Double? = null,
    val preyDescription: String = "",
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

