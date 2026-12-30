package com.nongnghiepviet.tranviet.presentation.screens.inventory

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.model.SupplyModel
import com.nongnghiepviet.tranviet.domain.model.SupplyTransactionModel
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.StatusBadge
import com.nongnghiepviet.tranviet.presentation.common.SwipeToDeleteItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class InventoryUiState {
    data object Loading : InventoryUiState()
    data class Success(val supplies: List<SupplyModel>, val transactions: List<SupplyTransactionModel>) : InventoryUiState()
    data class Error(val message: String) : InventoryUiState()
}

sealed class InventoryEffect {
    data class ShowUndo(val id: Long) : InventoryEffect()
    data class ShowMessage(val msg: String) : InventoryEffect()
}

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InventoryUiState>(InventoryUiState.Loading)
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<InventoryEffect>()
    val effect: SharedFlow<InventoryEffect> = _effect.asSharedFlow()

    init { observeInventory() }

    fun observeInventory() {
        viewModelScope.launch {
            combine(repository.getAll(), repository.getAllTransactions()) { s, t -> s to t }
                .catch { e -> _uiState.value = InventoryUiState.Error(e.message ?: "Lỗi tải kho") }
                .collect { (s, t) -> _uiState.value = InventoryUiState.Success(s, t) }
        }
    }

    fun saveSupply(
        existingId: Long,
        createdAt: Long,
        name: String,
        category: String,
        unit: String,
        qty: Double,
        threshold: Double,
        price: Long
    ) {
        viewModelScope.launch {
            repository.saveSupply(
                SupplyModel(
                    id = existingId,
                    name = name.trim(),
                    category = category,
                    unit = unit.trim(),
                    quantity = qty,
                    minThreshold = threshold,
                    unitPrice = price,
                    createdAt = createdAt
                )
            ).onFailure { _effect.emit(InventoryEffect.ShowMessage(it.message ?: "Lỗi lưu vật tư")) }
        }
    }

    fun recordTransaction(supplyId: Long, type: String, qty: Double, notes: String) {
        viewModelScope.launch {
            repository.recordStockTransaction(supplyId, type, qty, notes.trim())
                .onFailure { _effect.emit(InventoryEffect.ShowMessage(it.message ?: "Lỗi giao dịch kho")) }
        }
    }

    fun archiveSupply(id: Long) {
        viewModelScope.launch { repository.archiveSupply(id).onSuccess { _effect.emit(InventoryEffect.ShowUndo(id)) } }
    }

    fun undoArchive(id: Long) {
        viewModelScope.launch { repository.unarchiveSupply(id) }
    }
}

@Composable
fun InventoryTabContent(
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showAddSupply by remember { mutableStateOf(false) }
    var editingSupply by remember { mutableStateOf<SupplyModel?>(null) }
    var txTarget by remember { mutableStateOf<Pair<SupplyModel, String>?>(null) }
    var showHistory by remember { mutableStateOf(false) }

    val deletedMsg = stringResource(R.string.snackbar_deleted_undo)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is InventoryEffect.ShowUndo -> {
                    val res = snackbarHostState.showSnackbar(deletedMsg, undoLabel, duration = SnackbarDuration.Short)
                    if (res == SnackbarResult.ActionPerformed) viewModel.undoArchive(eff.id)
                }
                is InventoryEffect.ShowMessage -> snackbarHostState.showSnackbar(eff.msg)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSupply = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.inventory_add_item))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.inventory_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(stringResource(R.string.action_filter_all)) }
                )
                PythonCatalog.supplyCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }

            when (val state = uiState) {
                is InventoryUiState.Loading -> LoadingView()
                is InventoryUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeInventory)
                is InventoryUiState.Success -> {
                    val lowCount = state.supplies.count { it.isLowStock }
                    val q = searchQuery.trim().lowercase()
                    val filteredSupplies = state.supplies.filter { s ->
                        val matchQ = q.isEmpty() || s.name.lowercase().contains(q) || s.category.lowercase().contains(q)
                        val matchC = selectedCategory == null || s.category == selectedCategory
                        matchQ && matchC
                    }
                    if (filteredSupplies.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.Inventory2,
                            title = stringResource(R.string.inventory_empty_title),
                            subtitle = stringResource(R.string.inventory_empty_sub),
                            actionLabel = if (state.supplies.isEmpty()) stringResource(R.string.inventory_add_item) else null,
                            onAction = if (state.supplies.isEmpty()) { { showAddSupply = true } } else null
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                AnimatedVisibility(visible = lowCount > 0) {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.WarningAmber, contentDescription = null)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(stringResource(R.string.inventory_low_banner, lowCount), style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }

                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { showHistory = true }) {
                                        Icon(Icons.Rounded.History, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.inventory_tx_history))
                                    }
                                }
                            }

                            items(filteredSupplies, key = { it.id }) { supply ->
                                SwipeToDeleteItem(onSwipedDelete = { viewModel.archiveSupply(supply.id) }) {
                                    ElevatedCard(
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { editingSupply = supply }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(supply.name, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        "${supply.category} • ${DomainCalculators.formatCurrencyVnd(supply.unitPrice)}/${supply.unit}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                StatusBadge(
                                                    label = "${supply.quantity} ${supply.unit}",
                                                    isError = supply.isLowStock
                                                )
                                                IconButton(onClick = { editingSupply = supply }) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                                FilledTonalButton(
                                                    onClick = { txTarget = supply to "Nhập kho" },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.inventory_stock_in))
                                                }
                                                FilledTonalButton(
                                                    onClick = { txTarget = supply to "Xuất kho" },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(stringResource(R.string.inventory_stock_out))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showAddSupply) {
        SupplyFormDialog(
            initial = null,
            onDismiss = { showAddSupply = false },
            onSave = { name, cat, unit, qty, thr, price ->
                viewModel.saveSupply(0L, System.currentTimeMillis(), name, cat, unit, qty, thr, price)
                showAddSupply = false
            }
        )
    }

    editingSupply?.let { sup ->
        SupplyFormDialog(
            initial = sup,
            onDismiss = { editingSupply = null },
            onSave = { name, cat, unit, qty, thr, price ->
                viewModel.saveSupply(sup.id, sup.createdAt, name, cat, unit, qty, thr, price)
                editingSupply = null
            }
        )
    }

    txTarget?.let { (supply, type) ->
        var qtyText by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<Int?>(null) }

        AlertDialog(
            onDismissRequest = { txTarget = null },
            title = { Text("$type — ${supply.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.inventory_current_stock, supply.quantity.toString(), supply.unit),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = qtyText, onValueChange = { qtyText = it; err = null },
                        label = { Text(stringResource(R.string.inventory_tx_qty)) },
                        isError = err != null, supportingText = err?.let { { Text(stringResource(it)) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text(stringResource(R.string.python_field_notes)) },
                        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val q = qtyText.replace(',', '.').toDoubleOrNull()
                    when {
                        q == null || q <= 0.0 -> err = R.string.val_number_positive
                        type == "Xuất kho" && q > supply.quantity -> err = R.string.inventory_error_insufficient
                        else -> {
                            viewModel.recordTransaction(supply.id, type, q, notes)
                            txTarget = null
                        }
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { txTarget = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    if (showHistory) {
        val txs = (uiState as? InventoryUiState.Success)?.transactions.orEmpty()
        val mapNames = (uiState as? InventoryUiState.Success)?.supplies?.associate { it.id to it.name }.orEmpty()
        AlertDialog(
            onDismissRequest = { showHistory = false },
            title = { Text(stringResource(R.string.inventory_tx_history)) },
            text = {
                if (txs.isEmpty()) {
                    Text(stringResource(R.string.python_log_empty))
                } else {
                    LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(txs, key = { it.id }) { tx ->
                            Column {
                                Text(
                                    "${tx.type}: ${mapNames[tx.supplyId] ?: "#${tx.supplyId}"} (${tx.quantity})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "${DomainCalculators.formatDateTime(tx.transactionDate)} • ${DomainCalculators.formatCurrencyVnd(tx.totalCost)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistory = false }) { Text(stringResource(R.string.action_close)) } }
        )
    }
}

@Composable
private fun SupplyFormDialog(
    initial: SupplyModel?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, Long) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: PythonCatalog.supplyCategories.first()) }
    var unit by remember(initial) { mutableStateOf(initial?.unit ?: "con") }
    var qty by remember(initial) { mutableStateOf(initial?.quantity?.toString() ?: "0") }
    var threshold by remember(initial) { mutableStateOf(initial?.minThreshold?.toString() ?: "10") }
    var price by remember(initial) { mutableStateOf(initial?.unitPrice?.toString() ?: "15000") }
    var nameErr by remember { mutableStateOf<Int?>(null) }
    var numErr by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) stringResource(R.string.inventory_add_item)
                else stringResource(R.string.inventory_edit_item)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it; nameErr = null },
                    label = { Text(stringResource(R.string.inventory_field_name)) },
                    isError = nameErr != null, supportingText = nameErr?.let { { Text(stringResource(it)) } },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                AppDropdownField(
                    label = stringResource(R.string.inventory_field_category),
                    selectedValue = category,
                    options = PythonCatalog.supplyCategories,
                    onSelected = { category = it }
                )
                OutlinedTextField(
                    value = unit, onValueChange = { unit = it },
                    label = { Text(stringResource(R.string.inventory_field_unit)) },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty, onValueChange = { qty = it; numErr = null },
                        label = { Text(stringResource(R.string.inventory_field_qty)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = numErr != null, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = threshold, onValueChange = { threshold = it; numErr = null },
                        label = { Text(stringResource(R.string.inventory_field_threshold)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = numErr != null, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = price, onValueChange = { price = it; numErr = null },
                    label = { Text(stringResource(R.string.inventory_field_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = numErr?.let { { Text(stringResource(it)) } },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val q = qty.replace(',', '.').toDoubleOrNull()
                val t = threshold.replace(',', '.').toDoubleOrNull()
                val p = price.toLongOrNull()
                if (name.isBlank()) {
                    nameErr = R.string.val_required
                } else if (q == null || q < 0 || t == null || t < 0 || p == null || p < 0) {
                    numErr = R.string.val_number_negative
                } else {
                    onSave(name, category, unit.ifBlank { "cái" }, q, t, p)
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
