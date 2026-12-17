package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "python_logs",
    foreignKeys = [
        ForeignKey(
            entity = PythonEntity::class,
            parentColumns = ["id"],
            childColumns = ["pythonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pythonId")]
)
data class PythonLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

