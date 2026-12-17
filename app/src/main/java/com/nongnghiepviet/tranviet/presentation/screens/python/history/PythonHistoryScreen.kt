package com.nongnghiepviet.tranviet.presentation.screens.python.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.model.PythonLogModel
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.VicoLineChartCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class PythonHistoryUiState {
    data object Loading : PythonHistoryUiState()
    data class Success(val logs: List<PythonLogModel>) : PythonHistoryUiState()
    data class Error(val message: String) : PythonHistoryUiState()
}

@HiltViewModel
class PythonHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val pythonRepository: PythonRepository
) : ViewModel() {

    private val pythonId: Long = savedStateHandle["pythonId"] ?: 0L

    private val _uiState = MutableStateFlow<PythonHistoryUiState>(PythonHistoryUiState.Loading)
    val uiState: StateFlow<PythonHistoryUiState> = _uiState.asStateFlow()

    init {
        observeLogs()
    }

    fun observeLogs() {
        viewModelScope.launch {
            pythonRepository.getLogsByPython(pythonId)
                .catch { e -> _uiState.value = PythonHistoryUiState.Error(e.message ?: "Lỗi tải nhật ký") }
                .collect { _uiState.value = PythonHistoryUiState.Success(it) }
        }
    }

    fun addLog(logType: String, prey: String, weightKg: Double?, lengthM: Double?, notes: String) {
        viewModelScope.launch {
            pythonRepository.addLog(
                PythonLogModel(
                    pythonId = pythonId,
                    logType = logType,
                    eventDate = System.currentTimeMillis(),
                    weightKg = weightKg,
                    lengthMeters = lengthM,
                    preyDescription = prey.trim(),
                    notes = notes.trim()
                )
            )
        }
    }

    fun deleteLog(log: PythonLogModel) {
        viewModelScope.launch {
            pythonRepository.deleteLog(log)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonHistoryScreen(
    onBack: () -> Unit,
    viewModel: PythonHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.python_history_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.python_log_add))
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is PythonHistoryUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is PythonHistoryUiState.Error -> ErrorBanner(
                message = state.message,
                onRetry = viewModel::observeLogs,
                modifier = Modifier.padding(padding)
            )
            is PythonHistoryUiState.Success -> {
                if (state.logs.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.python_history_title),
                        subtitle = stringResource(R.string.python_log_empty),
                        actionLabel = stringResource(R.string.python_log_add),
                        onAction = { showAddDialog = true },
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    val weightPoints = state.logs
                        .filter { it.weightKg != null }
                        .sortedBy { it.eventDate }
                        .map { it.weightKg!! }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (weightPoints.size >= 2) {
                            item {
                                VicoLineChartCard(
                                    title = stringResource(R.string.python_growth_chart),
                                    values = weightPoints
                                )
                            }
                        }
                        items(state.logs, key = { it.id }) { log ->
                            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${log.logType} • ${DomainCalculators.formatDateTime(log.eventDate)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val info = buildList {
                                            if (log.preyDescription.isNotBlank()) add(log.preyDescription)
                                            log.weightKg?.let { add("Nặng: $it kg") }
                                            log.lengthMeters?.let { add("Dài: $it m") }
                                            if (log.notes.isNotBlank()) add(log.notes)
                                        }.joinToString(" • ")
                                        if (info.isNotBlank()) {
                                            Text(
                                                text = info,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteLog(log) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPythonLogDialog(
            onDismiss = { showAddDialog = false },
            onSave = { type, prey, weight, length, notes ->
                viewModel.addLog(type, prey, weight, length, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddPythonLogDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double?, Double?, String) -> Unit
) {
    var logType by remember { mutableStateOf(PythonCatalog.pythonLogTypes.first()) }
    var prey by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var lengthText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var numberError by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.python_log_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppDropdownField(
                    label = stringResource(R.string.python_log_type),
                    selectedValue = logType,
                    options = PythonCatalog.pythonLogTypes,
                    onSelected = { logType = it }
                )
                OutlinedTextField(
                    value = prey,
                    onValueChange = { prey = it },
                    label = { Text(stringResource(R.string.python_log_prey)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it; numberError = null },
                    label = { Text(stringResource(R.string.python_log_weight)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = numberError != null,
                    supportingText = numberError?.let { { Text(stringResource(it)) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lengthText,
                    onValueChange = { lengthText = it; numberError = null },
                    label = { Text(stringResource(R.string.python_log_length)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.python_field_notes)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = if (weightText.isBlank()) null else weightText.replace(',', '.').toDoubleOrNull()
                    val l = if (lengthText.isBlank()) null else lengthText.replace(',', '.').toDoubleOrNull()
                    if ((weightText.isNotBlank() && (w == null || w < 0.0)) ||
                        (lengthText.isNotBlank() && (l == null || l < 0.0))
                    ) {
                        numberError = R.string.val_number_negative
                    } else {
                        onSave(logType, prey, w, l, notes)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

