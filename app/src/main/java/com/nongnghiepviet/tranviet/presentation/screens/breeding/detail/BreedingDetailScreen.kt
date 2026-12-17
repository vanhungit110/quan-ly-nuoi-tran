package com.nongnghiepviet.tranviet.presentation.screens.breeding.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.BreedingLogModel
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.ConfirmDialog
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.InfoRow
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.StatusBadge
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

sealed class BreedingDetailUiState {
    data object Loading : BreedingDetailUiState()
    data class Success(val batch: BreedingBatchModel, val logs: List<BreedingLogModel>) : BreedingDetailUiState()
    data object NotFound : BreedingDetailUiState()
    data class Error(val message: String) : BreedingDetailUiState()
}

@HiltViewModel
class BreedingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BreedingRepository
) : ViewModel() {

    private val batchId: Long = savedStateHandle["batchId"] ?: 0L
    private val _uiState = MutableStateFlow<BreedingDetailUiState>(BreedingDetailUiState.Loading)
    val uiState: StateFlow<BreedingDetailUiState> = _uiState.asStateFlow()

    private val _deleted = MutableSharedFlow<Unit>()
    val deleted: SharedFlow<Unit> = _deleted.asSharedFlow()

    init { observeDetail() }

    fun observeDetail() {
        viewModelScope.launch {
            combine(repository.observeById(batchId), repository.getLogsByBatch(batchId)) { batch, logs ->
                if (batch == null || batch.isArchived) BreedingDetailUiState.NotFound
                else BreedingDetailUiState.Success(batch, logs.take(10))
            }
                .catch { e -> _uiState.value = BreedingDetailUiState.Error(e.message ?: "Lỗi tải ổ trứng") }
                .collect { _uiState.value = it }
        }
    }

    fun deleteBatch() {
        viewModelScope.launch { repository.archive(batchId).onSuccess { _deleted.emit(Unit) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedingDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenHistory: (Long) -> Unit,
    viewModel: BreedingDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.deleted.collect { onBack() } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.breeding_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    val b = (uiState as? BreedingDetailUiState.Success)?.batch
                    if (b != null) {
                        IconButton(onClick = { onEdit(b.id) }) { Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit)) }
                        IconButton(onClick = { showDelete = true }) { Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete)) }
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is BreedingDetailUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is BreedingDetailUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeDetail, modifier = Modifier.padding(padding))
            is BreedingDetailUiState.NotFound -> EmptyStateView(
                icon = Icons.Rounded.Egg,
                title = stringResource(R.string.breeding_empty_title),
                subtitle = stringResource(R.string.error_load_failed),
                actionLabel = stringResource(R.string.action_back),
                onAction = onBack,
                modifier = Modifier.padding(padding)
            )
            is BreedingDetailUiState.Success -> {
                val b = state.batch
                val hatchRate = DomainCalculators.calculateHatchRatePercent(b.fertileEggs, b.hatchedCount)
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.batchCode, style = MaterialTheme.typography.headlineSmall)
                                        Text("Chi ${b.genus}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusBadge(label = b.status, isWarning = b.status == "Đang ấp")
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                InfoRow(stringResource(R.string.breeding_field_male), b.malePythonName)
                                InfoRow(stringResource(R.string.breeding_field_female), b.femalePythonName)
                                InfoRow(stringResource(R.string.breeding_field_mating_date), DomainCalculators.formatDate(b.matingDate))
                                b.layDate?.let { InfoRow(stringResource(R.string.breeding_field_lay_date), DomainCalculators.formatDate(it)) }
                                b.expectedHatchDate?.let { InfoRow(stringResource(R.string.breeding_expected_hatch), DomainCalculators.formatDate(it)) }
                                InfoRow(stringResource(R.string.breeding_field_total_eggs), "${b.totalEggs} trứng")
                                InfoRow(stringResource(R.string.breeding_field_fertile_eggs), "${b.fertileEggs} trứng")
                                InfoRow(stringResource(R.string.breeding_field_hatched), "${b.hatchedCount} con")
                                InfoRow(stringResource(R.string.breeding_hatch_rate), "${DomainCalculators.formatDecimal(hatchRate, 1)}%")
                                InfoRow(stringResource(R.string.breeding_field_temp), "${b.incubationTempC} °C")
                                if (b.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(b.notes, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onOpenHistory(b.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.breeding_history_title))
                        }
                    }

                    if (state.logs.isNotEmpty()) {
                        items(state.logs, key = { it.id }) { log ->
                            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${log.eventType} • ${DomainCalculators.formatDateTime(log.eventDate)}", style = MaterialTheme.typography.titleSmall)
                                    val info = buildList {
                                        log.temperatureC?.let { add("$it°C") }
                                        log.humidityPercent?.let { add("Ẩm $it%") }
                                        if (log.notes.isNotBlank()) add(log.notes)
                                    }.joinToString(" • ")
                                    if (info.isNotBlank()) Text(info, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_message),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = { showDelete = false; viewModel.deleteBatch() },
            onDismiss = { showDelete = false }
        )
    }
}

