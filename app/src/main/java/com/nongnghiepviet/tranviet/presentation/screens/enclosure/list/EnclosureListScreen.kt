package com.nongnghiepviet.tranviet.presentation.screens.enclosure.list

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ErrorBanner
import com.nongnghiepviet.tranviet.presentation.common.ItemCard
import com.nongnghiepviet.tranviet.presentation.common.LoadingView
import com.nongnghiepviet.tranviet.presentation.common.SwipeToDeleteItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class EnclosureSortMode { NAME_ASC, NEWEST, STATUS }

sealed class EnclosureListUiState {
    data object Loading : EnclosureListUiState()
    data class Success(val items: List<EnclosureModel>) : EnclosureListUiState()
    data class Error(val message: String) : EnclosureListUiState()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class EnclosureListViewModel @Inject constructor(
    private val repository: EnclosureRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _sortMode = MutableStateFlow(EnclosureSortMode.NEWEST)
    private val _uiState = MutableStateFlow<EnclosureListUiState>(EnclosureListUiState.Loading)
    val uiState: StateFlow<EnclosureListUiState> = _uiState.asStateFlow()

    private val _undoEvent = MutableSharedFlow<Long>()
    val undoEvent: SharedFlow<Long> = _undoEvent.asSharedFlow()

    init {
        observeList()
    }

    fun observeList() {
        viewModelScope.launch {
            combine(
                repository.getAll(),
                _query.debounce(300),
                _selectedStatus,
                _sortMode
            ) { all, q, status, sort ->
                val trimmed = q.trim().lowercase()
                all.filter { item ->
                    val mQ = trimmed.isEmpty() || item.name.lowercase().contains(trimmed) || item.code.lowercase().contains(trimmed)
                    val mS = status == null || item.status == status
                    mQ && mS
                }.let { list ->
                    when (sort) {
                        EnclosureSortMode.NAME_ASC -> list.sortedBy { it.name.lowercase() }
                        EnclosureSortMode.NEWEST -> list.sortedByDescending { it.updatedAt }
                        EnclosureSortMode.STATUS -> list.sortedBy { it.status }
                    }
                }
            }
                .catch { e -> _uiState.value = EnclosureListUiState.Error(e.message ?: "Lỗi tải danh sách chuồng") }
                .collect { _uiState.value = EnclosureListUiState.Success(it) }
        }
    }

    fun updateQuery(v: String) { _query.value = v }
    fun selectStatus(s: String?) { _selectedStatus.value = s }
    fun selectSort(m: EnclosureSortMode) { _sortMode.value = m }

    fun archive(id: Long) {
        viewModelScope.launch {
            repository.archive(id).onSuccess { _undoEvent.emit(id) }
        }
    }

    fun undoArchive(id: Long) {
        viewModelScope.launch { repository.unarchive(id) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnclosureListScreen(
    onBack: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    onAddNew: () -> Unit,
    viewModel: EnclosureListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sortExpanded by remember { mutableStateOf(false) }

    val deletedMsg = stringResource(R.string.snackbar_deleted_undo)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(Unit) {
        viewModel.undoEvent.collect { id ->
            val res = snackbarHostState.showSnackbar(deletedMsg, undoLabel, duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed) viewModel.undoArchive(id)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.enclosure_list_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { sortExpanded = true }) {
                            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = stringResource(R.string.action_sort))
                        }
                        DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_name_asc)) }, onClick = { viewModel.selectSort(EnclosureSortMode.NAME_ASC); sortExpanded = false })
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_newest)) }, onClick = { viewModel.selectSort(EnclosureSortMode.NEWEST); sortExpanded = false })
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_status)) }, onClick = { viewModel.selectSort(EnclosureSortMode.STATUS); sortExpanded = false })
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNew,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateQuery,
                placeholder = { Text(stringResource(R.string.enclosure_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateQuery("") }) {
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
                    selected = selectedStatus == null,
                    onClick = { viewModel.selectStatus(null) },
                    label = { Text(stringResource(R.string.action_filter_all)) }
                )
                PythonCatalog.enclosureStatuses.forEach { st ->
                    FilterChip(
                        selected = selectedStatus == st,
                        onClick = { viewModel.selectStatus(if (selectedStatus == st) null else st) },
                        label = { Text(st) }
                    )
                }
            }

            when (val state = uiState) {
                is EnclosureListUiState.Loading -> LoadingView()
                is EnclosureListUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeList)
                is EnclosureListUiState.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.GridView,
                            title = stringResource(R.string.enclosure_empty_title),
                            subtitle = stringResource(R.string.enclosure_empty_sub),
                            actionLabel = stringResource(R.string.action_add),
                            onAction = onAddNew
                        )
                    } else {
                        LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)) {
                            items(state.items, key = { it.id }) { enc ->
                                SwipeToDeleteItem(onSwipedDelete = { viewModel.archive(enc.id) }) {
                                    ItemCard(
                                        title = "${enc.name} (${enc.code})",
                                        subtitle = "${enc.temperatureC}°C • Ẩm ${enc.humidityPercent}% • ${enc.lockType}",
                                        secondaryInfo = if (enc.safetyVerified) "✓ Đã kiểm tra chống thoát" else "⚠ Chưa xác nhận chốt an toàn",
                                        leadingIcon = Icons.Rounded.GridView,
                                        badgeLabel = enc.status,
                                        badgeIsError = enc.status == "Cần bảo trì" || !enc.safetyVerified,
                                        onClick = { onOpenDetail(enc.id) }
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

