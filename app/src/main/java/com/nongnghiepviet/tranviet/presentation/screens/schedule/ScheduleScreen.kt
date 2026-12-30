package com.nongnghiepviet.tranviet.presentation.screens.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.CareScheduleModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDatePickerField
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
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ScheduleUiState {
    data object Loading : ScheduleUiState()
    data class Success(val items: List<CareScheduleModel>) : ScheduleUiState()
    data class Error(val message: String) : ScheduleUiState()
}

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Loading)
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _undoEvent = MutableSharedFlow<Long>()
    val undoEvent: SharedFlow<Long> = _undoEvent.asSharedFlow()

    init { observeSchedules() }

    fun observeSchedules() {
        viewModelScope.launch {
            repository.getAll()
                .catch { e -> _uiState.value = ScheduleUiState.Error(e.message ?: "Lỗi tải lịch chăm sóc") }
                .collect { _uiState.value = ScheduleUiState.Success(it) }
        }
    }

    fun saveSchedule(
        existingId: Long,
        createdAt: Long,
        isCompleted: Boolean,
        title: String,
        taskType: String,
        targetName: String,
        date: Long,
        notes: String
    ) {
        viewModelScope.launch {
            repository.save(
                CareScheduleModel(
                    id = existingId,
                    title = title.trim(),
                    taskType = taskType,
                    targetName = targetName.trim(),
                    scheduledDate = date,
                    isCompleted = isCompleted,
                    notes = notes.trim(),
                    createdAt = createdAt
                )
            )
        }
    }

    fun toggleCompleted(item: CareScheduleModel) {
        viewModelScope.launch { repository.toggleCompleted(item) }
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
fun ScheduleScreen(
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCompleted by remember { mutableStateOf<Boolean?>(false) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CareScheduleModel?>(null) }

    val deletedMsg = stringResource(R.string.snackbar_deleted_undo)
    val undoLabel = stringResource(R.string.action_undo)
    val defaultTarget = stringResource(R.string.schedule_default_target)

    LaunchedEffect(Unit) {
        viewModel.undoEvent.collect { id ->
            val res = snackbarHostState.showSnackbar(deletedMsg, undoLabel, duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed) viewModel.undoArchive(id)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.schedule_title)) })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.schedule_add_title))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = showCompleted == false, onClick = { showCompleted = false }, label = { Text(stringResource(R.string.schedule_filter_pending)) })
                FilterChip(selected = showCompleted == true, onClick = { showCompleted = true }, label = { Text(stringResource(R.string.schedule_filter_done)) })
                FilterChip(selected = showCompleted == null, onClick = { showCompleted = null }, label = { Text(stringResource(R.string.action_filter_all)) })
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PythonCatalog.scheduleTaskTypes.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = if (selectedType == t) null else t },
                        label = { Text(t) }
                    )
                }
            }

            when (val state = uiState) {
                is ScheduleUiState.Loading -> LoadingView()
                is ScheduleUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeSchedules)
                is ScheduleUiState.Success -> {
                    val list = state.items.filter { item ->
                        (showCompleted == null || item.isCompleted == showCompleted) &&
                            (selectedType == null || item.taskType == selectedType)
                    }
                    if (list.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.CalendarMonth,
                            title = stringResource(R.string.schedule_empty_title),
                            subtitle = stringResource(R.string.schedule_empty_sub),
                            actionLabel = stringResource(R.string.schedule_add_title),
                            onAction = { showAdd = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(list, key = { it.id }) { item ->
                                val diff = DomainCalculators.daysUntil(item.scheduledDate)
                                val badgeText = when {
                                    item.isCompleted -> stringResource(R.string.schedule_completed)
                                    diff < 0 -> stringResource(R.string.schedule_overdue)
                                    diff == 0 -> stringResource(R.string.schedule_today)
                                    else -> stringResource(R.string.schedule_upcoming)
                                }
                                SwipeToDeleteItem(onSwipedDelete = { viewModel.archive(item.id) }) {
                                    ElevatedCard(
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { editingItem = item }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = item.isCompleted,
                                                onCheckedChange = { viewModel.toggleCompleted(item) }
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${item.taskType} • ${item.targetName.ifBlank { defaultTarget }} • ${DomainCalculators.formatDate(item.scheduledDate)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            StatusBadge(
                                                label = badgeText,
                                                isError = !item.isCompleted && diff < 0,
                                                isWarning = !item.isCompleted && diff == 0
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

    if (showAdd) {
        ScheduleFormDialog(
            initial = null,
            onDismiss = { showAdd = false },
            onSave = { title, type, target, date, notes ->
                viewModel.saveSchedule(0L, System.currentTimeMillis(), false, title, type, target, date, notes)
                showAdd = false
            }
        )
    }

    editingItem?.let { item ->
        ScheduleFormDialog(
            initial = item,
            onDismiss = { editingItem = null },
            onSave = { title, type, target, date, notes ->
                viewModel.saveSchedule(item.id, item.createdAt, item.isCompleted, title, type, target, date, notes)
                editingItem = null
            }
        )
    }
}

@Composable
private fun ScheduleFormDialog(
    initial: CareScheduleModel?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, String) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var type by remember(initial) { mutableStateOf(initial?.taskType ?: PythonCatalog.scheduleTaskTypes.first()) }
    var target by remember(initial) { mutableStateOf(initial?.targetName ?: "") }
    var date by remember(initial) { mutableLongStateOf(initial?.scheduledDate ?: System.currentTimeMillis()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var titleErr by remember { mutableStateOf<Int?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) stringResource(R.string.schedule_add_title)
                else stringResource(R.string.schedule_edit_title)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it; titleErr = null },
                    label = { Text(stringResource(R.string.schedule_field_title)) },
                    isError = titleErr != null, supportingText = titleErr?.let { { Text(stringResource(it)) } },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                AppDropdownField(
                    label = stringResource(R.string.schedule_field_type),
                    selectedValue = type,
                    options = PythonCatalog.scheduleTaskTypes,
                    onSelected = { type = it }
                )
                OutlinedTextField(
                    value = target, onValueChange = { target = it },
                    label = { Text(stringResource(R.string.schedule_field_target)) },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
                AppDatePickerField(stringResource(R.string.schedule_field_date), date, onDateSelected = { date = it })
                OutlinedTextField(
                    value = notes, onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.python_field_notes)) },
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank()) titleErr = R.string.val_required
                else onSave(title, type, target, date, notes)
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
