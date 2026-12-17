package com.nongnghiepviet.tranviet.presentation.screens.python.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Timeline
import com.nongnghiepviet.tranviet.presentation.common.PythonIcon
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.PythonLogModel
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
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

data class PythonDetailData(
    val python: PythonModel,
    val enclosureName: String?,
    val recentLogs: List<PythonLogModel>
)

sealed class PythonDetailUiState {
    data object Loading : PythonDetailUiState()
    data class Success(val data: PythonDetailData) : PythonDetailUiState()
    data object NotFound : PythonDetailUiState()
    data class Error(val message: String) : PythonDetailUiState()
}

sealed class PythonDetailEffect {
    data object NavigateBack : PythonDetailEffect()
}

@HiltViewModel
class PythonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val pythonRepository: PythonRepository,
    private val enclosureRepository: EnclosureRepository
) : ViewModel() {

    private val pythonId: Long = savedStateHandle["pythonId"] ?: 0L

    private val _uiState = MutableStateFlow<PythonDetailUiState>(PythonDetailUiState.Loading)
    val uiState: StateFlow<PythonDetailUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<PythonDetailEffect>()
    val effect: SharedFlow<PythonDetailEffect> = _effect.asSharedFlow()

    init {
        observeDetail()
    }

    fun observeDetail() {
        viewModelScope.launch {
            combine(
                pythonRepository.observeById(pythonId),
                pythonRepository.getLogsByPython(pythonId),
                enclosureRepository.getAll()
            ) { python, logs, enclosures ->
                if (python == null || python.isArchived) {
                    PythonDetailUiState.NotFound
                } else {
                    val encName = enclosures.firstOrNull { it.id == python.enclosureId }
                        ?.let { "${it.name} (${it.code})" }
                    PythonDetailUiState.Success(
                        PythonDetailData(python, encName, logs.take(10))
                    )
                }
            }
                .catch { e -> _uiState.value = PythonDetailUiState.Error(e.message ?: "Lỗi tải chi tiết") }
                .collect { _uiState.value = it }
        }
    }

    fun deletePython() {
        viewModelScope.launch {
            pythonRepository.archive(pythonId).onSuccess {
                _effect.emit(PythonDetailEffect.NavigateBack)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenHistory: (Long) -> Unit,
    viewModel: PythonDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var expandNotes by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { eff ->
            if (eff is PythonDetailEffect.NavigateBack) onBack()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.python_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    val current = (uiState as? PythonDetailUiState.Success)?.data?.python
                    if (current != null) {
                        IconButton(onClick = { onEdit(current.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is PythonDetailUiState.Loading -> LoadingView(modifier = Modifier.padding(padding))
            is PythonDetailUiState.Error -> ErrorBanner(
                message = state.message,
                onRetry = viewModel::observeDetail,
                modifier = Modifier.padding(padding)
            )
            is PythonDetailUiState.NotFound -> EmptyStateView(
                icon = PythonIcon,
                title = stringResource(R.string.python_empty_title),
                subtitle = stringResource(R.string.error_load_failed),
                actionLabel = stringResource(R.string.action_back),
                onAction = onBack,
                modifier = Modifier.padding(padding)
            )
            is PythonDetailUiState.Success -> {
                val p = state.data.python
                val showSafety = DomainCalculators.requiresConstrictorSafetyWarning(p.lengthMeters)
                val showWeightDrop = DomainCalculators.isWeightDropWarning(p.initialWeightKg, p.currentWeightKg)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (showSafety) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.python_safety_banner, p.lengthMeters),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    if (showWeightDrop) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.val_weight_drop_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = p.name, style = MaterialTheme.typography.headlineSmall)
                                        Text(
                                            text = "${p.code} • ${p.genus} (${p.species})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(
                                        label = p.status,
                                        isError = p.status == "Cần theo dõi",
                                        isWarning = p.status == "Sắp lột xác" || p.status == "Đang mang thai"
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                                InfoRow(stringResource(R.string.python_field_gender), p.gender)
                                InfoRow(stringResource(R.string.python_field_birth_date), DomainCalculators.formatDate(p.birthDate))
                                InfoRow(stringResource(R.string.python_age_label), DomainCalculators.calculateAgeLabel(p.birthDate))
                                InfoRow(stringResource(R.string.python_field_length), "${p.lengthMeters} m")
                                InfoRow(stringResource(R.string.python_field_initial_weight), "${p.initialWeightKg} kg")
                                InfoRow(stringResource(R.string.python_field_current_weight), "${p.currentWeightKg} kg")
                                InfoRow(
                                    stringResource(R.string.python_field_enclosure),
                                    state.data.enclosureName ?: stringResource(R.string.python_no_enclosure)
                                )
                                p.lastFedAt?.let { InfoRow(stringResource(R.string.python_last_fed_label), DomainCalculators.formatDate(it)) }
                                p.lastShedAt?.let { InfoRow(stringResource(R.string.python_last_shed_label), DomainCalculators.formatDate(it)) }
                            }
                        }
                    }

                    if (p.notes.isNotBlank()) {
                        item {
                            ElevatedCard(
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize()
                                    .clickable { expandNotes = !expandNotes }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = stringResource(R.string.python_field_notes),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = p.notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = if (expandNotes) Int.MAX_VALUE else 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onOpenHistory(p.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Timeline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.python_history_title))
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.action_history),
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { onOpenHistory(p.id) }) {
                                Text(stringResource(R.string.python_log_add))
                            }
                        }
                    }

                    if (state.data.recentLogs.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.python_log_empty),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.data.recentLogs, key = { it.id }) { log ->
                            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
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
                                            text = "${log.logType} • ${DomainCalculators.formatDate(log.eventDate)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        val details = buildList {
                                            if (log.preyDescription.isNotBlank()) add(log.preyDescription)
                                            log.weightKg?.let { add("$it kg") }
                                            log.lengthMeters?.let { add("$it m") }
                                            if (log.notes.isNotBlank()) add(log.notes)
                                        }.joinToString(" • ")
                                        if (details.isNotBlank()) {
                                            Text(
                                                text = details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_message),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deletePython()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

