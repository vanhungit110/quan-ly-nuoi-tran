package com.nongnghiepviet.tranviet.domain.util

import com.nongnghiepviet.tranviet.domain.model.FinanceTransactionModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object DomainCalculators {

    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
    const val INCUBATION_DAYS_DEFAULT = 60L
    const val LARGE_PYTHON_SAFETY_METERS = 3.0

    private val viLocale: Locale = Locale.forLanguageTag("vi-VN")

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", viLocale)
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", viLocale)
        return sdf.format(Date(millis))
    }

    fun formatCurrencyVnd(amount: Long): String {
        val symbols = DecimalFormatSymbols(viLocale).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val df = DecimalFormat("#,###", symbols)
        return "${df.format(amount)} đ"
    }

    fun formatDecimal(value: Double, decimals: Int = 1): String {
        return String.format(viLocale, "%.${decimals}f", value)
    }

    fun calculateAgeLabel(birthDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (birthDateMillis > nowMillis) return "0 ngày"
        val totalDays = ((nowMillis - birthDateMillis) / ONE_DAY_MS).toInt()
        val years = totalDays / 365
        val remainingMonths = (totalDays % 365) / 30
        return when {
            years > 0 && remainingMonths > 0 -> "$years năm $remainingMonths tháng"
            years > 0 -> "$years năm"
            remainingMonths > 0 -> "$remainingMonths tháng"
            else -> "$totalDays ngày"
        }
    }

    fun isBirthDateValid(birthDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return birthDateMillis <= nowMillis
    }

    fun isWeightDropWarning(initialWeightKg: Double, currentWeightKg: Double): Boolean {
        return initialWeightKg > 0.0 && currentWeightKg < initialWeightKg
    }

    fun requiresConstrictorSafetyWarning(lengthMeters: Double): Boolean {
        return lengthMeters >= LARGE_PYTHON_SAFETY_METERS
    }

    fun calculateExpectedHatchDate(layDateMillis: Long): Long {
        return layDateMillis + INCUBATION_DAYS_DEFAULT * ONE_DAY_MS
    }

    fun calculateHatchRatePercent(fertileEggs: Int, hatchedCount: Int): Double {
        if (fertileEggs <= 0) return 0.0
        return ((hatchedCount.toDouble() / fertileEggs.toDouble()) * 100.0).coerceIn(0.0, 100.0)
    }

    fun daysUntil(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val startOfToday = startOfDay(nowMillis)
        val startOfTarget = startOfDay(targetMillis)
        return ((startOfTarget - startOfToday) / ONE_DAY_MS).toInt()
    }

    fun startOfDay(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun isWithinNextDays(targetMillis: Long, days: Int, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val diff = daysUntil(targetMillis, nowMillis)
        return diff in 0..days
    }

    fun isOverdue(targetMillis: Long, isCompleted: Boolean, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return !isCompleted && daysUntil(targetMillis, nowMillis) < 0
    }

    data class MonthlyFinanceSummary(
        val totalIncome: Long,
        val totalExpense: Long,
        val netProfit: Long
    )

    fun calculateMonthlyFinanceSummary(
        transactions: List<FinanceTransactionModel>,
        year: Int,
        monthZeroBased: Int
    ): MonthlyFinanceSummary {
        val cal = Calendar.getInstance()
        var income = 0L
        var expense = 0L
        for (tx in transactions) {
            cal.timeInMillis = tx.transactionDate
            if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == monthZeroBased) {
                if (tx.type == "Thu") income += max(0L, tx.amount)
                else expense += max(0L, tx.amount)
            }
        }
        return MonthlyFinanceSummary(
            totalIncome = income,
            totalExpense = expense,
            netProfit = income - expense
        )
    }
}

