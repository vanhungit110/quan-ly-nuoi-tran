package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pythons")
data class PythonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

