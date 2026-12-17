package com.nongnghiepviet.tranviet.presentation.screens.enclosure.detail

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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import com.nongnghiepviet.tranviet.presentation.common.PythonIcon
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
import com.nongnghiepviet.tranviet.domain.model.EnclosureLogModel
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.ConfirmDialog
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.InfoRow
import com.nongnghiepviet.tranviet.presentation.common.ItemCard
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

data class EnclosureDetailData(
    val enclosure: EnclosureModel,
    val residents: List<PythonModel>,
    val logs: List<EnclosureLogModel>
)

sealed class EnclosureDetailUiState {
    data object Loading : EnclosureDetailUiState()
    data class Success(val data: EnclosureDetailData) : EnclosureDetailUiState()
    data object NotFound : EnclosureDetailUiState()
    data class Error(val message: String) : EnclosureDetailUiState()
}

@HiltViewModel
class EnclosureDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val enclosureRepo: EnclosureRepository,
    private val pythonRepo: PythonRepository
) : ViewModel() {

    private val enclosureId: Long = savedStateHandle["enclosureId"] ?: 0L

    private val _uiState = MutableStateFlow<EnclosureDetailUiState>(EnclosureDetailUiState.Loading)
    val uiState: StateFlow<EnclosureDetailUiState> = _uiState.asStateFlow()

    private val _deleted = MutableSharedFlow<Unit>()
    val deleted: SharedFlow<Unit> = _deleted.asSharedFlow()

    init {
        observeDetail()
    }

    fun observeDetail() {
        viewModelScope.launch {
            combine(
                enclosureRepo.observeById(enclosureId),
                pythonRepo.getByEnclosure(enclosureId),
                enclosureRepo.getLogsByEnclosure(enclosureId)
            ) { enc, residents, logs ->
                if (enc == null || enc.isArchived) EnclosureDetailUiState.NotFound
                else EnclosureDetailUiState.Success(EnclosureDetailData(enc, residents, logs.take(8)))
            }
                .catch { e -> _uiState.value = EnclosureDetailUiState.Error(e.message ?: "Lỗi tải chuồng") }
                .collect { _uiState.value = it }
        }
    }

    fun deleteEnclosure() {
        viewModelScope.launch {
            enclosureRepo.archive(enclosureId).onSuccess { _deleted.emit(Unit) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnclosureDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenHistory: (Long) -> Unit,
    onOpenPython: (Long) -> Unit,
    viewModel: EnclosureDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.deleted.collect { onBack() }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.enclosure_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    val enc = (uiState as? EnclosureDetailUiState.Success)?.data?.enclosure
                    if (enc != null) {
                        IconButton(onClick = { onEdit(enc.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is EnclosureDetailUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is EnclosureDetailUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeDetail, modifier = Modifier.padding(padding))
            is EnclosureDetailUiState.NotFound -> EmptyStateView(
                icon = Icons.Rounded.GridView,
                title = stringResource(R.string.enclosure_empty_title),
                subtitle = stringResource(R.string.error_load_failed),
                actionLabel = stringResource(R.string.action_back),
                onAction = onBack,
                modifier = Modifier.padding(padding)
            )
            is EnclosureDetailUiState.Success -> {
                val enc = state.data.enclosure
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
                                        Text(enc.name, style = MaterialTheme.typography.headlineSmall)
                                        Text(enc.code, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusBadge(label = enc.status, isError = enc.status == "Cần bảo trì")
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                InfoRow(stringResource(R.string.enclosure_field_size), enc.sizeDescription.ifBlank { "—" })
                                InfoRow(stringResource(R.string.enclosure_field_temp), "${enc.temperatureC} °C")
                                InfoRow(stringResource(R.string.enclosure_field_humidity), "${enc.humidityPercent} %")
                                InfoRow(stringResource(R.string.enclosure_field_lock), enc.lockType)
                                InfoRow(
                                    stringResource(R.string.enclosure_field_verified),
                                    if (enc.safetyVerified) stringResource(R.string.enclosure_verified_yes)
                                    else stringResource(R.string.enclosure_verified_no)
                                )
                                if (enc.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(enc.notes, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onOpenHistory(enc.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.enclosure_history_title))
                        }
                    }

                    item {
                        Text(stringResource(R.string.enclosure_residents), style = MaterialTheme.typography.titleMedium)
                    }
                    if (state.data.residents.isEmpty()) {
                        item {
                            Text(stringResource(R.string.enclosure_no_residents), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(state.data.residents, key = { it.id }) { p ->
                            ItemCard(
                                title = "${p.name} (${p.code})",
                                subtitle = "${p.genus} • ${p.lengthMeters} m • ${p.currentWeightKg} kg",
                                leadingIcon = PythonIcon,
                                badgeLabel = p.status,
                                onClick = { onOpenPython(p.id) }
                            )
                        }
                    }

                    if (state.data.logs.isNotEmpty()) {
                        item {
                            Text(stringResource(R.string.enclosure_history_title), style = MaterialTheme.typography.titleMedium)
                        }
                        items(state.data.logs, key = { "el_${it.id}" }) { l ->
                            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${l.actionType} • ${DomainCalculators.formatDateTime(l.eventDate)}", style = MaterialTheme.typography.titleSmall)
                                    val detail = buildList {
                                        l.temperatureC?.let { add("$it°C") }
                                        l.humidityPercent?.let { add("Ẩm $it%") }
                                        if (l.notes.isNotBlank()) add(l.notes)
                                    }.joinToString(" • ")
                                    if (detail.isNotBlank()) {
                                        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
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
            onConfirm = { showDelete = false; viewModel.deleteEnclosure() },
            onDismiss = { showDelete = false }
        )
    }
}

