package com.nongnghiepviet.tranviet.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "supply_transactions",
    foreignKeys = [
        ForeignKey(
            entity = SupplyEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("supplyId")]
)
data class SupplyTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplyId: Long,
    val type: String,
    val quantity: Double,
    val totalCost: Long,
    val transactionDate: Long,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

