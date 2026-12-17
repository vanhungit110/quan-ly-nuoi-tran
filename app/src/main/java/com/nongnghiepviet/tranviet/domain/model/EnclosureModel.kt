package com.nongnghiepviet.tranviet.domain.model

data class EnclosureModel(
    val id: Long = 0,
    val code: String,
    val name: String,
    val sizeDescription: String,
    val temperatureC: Double,
    val humidityPercent: Double,
    val lockType: String,
    val safetyVerified: Boolean,
    val status: String,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class EnclosureLogModel(
    val id: Long = 0,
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

