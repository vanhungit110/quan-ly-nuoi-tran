package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "care_schedules")
data class CareScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val taskType: String,
    val targetName: String,
    val targetPythonId: Long? = null,
    val scheduledDate: Long,
    val isCompleted: Boolean = false,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

