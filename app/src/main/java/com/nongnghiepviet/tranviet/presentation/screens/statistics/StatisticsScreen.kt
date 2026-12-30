package com.nongnghiepviet.tranviet.presentation.screens.statistics

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.FinanceRepository
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.DonutChartCard
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.InfoRow
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.VicoBarChartCard
import com.nongnghiepviet.tranviet.presentation.common.VicoLineChartCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class StatsPeriod(val daysBack: Long, val labelRes: Int) {
    WEEK(7L, R.string.stats_period_week),
    MONTH(30L, R.string.stats_period_month),
    QUARTER(90L, R.string.stats_period_quarter),
    YEAR(365L, R.string.stats_period_year)
}

data class StatisticsData(
    val totalPythons: Int,
    val totalWeightKg: Double,
    val avgLengthMeters: Double,
    val totalEnclosures: Int,
    val totalBreedingBatches: Int,
    val lowStockCount: Int,
    val periodIncome: Long,
    val periodExpense: Long,
    val monthlyActivitySeries: List<Int>,
    val weightTrendSeries: List<Double>,
    val genusDistribution: List<Pair<String, Float>>,
    val reportText: String
)

sealed class StatisticsUiState {
    data object Loading : StatisticsUiState()
    data class Success(val data: StatisticsData) : StatisticsUiState()
    data class Error(val message: String) : StatisticsUiState()
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val pythonRepo: PythonRepository,
    private val enclosureRepo: EnclosureRepository,
    private val breedingRepo: BreedingRepository,
    private val inventoryRepo: InventoryRepository,
    private val financeRepo: FinanceRepository
) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.YEAR)
    val period: StateFlow<StatsPeriod> = _period.asStateFlow()

    private val _uiState = MutableStateFlow<StatisticsUiState>(StatisticsUiState.Loading)
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init { observeStats() }

    fun selectPeriod(p: StatsPeriod) { _period.value = p }

    fun observeStats() {
        viewModelScope.launch {
            val baseFlow = combine(
                pythonRepo.getAll(),
                pythonRepo.getAllLogs(),
                enclosureRepo.getCount(),
                breedingRepo.getCount(),
                inventoryRepo.getLowStockCount()
            ) { pythons, logs, encCount, breedCount, lowStock ->
                listOf(pythons, logs, encCount, breedCount, lowStock)
            }

            combine(baseFlow, financeRepo.getAll(), _period) { base, finances, period ->
                @Suppress("UNCHECKED_CAST")
                val pythons = base[0] as List<com.nongnghiepviet.tranviet.domain.model.PythonModel>
                @Suppress("UNCHECKED_CAST")
                val logs = base[1] as List<com.nongnghiepviet.tranviet.domain.model.PythonLogModel>
                val encCount = base[2] as Int
                val breedCount = base[3] as Int
                val lowStock = base[4] as Int

                val now = System.currentTimeMillis()
                val cutoff = now - period.daysBack * 24L * 60L * 60L * 1000L

                val periodFin = finances.filter { it.transactionDate >= cutoff }
                val income = periodFin.filter { it.type == "Thu" }.sumOf { it.amount }
                val expense = periodFin.filter { it.type == "Chi" }.sumOf { it.amount }

                val totalWeight = pythons.sumOf { it.currentWeightKg }
                val avgLen = if (pythons.isEmpty()) 0.0 else pythons.map { it.lengthMeters }.average()

                // 12-month bar chart
                val monthlyCounts = MutableList(12) { 0 }
                val cal = Calendar.getInstance()
                val currentYear = cal.get(Calendar.YEAR)
                logs.filter { it.eventDate >= cutoff }.forEach { l ->
                    cal.timeInMillis = l.eventDate
                    if (cal.get(Calendar.YEAR) == currentYear) {
                        monthlyCounts[cal.get(Calendar.MONTH)]++
                    }
                }
                if (monthlyCounts.all { it == 0 }) {
                    pythons.forEach { p ->
                        cal.timeInMillis = p.createdAt
                        monthlyCounts[cal.get(Calendar.MONTH)]++
                    }
                }

                // Weight trend line chart
                val weightTrend = logs
                    .filter { it.weightKg != null && it.eventDate >= cutoff }
                    .sortedBy { it.eventDate }
                    .map { it.weightKg!! }
                    .ifEmpty { pythons.sortedBy { it.createdAt }.map { it.currentWeightKg } }

                // Genus distribution DonutChart
                val genusSlices = pythons
                    .groupBy { it.genus }
                    .map { (g, list) -> g to list.size.toFloat() }
                    .sortedByDescending { it.second }

                val report = buildString {
                    appendLine("=== BÁO CÁO TRANG TRẠI TRĂNVIỆT ===")
                    appendLine("Ngày xuất: ${DomainCalculators.formatDateTime(now)}")
                    appendLine("Tổng số cá thể trăn: ${pythons.size}")
                    appendLine("Tổng trọng lượng đàn: ${DomainCalculators.formatDecimal(totalWeight, 1)} kg")
                    appendLine("Chiều dài trung bình: ${DomainCalculators.formatDecimal(avgLen, 2)} m")
                    appendLine("Tổng số chuồng nuôi: $encCount")
                    appendLine("Ổ trứng / Phối giống: $breedCount")
                    appendLine("Vật tư dưới ngưỡng tồn kho: $lowStock")
                    appendLine("Doanh thu kỳ chọn: ${DomainCalculators.formatCurrencyVnd(income)}")
                    appendLine("Chi phí kỳ chọn: ${DomainCalculators.formatCurrencyVnd(expense)}")
                    appendLine("Lãi / Lỗ ròng: ${DomainCalculators.formatCurrencyVnd(income - expense)}")
                    if (genusSlices.isNotEmpty()) {
                        appendLine("\nPhân bổ theo chi khoa học:")
                        genusSlices.forEach { (g, c) -> appendLine(" - $g: ${c.toInt()} cá thể") }
                    }
                }

                StatisticsData(
                    totalPythons = pythons.size,
                    totalWeightKg = totalWeight,
                    avgLengthMeters = avgLen,
                    totalEnclosures = encCount,
                    totalBreedingBatches = breedCount,
                    lowStockCount = lowStock,
                    periodIncome = income,
                    periodExpense = expense,
                    monthlyActivitySeries = monthlyCounts,
                    weightTrendSeries = weightTrend,
                    genusDistribution = genusSlices,
                    reportText = report
                )
            }
                .catch { e -> _uiState.value = StatisticsUiState.Error(e.message ?: "Lỗi thống kê") }
                .collect { _uiState.value = StatisticsUiState.Success(it) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val subject = stringResource(R.string.stats_report_subject)

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.stats_title)) },
                actions = {
                    val report = (uiState as? StatisticsUiState.Success)?.data?.reportText
                    if (report != null) {
                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, subject)
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, subject))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.action_share_report))
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatsPeriod.entries.forEach { p ->
                    FilterChip(
                        selected = period == p,
                        onClick = { viewModel.selectPeriod(p) },
                        label = { Text(stringResource(p.labelRes)) }
                    )
                }
            }

            when (val state = uiState) {
                is StatisticsUiState.Loading -> LoadingView()
                is StatisticsUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeStats)
                is StatisticsUiState.Success -> {
                    val d = state.data
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    InfoRow(stringResource(R.string.home_card_pythons), "${d.totalPythons} cá thể")
                                    InfoRow(stringResource(R.string.stats_total_weight), "${DomainCalculators.formatDecimal(d.totalWeightKg, 1)} kg")
                                    InfoRow(stringResource(R.string.stats_avg_length), "${DomainCalculators.formatDecimal(d.avgLengthMeters, 2)} m")
                                    InfoRow(stringResource(R.string.finance_income), DomainCalculators.formatCurrencyVnd(d.periodIncome))
                                    InfoRow(stringResource(R.string.finance_expense), DomainCalculators.formatCurrencyVnd(d.periodExpense))
                                    InfoRow(stringResource(R.string.finance_profit), DomainCalculators.formatCurrencyVnd(d.periodIncome - d.periodExpense))
                                }
                            }
                        }
                        item {
                            VicoBarChartCard(
                                title = stringResource(R.string.stats_bar_title),
                                seriesList = listOf(d.monthlyActivitySeries)
                            )
                        }
                        item {
                            VicoLineChartCard(
                                title = stringResource(R.string.stats_line_title),
                                values = d.weightTrendSeries
                            )
                        }
                        item {
                            DonutChartCard(
                                title = stringResource(R.string.stats_donut_title),
                                slices = d.genusDistribution
                            )
                        }
                    }
                }
            }
        }
    }
}

