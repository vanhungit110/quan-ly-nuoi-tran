package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "enclosure_logs",
    foreignKeys = [
        ForeignKey(
            entity = EnclosureEntity::class,
            parentColumns = ["id"],
            childColumns = ["enclosureId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("enclosureId")]
)
data class EnclosureLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val enclosureId: Long,
    val actionType: String,
    val eventDate: Long,
    val temperatureC: Double? = null,
    val humidityPercent: Double? = null,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

