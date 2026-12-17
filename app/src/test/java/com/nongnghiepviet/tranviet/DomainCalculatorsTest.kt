package com.nongnghiepviet.tranviet

import com.nongnghiepviet.tranviet.data.repository.toDomain
import com.nongnghiepviet.tranviet.data.repository.toEntity
import com.nongnghiepviet.tranviet.domain.model.FinanceTransactionModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.model.SupplyModel
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DomainCalculatorsTest {

    @Test
    fun `catalog contains all 8 required Pythonidae genera`() {
        val expected = setOf(
            "Antaresia", "Apodora", "Aspidites", "Bothrochilus",
            "Leiopython", "Liasis", "Morelia", "Python"
        )
        assertEquals(expected, PythonCatalog.genusNames.toSet())
    }

    @Test
    fun `calculateAgeLabel returns accurate years and months`() {
        val oneDayMs = 24L * 60L * 60L * 1000L
        val now = 2_000_000_000_000L
        val birth = now - (425L * oneDayMs) // 1 year 2 months
        assertEquals("1 năm 2 tháng", DomainCalculators.calculateAgeLabel(birth, now))
        assertEquals("0 ngày", DomainCalculators.calculateAgeLabel(now + oneDayMs, now))
    }

    @Test
    fun `birthDate validation rejects future dates`() {
        val now = 1_750_000_000_000L
        assertTrue(DomainCalculators.isBirthDateValid(now - 10_000L, now))
        assertFalse(DomainCalculators.isBirthDateValid(now + 10_000L, now))
    }

    @Test
    fun `weight drop and constrictor safety warnings trigger accurately`() {
        assertTrue(DomainCalculators.isWeightDropWarning(initialWeightKg = 12.0, currentWeightKg = 10.5))
        assertFalse(DomainCalculators.isWeightDropWarning(initialWeightKg = 12.0, currentWeightKg = 14.0))

        assertTrue(DomainCalculators.requiresConstrictorSafetyWarning(3.0))
        assertTrue(DomainCalculators.requiresConstrictorSafetyWarning(8.5))
        assertFalse(DomainCalculators.requiresConstrictorSafetyWarning(2.9))
    }

    @Test
    fun `hatch rate and expected hatch date compute accurately`() {
        assertEquals(75.0, DomainCalculators.calculateHatchRatePercent(fertileEggs = 20, hatchedCount = 15), 0.01)
        assertEquals(0.0, DomainCalculators.calculateHatchRatePercent(fertileEggs = 0, hatchedCount = 0), 0.01)

        val layDate = 1_700_000_000_000L
        val expected = layDate + 60L * 24L * 60L * 60L * 1000L
        assertEquals(expected, DomainCalculators.calculateExpectedHatchDate(layDate))
    }

    @Test
    fun `monthly finance summary calculates income expense and profit correctly`() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 10, 12, 0, 0) }
        val marchMs = cal.timeInMillis
        val febCal = Calendar.getInstance().apply { set(2026, Calendar.FEBRUARY, 15, 12, 0, 0) }
        val febMs = febCal.timeInMillis

        val txs = listOf(
            FinanceTransactionModel(1, "Thu", 15_000_000, "Bán trăn giống", "Bán 3 trăn gấm", marchMs),
            FinanceTransactionModel(2, "Chi", 4_500_000, "Mua mồi / Thức ăn", "Nhập gà giống", marchMs),
            FinanceTransactionModel(3, "Chi", 1_500_000, "Điện nước & Sưởi", "Tiền điện sưởi", marchMs),
            FinanceTransactionModel(4, "Thu", 9_000_000, "Bán trăn giống", "Tháng 2", febMs)
        )

        val summary = DomainCalculators.calculateMonthlyFinanceSummary(txs, 2026, Calendar.MARCH)
        assertEquals(15_000_000L, summary.totalIncome)
        assertEquals(6_000_000L, summary.totalExpense)
        assertEquals(9_000_000L, summary.netProfit)
    }

    @Test
    fun `supply low stock check and entity mapping roundtrip`() {
        val lowSupply = SupplyModel(1, "Chuột đông lạnh", "Thức ăn / Mồi", "con", 8.0, 10.0, 15000)
        val okSupply = SupplyModel(2, "Gà con", "Thức ăn / Mồi", "con", 25.0, 10.0, 20000)
        assertTrue(lowSupply.isLowStock)
        assertFalse(okSupply.isLowStock)

        val python = PythonModel(
            id = 5, code = "TG-05", name = "Gấm Vàng", genus = "Python", species = "Trăn gấm",
            gender = "Cái", birthDate = 1_700_000_000_000L, initialWeightKg = 5.0,
            currentWeightKg = 18.5, lengthMeters = 4.2, status = "Khỏe mạnh"
        )
        assertEquals(python, python.toEntity().toDomain())
    }

    @Test
    fun `schedule overdue and upcoming window calculations are accurate`() {
        val oneDayMs = 24L * 60L * 60L * 1000L
        val now = 1_750_000_000_000L
        assertTrue(DomainCalculators.isOverdue(now - 2 * oneDayMs, isCompleted = false, nowMillis = now))
        assertFalse(DomainCalculators.isOverdue(now - 2 * oneDayMs, isCompleted = true, nowMillis = now))
        assertTrue(DomainCalculators.isWithinNextDays(now + 2 * oneDayMs, days = 3, nowMillis = now))
        assertFalse(DomainCalculators.isWithinNextDays(now + 5 * oneDayMs, days = 3, nowMillis = now))
    }

    @Test
    fun `currency formatting outputs Vietnamese dot separator`() {
        assertEquals("1.250.000 đ", DomainCalculators.formatCurrencyVnd(1_250_000L))
        assertEquals("0 đ", DomainCalculators.formatCurrencyVnd(0L))
    }

    @Test
    fun `decimal formatting uses Vietnamese locale consistently`() {
        assertEquals("75,5", DomainCalculators.formatDecimal(75.5, 1))
        assertEquals("3,25", DomainCalculators.formatDecimal(3.25, 2))
    }

    @Test
    fun `negative financial amounts are clamped safely in summary`() {
        val cal = Calendar.getInstance().apply { set(2026, Calendar.MAY, 1, 10, 0, 0) }
        val ms = cal.timeInMillis
        val txs = listOf(
            FinanceTransactionModel(1, "Thu", -500_000, "Thu khác", "Invalid negative", ms),
            FinanceTransactionModel(2, "Chi", 200_000, "Chi khác", "Valid expense", ms)
        )
        val summary = DomainCalculators.calculateMonthlyFinanceSummary(txs, 2026, Calendar.MAY)
        assertEquals(0L, summary.totalIncome)
        assertEquals(200_000L, summary.totalExpense)
        assertEquals(-200_000L, summary.netProfit)
    }

    @Test
    fun `font size preferences keep legible scaling factors`() {
        assertEquals(0.94f, com.nongnghiepviet.tranviet.domain.model.FontSizePreference.SMALL.scale, 0.001f)
        assertEquals(1.0f, com.nongnghiepviet.tranviet.domain.model.FontSizePreference.MEDIUM.scale, 0.001f)
        assertEquals(1.15f, com.nongnghiepviet.tranviet.domain.model.FontSizePreference.LARGE.scale, 0.001f)
    }
}

