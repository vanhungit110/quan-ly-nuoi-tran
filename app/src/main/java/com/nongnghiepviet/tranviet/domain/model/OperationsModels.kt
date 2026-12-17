package com.nongnghiepviet.tranviet.domain.model

data class SupplyModel(
    val id: Long = 0,
    val name: String,
    val category: String,
    val unit: String,
    val quantity: Double,
    val minThreshold: Double,
    val unitPrice: Long,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean get() = quantity < minThreshold
}

data class SupplyTransactionModel(
    val id: Long = 0,
    val supplyId: Long,
    val type: String, // "Nhập kho" / "Xuất kho"
    val quantity: Double,
    val totalCost: Long,
    val transactionDate: Long,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class FinanceTransactionModel(
    val id: Long = 0,
    val type: String, // "Thu" / "Chi"
    val amount: Long,
    val category: String,
    val title: String,
    val transactionDate: Long,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class CareScheduleModel(
    val id: Long = 0,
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

enum class ThemeModePreference(val value: Int) {
    SYSTEM(0), LIGHT(1), DARK(2);
    companion object {
        fun fromInt(v: Int) = entries.firstOrNull { it.value == v } ?: SYSTEM
    }
}

enum class FontSizePreference(val value: Int, val scale: Float) {
    SMALL(0, 0.94f), MEDIUM(1, 1.0f), LARGE(2, 1.15f);
    companion object {
        fun fromInt(v: Int) = entries.firstOrNull { it.value == v } ?: MEDIUM
    }
}

data class AppSettings(
    val isOnboardingDone: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val fontSize: FontSizePreference = FontSizePreference.MEDIUM
)

