package com.nongnghiepviet.tranviet.presentation.screens.python.list

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import com.nongnghiepviet.tranviet.presentation.common.PythonIcon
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
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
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

enum class PythonSortMode { NAME_ASC, NEWEST, WEIGHT_DESC, STATUS }

sealed class PythonListUiState {
    data object Loading : PythonListUiState()
    data class Success(val items: List<PythonModel>) : PythonListUiState()
    data class Error(val message: String) : PythonListUiState()
}

sealed class PythonListEffect {
    data class ShowUndoDelete(val deletedId: Long) : PythonListEffect()
    data class ShowMessage(val message: String) : PythonListEffect()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class PythonListViewModel @Inject constructor(
    private val repository: PythonRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenus = MutableStateFlow<String?>(null)
    val selectedGenus: StateFlow<String?> = _selectedGenus.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _sortMode = MutableStateFlow(PythonSortMode.NEWEST)
    val sortMode: StateFlow<PythonSortMode> = _sortMode.asStateFlow()

    private val _uiState = MutableStateFlow<PythonListUiState>(PythonListUiState.Loading)
    val uiState: StateFlow<PythonListUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<PythonListEffect>()
    val effect: SharedFlow<PythonListEffect> = _effect.asSharedFlow()

    init {
        observeList()
    }

    fun observeList() {
        viewModelScope.launch {
            combine(
                repository.getAll(),
                _searchQuery.debounce(300),
                _selectedGenus,
                _selectedStatus,
                _sortMode
            ) { all, query, genus, status, sort ->
                val q = query.trim().lowercase()
                all.filter { item ->
                    val matchQuery = q.isEmpty() ||
                        item.name.lowercase().contains(q) ||
                        item.code.lowercase().contains(q) ||
                        item.species.lowercase().contains(q) ||
                        item.genus.lowercase().contains(q)
                    val matchGenus = genus == null || item.genus == genus
                    val matchStatus = status == null || item.status == status
                    matchQuery && matchGenus && matchStatus
                }.let { filtered ->
                    when (sort) {
                        PythonSortMode.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
                        PythonSortMode.NEWEST -> filtered.sortedByDescending { it.updatedAt }
                        PythonSortMode.WEIGHT_DESC -> filtered.sortedByDescending { it.currentWeightKg }
                        PythonSortMode.STATUS -> filtered.sortedBy { it.status }
                    }
                }
            }
                .catch { e -> _uiState.value = PythonListUiState.Error(e.message ?: "Lỗi tải danh sách trăn") }
                .collect { list -> _uiState.value = PythonListUiState.Success(list) }
        }
    }

    fun onSearchChange(q: String) { _searchQuery.value = q }
    fun onSelectGenus(g: String?) { _selectedGenus.value = g }
    fun onSelectStatus(s: String?) { _selectedStatus.value = s }
    fun onSelectSort(mode: PythonSortMode) { _sortMode.value = mode }

    fun archivePython(id: Long) {
        viewModelScope.launch {
            repository.archive(id)
                .onSuccess { _effect.emit(PythonListEffect.ShowUndoDelete(id)) }
                .onFailure { _effect.emit(PythonListEffect.ShowMessage(it.message ?: "Lỗi xóa")) }
        }
    }

    fun undoArchive(id: Long) {
        viewModelScope.launch {
            repository.unarchive(id)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonListScreen(
    onOpenDetail: (Long) -> Unit,
    onAddNew: () -> Unit,
    viewModel: PythonListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedGenus by viewModel.selectedGenus.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val undoLabel = stringResource(R.string.action_undo)
    val deletedMsg = stringResource(R.string.snackbar_deleted_undo)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is PythonListEffect.ShowUndoDelete -> {
                    val res = snackbarHostState.showSnackbar(
                        message = deletedMsg,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.undoArchive(eff.deletedId)
                    }
                }
                is PythonListEffect.ShowMessage -> snackbarHostState.showSnackbar(eff.message)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.python_list_title)) },
                actions = {
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = stringResource(R.string.action_sort))
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_name_asc)) },
                                onClick = { viewModel.onSelectSort(PythonSortMode.NAME_ASC); sortMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_newest)) },
                                onClick = { viewModel.onSelectSort(PythonSortMode.NEWEST); sortMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_weight_desc)) },
                                onClick = { viewModel.onSelectSort(PythonSortMode.WEIGHT_DESC); sortMenuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_status)) },
                                onClick = { viewModel.onSelectSort(PythonSortMode.STATUS); sortMenuExpanded = false }
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text(stringResource(R.string.python_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Genus Filter Row (8 Pythonidae genera)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedGenus == null,
                    onClick = { viewModel.onSelectGenus(null) },
                    label = { Text(stringResource(R.string.action_filter_all)) }
                )
                PythonCatalog.genusNames.forEach { genus ->
                    FilterChip(
                        selected = selectedGenus == genus,
                        onClick = { viewModel.onSelectGenus(if (selectedGenus == genus) null else genus) },
                        label = { Text(genus) }
                    )
                }
            }

            // Status Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PythonCatalog.pythonStatuses.forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { viewModel.onSelectStatus(if (selectedStatus == status) null else status) },
                        label = { Text(status) }
                    )
                }
            }

            when (val state = uiState) {
                is PythonListUiState.Loading -> LoadingView()
                is PythonListUiState.Error -> ErrorBanner(
                    message = state.message,
                    onRetry = viewModel::observeList
                )
                is PythonListUiState.Success -> {
                    if (state.items.isEmpty()) {
                        val isFiltering = query.isNotBlank() || selectedGenus != null || selectedStatus != null
                        EmptyStateView(
                            icon = PythonIcon,
                            title = stringResource(R.string.python_empty_title),
                            subtitle = if (isFiltering) stringResource(R.string.python_empty_search)
                            else stringResource(R.string.python_empty_sub),
                            actionLabel = if (isFiltering) null else stringResource(R.string.action_add),
                            onAction = if (isFiltering) null else onAddNew
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                val isLarge = DomainCalculators.requiresConstrictorSafetyWarning(item.lengthMeters)
                                SwipeToDeleteItem(onSwipedDelete = { viewModel.archivePython(item.id) }) {
                                    ItemCard(
                                        title = "${item.name} (${item.code})",
                                        subtitle = "${item.genus} • ${item.species} • ${item.lengthMeters} m • ${item.currentWeightKg} kg",
                                        secondaryInfo = if (isLarge) "⚠ Trăn lớn ≥ 3m • Tuổi: ${DomainCalculators.calculateAgeLabel(item.birthDate)}"
                                        else "Tuổi: ${DomainCalculators.calculateAgeLabel(item.birthDate)}",
                                        leadingIcon = PythonIcon,
                                        badgeLabel = item.status,
                                        badgeIsWarning = item.status == "Sắp lột xác" || item.status == "Đang mang thai",
                                        badgeIsError = item.status == "Cần theo dõi",
                                        onClick = { onOpenDetail(item.id) }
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

