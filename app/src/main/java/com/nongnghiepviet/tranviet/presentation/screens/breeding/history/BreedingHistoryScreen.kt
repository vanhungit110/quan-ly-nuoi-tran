package com.nongnghiepviet.tranviet.presentation.screens.breeding.history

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.BreedingLogModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BreedingHistoryUiState {
    data object Loading : BreedingHistoryUiState()
    data class Success(val logs: List<BreedingLogModel>) : BreedingHistoryUiState()
    data class Error(val message: String) : BreedingHistoryUiState()
}

@HiltViewModel
class BreedingHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BreedingRepository
) : ViewModel() {

    private val batchId: Long = savedStateHandle["batchId"] ?: 0L
    private val _uiState = MutableStateFlow<BreedingHistoryUiState>(BreedingHistoryUiState.Loading)
    val uiState: StateFlow<BreedingHistoryUiState> = _uiState.asStateFlow()

    init { observeLogs() }

    fun observeLogs() {
        viewModelScope.launch {
            repository.getLogsByBatch(batchId)
                .catch { e -> _uiState.value = BreedingHistoryUiState.Error(e.message ?: "Lỗi tải nhật ký ấp") }
                .collect { _uiState.value = BreedingHistoryUiState.Success(it) }
        }
    }

    fun addLog(eventType: String, temp: Double?, hum: Double?, notes: String) {
        viewModelScope.launch {
            repository.addLog(
                BreedingLogModel(
                    batchId = batchId, eventType = eventType,
                    eventDate = System.currentTimeMillis(),
                    temperatureC = temp, humidityPercent = hum, notes = notes.trim()
                )
            )
        }
    }

    fun deleteLog(log: BreedingLogModel) { viewModelScope.launch { repository.deleteLog(log) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedingHistoryScreen(
    onBack: () -> Unit,
    viewModel: BreedingHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.breeding_history_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.breeding_log_add))
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is BreedingHistoryUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is BreedingHistoryUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeLogs, modifier = Modifier.padding(padding))
            is BreedingHistoryUiState.Success -> {
                if (state.logs.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.History,
                        title = stringResource(R.string.breeding_history_title),
                        subtitle = stringResource(R.string.breeding_log_empty),
                        actionLabel = stringResource(R.string.breeding_log_add),
                        onAction = { showAdd = true },
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.logs, key = { it.id }) { log ->
                            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${log.eventType} • ${DomainCalculators.formatDateTime(log.eventDate)}", style = MaterialTheme.typography.titleSmall)
                                        val info = buildList {
                                            log.temperatureC?.let { add("$it°C") }
                                            log.humidityPercent?.let { add("Ẩm $it%") }
                                            if (log.notes.isNotBlank()) add(log.notes)
                                        }.joinToString(" • ")
                                        if (info.isNotBlank()) Text(info, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    if (showAdd) {
        var eventType by remember { mutableStateOf(PythonCatalog.breedingLogTypes.first()) }
        var temp by remember { mutableStateOf("31.5") }
        var hum by remember { mutableStateOf("85") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(stringResource(R.string.breeding_log_add)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppDropdownField(
                        label = stringResource(R.string.python_log_type),
                        selectedValue = eventType,
                        options = PythonCatalog.breedingLogTypes,
                        onSelected = { eventType = it }
                    )
                    OutlinedTextField(
                        value = temp, onValueChange = { temp = it },
                        label = { Text(stringResource(R.string.breeding_field_temp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hum, onValueChange = { hum = it },
                        label = { Text(stringResource(R.string.enclosure_field_humidity)) },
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
                    viewModel.addLog(eventType, temp.replace(',', '.').toDoubleOrNull(), hum.replace(',', '.').toDoubleOrNull(), notes)
                    showAdd = false
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

