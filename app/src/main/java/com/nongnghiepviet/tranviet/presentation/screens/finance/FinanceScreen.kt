package com.nongnghiepviet.tranviet.presentation.screens.finance

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.FinanceTransactionModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.FinanceRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDatePickerField
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.ItemCard
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.SwipeToDeleteItem
import com.nongnghiepviet.tranviet.presentation.common.VicoBarChartCard
import com.nongnghiepviet.tranviet.presentation.screens.inventory.InventoryTabContent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

sealed class FinanceUiState {
    data object Loading : FinanceUiState()
    data class Success(val transactions: List<FinanceTransactionModel>) : FinanceUiState()
    data class Error(val message: String) : FinanceUiState()
}

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<FinanceUiState>(FinanceUiState.Loading)
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    private val _undoEvent = MutableSharedFlow<Long>()
    val undoEvent: SharedFlow<Long> = _undoEvent.asSharedFlow()

    init { observeFinance() }

    fun observeFinance() {
        viewModelScope.launch {
            repository.getAll()
                .catch { e -> _uiState.value = FinanceUiState.Error(e.message ?: "Lỗi tải sổ thu chi") }
                .collect { _uiState.value = FinanceUiState.Success(it) }
        }
    }

    fun saveTransaction(
        existingId: Long,
        createdAt: Long,
        type: String,
        title: String,
        amount: Long,
        category: String,
        date: Long,
        notes: String
    ) {
        viewModelScope.launch {
            repository.save(
                FinanceTransactionModel(
                    id = existingId,
                    type = type,
                    title = title.trim(),
                    amount = amount,
                    category = category,
                    transactionDate = date,
                    notes = notes.trim(),
                    createdAt = createdAt
                )
            )
        }
    }

    fun archive(id: Long) {
        viewModelScope.launch { repository.archive(id).onSuccess { _undoEvent.emit(id) } }
    }

    fun undoArchive(id: Long) {
        viewModelScope.launch { repository.unarchive(id) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsHubScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (selectedTab == 0) stringResource(R.string.inventory_title)
                        else stringResource(R.string.finance_title)
                    )
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(stringResource(R.string.tab_inventory)) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(stringResource(R.string.tab_finance)) })
            }
            Crossfade(targetState = selectedTab, label = "operations_tab") { tab ->
                if (tab == 0) {
                    InventoryTabContent()
                } else {
                    FinanceTabContent()
                }
            }
        }
    }
}

@Composable
fun FinanceTabContent(
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val calNow = remember { Calendar.getInstance() }
    var selectedYear by remember { mutableIntStateOf(calNow.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(calNow.get(Calendar.MONTH)) }
    var filterType by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<FinanceTransactionModel?>(null) }

    val deletedMsg = stringResource(R.string.snackbar_deleted_undo)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(Unit) {
        viewModel.undoEvent.collect { id ->
            val res = snackbarHostState.showSnackbar(deletedMsg, undoLabel, duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed) viewModel.undoArchive(id)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.finance_add_title))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = uiState) {
            is FinanceUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is FinanceUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeFinance, modifier = Modifier.padding(padding))
            is FinanceUiState.Success -> {
                val summary = DomainCalculators.calculateMonthlyFinanceSummary(state.transactions, selectedYear, selectedMonth)
                val monthlyIncome = MutableList(12) { 0.0 }
                val monthlyExpense = MutableList(12) { 0.0 }
                val cal = Calendar.getInstance()
                state.transactions.forEach { tx ->
                    cal.timeInMillis = tx.transactionDate
                    if (cal.get(Calendar.YEAR) == selectedYear) {
                        val m = cal.get(Calendar.MONTH)
                        val millions = tx.amount / 1_000_000.0
                        if (tx.type == "Thu") monthlyIncome[m] += millions else monthlyExpense[m] += millions
                    }
                }

                val filtered = state.transactions.filter { tx ->
                    cal.timeInMillis = tx.transactionDate
                    val sameMonth = cal.get(Calendar.YEAR) == selectedYear && cal.get(Calendar.MONTH) == selectedMonth
                    val sameType = filterType == null || tx.type == filterType
                    sameMonth && sameType
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = {
                                        if (selectedMonth == 0) { selectedMonth = 11; selectedYear-- } else selectedMonth--
                                    }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null) }
                                    Text(
                                        text = stringResource(R.string.finance_month_label, selectedMonth + 1, selectedYear),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    IconButton(onClick = {
                                        if (selectedMonth == 11) { selectedMonth = 0; selectedYear++ } else selectedMonth++
                                    }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null) }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(stringResource(R.string.finance_income), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(DomainCalculators.formatCurrencyVnd(summary.totalIncome), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(stringResource(R.string.finance_expense), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(DomainCalculators.formatCurrencyVnd(summary.totalExpense), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(R.string.finance_profit), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        DomainCalculators.formatCurrencyVnd(summary.netProfit),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (summary.netProfit >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    item {
                        VicoBarChartCard(
                            title = stringResource(R.string.finance_chart_title),
                            seriesList = listOf(monthlyIncome, monthlyExpense)
                        )
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = filterType == null, onClick = { filterType = null }, label = { Text(stringResource(R.string.action_filter_all)) })
                            FilterChip(selected = filterType == "Thu", onClick = { filterType = if (filterType == "Thu") null else "Thu" }, label = { Text(stringResource(R.string.finance_type_income)) })
                            FilterChip(selected = filterType == "Chi", onClick = { filterType = if (filterType == "Chi") null else "Chi" }, label = { Text(stringResource(R.string.finance_type_expense)) })
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = stringResource(R.string.finance_empty_title),
                                subtitle = stringResource(R.string.finance_empty_sub),
                                actionLabel = stringResource(R.string.finance_add_title),
                                onAction = { showAddDialog = true },
                                modifier = Modifier.height(300.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { tx ->
                            SwipeToDeleteItem(onSwipedDelete = { viewModel.archive(tx.id) }) {
                                ItemCard(
                                    title = tx.title,
                                    subtitle = "${tx.category} • ${DomainCalculators.formatDate(tx.transactionDate)}",
                                    secondaryInfo = DomainCalculators.formatCurrencyVnd(tx.amount),
                                    leadingIcon = if (tx.type == "Thu") Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                    badgeLabel = tx.type,
                                    badgeIsError = tx.type == "Chi",
                                    onClick = { editingTx = tx }
                                )
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        FinanceTransactionDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onDelete = null,
            onSave = { type, title, amt, cat, date, notes ->
                viewModel.saveTransaction(0L, System.currentTimeMillis(), type, title, amt, cat, date, notes)
                showAddDialog = false
            }
        )
    }

    editingTx?.let { tx ->
        FinanceTransactionDialog(
            initial = tx,
            onDismiss = { editingTx = null },
            onDelete = {
                viewModel.archive(tx.id)
                editingTx = null
            },
            onSave = { type, title, amt, cat, date, notes ->
                viewModel.saveTransaction(tx.id, tx.createdAt, type, title, amt, cat, date, notes)
                editingTx = null
            }
        )
    }
}

@Composable
private fun FinanceTransactionDialog(
    initial: FinanceTransactionModel?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (String, String, Long, String, Long, String) -> Unit
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: "Chi") }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var amountText by remember(initial) { mutableStateOf(initial?.amount?.toString() ?: "") }
    var category by remember(initial) {
        mutableStateOf(
            initial?.category ?: PythonCatalog.financeExpenseCategories.first()
        )
    }
    var date by remember(initial) { mutableLongStateOf(initial?.transactionDate ?: System.currentTimeMillis()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var titleErr by remember { mutableStateOf<Int?>(null) }
    var amtErr by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) stringResource(R.string.finance_add_title)
                else stringResource(R.string.finance_edit_title)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppDropdownField(
                    label = stringResource(R.string.finance_field_type),
                    selectedValue = type,
                    options = PythonCatalog.financeTypes,
                    onSelected = {
                        type = it
                        category = if (it == "Thu") PythonCatalog.financeIncomeCategories.first()
                        else PythonCatalog.financeExpenseCategories.first()
                    }
                )
                OutlinedTextField(
                    value = title, onValueChange = { title = it; titleErr = null },
                    label = { Text(stringResource(R.string.finance_field_title)) },
                    isError = titleErr != null, supportingText = titleErr?.let { { Text(stringResource(it)) } },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText, onValueChange = { amountText = it; amtErr = null },
                    label = { Text(stringResource(R.string.finance_field_amount)) },
                    isError = amtErr != null, supportingText = amtErr?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                AppDropdownField(
                    label = stringResource(R.string.finance_field_category),
                    selectedValue = category,
                    options = if (type == "Thu") PythonCatalog.financeIncomeCategories else PythonCatalog.financeExpenseCategories,
                    onSelected = { category = it }
                )
                AppDatePickerField(stringResource(R.string.finance_field_date), date, onDateSelected = { date = it })
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.python_field_notes)) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountText.toLongOrNull()
                if (title.isBlank()) titleErr = R.string.val_required
                else if (amt == null || amt <= 0L) amtErr = R.string.val_number_positive
                else onSave(type, title, amt, category, date, notes)
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    )
}
