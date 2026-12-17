package com.nongnghiepviet.tranviet.presentation.screens.breeding.list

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
import androidx.compose.material.icons.rounded.Egg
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
import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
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

enum class BreedingSortMode { NAME_ASC, NEWEST, STATUS }

sealed class BreedingListUiState {
    data object Loading : BreedingListUiState()
    data class Success(val items: List<BreedingBatchModel>) : BreedingListUiState()
    data class Error(val message: String) : BreedingListUiState()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class BreedingListViewModel @Inject constructor(
    private val repository: BreedingRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _sort = MutableStateFlow(BreedingSortMode.NEWEST)

    private val _uiState = MutableStateFlow<BreedingListUiState>(BreedingListUiState.Loading)
    val uiState: StateFlow<BreedingListUiState> = _uiState.asStateFlow()

    private val _undoEvent = MutableSharedFlow<Long>()
    val undoEvent: SharedFlow<Long> = _undoEvent.asSharedFlow()

    init { observeList() }

    fun observeList() {
        viewModelScope.launch {
            combine(repository.getAll(), _query.debounce(300), _status, _sort) { all, q, st, sort ->
                val t = q.trim().lowercase()
                all.filter { b ->
                    val mQ = t.isEmpty() || b.batchCode.lowercase().contains(t) ||
                        b.malePythonName.lowercase().contains(t) || b.femalePythonName.lowercase().contains(t) ||
                        b.genus.lowercase().contains(t)
                    val mS = st == null || b.status == st
                    mQ && mS
                }.let { list ->
                    when (sort) {
                        BreedingSortMode.NAME_ASC -> list.sortedBy { it.batchCode.lowercase() }
                        BreedingSortMode.NEWEST -> list.sortedByDescending { it.updatedAt }
                        BreedingSortMode.STATUS -> list.sortedBy { it.status }
                    }
                }
            }
                .catch { e -> _uiState.value = BreedingListUiState.Error(e.message ?: "Lỗi tải ổ trứng") }
                .collect { _uiState.value = BreedingListUiState.Success(it) }
        }
    }

    fun updateQuery(v: String) { _query.value = v }
    fun selectStatus(s: String?) { _status.value = s }
    fun selectSort(m: BreedingSortMode) { _sort.value = m }
    fun archive(id: Long) { viewModelScope.launch { repository.archive(id).onSuccess { _undoEvent.emit(id) } } }
    fun undoArchive(id: Long) { viewModelScope.launch { repository.unarchive(id) } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedingListScreen(
    onBack: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    onAddNew: () -> Unit,
    viewModel: BreedingListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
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
                title = { Text(stringResource(R.string.breeding_list_title)) },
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
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_name_asc)) }, onClick = { viewModel.selectSort(BreedingSortMode.NAME_ASC); sortExpanded = false })
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_newest)) }, onClick = { viewModel.selectSort(BreedingSortMode.NEWEST); sortExpanded = false })
                            DropdownMenuItem(text = { Text(stringResource(R.string.sort_status)) }, onClick = { viewModel.selectSort(BreedingSortMode.STATUS); sortExpanded = false })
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
                value = query, onValueChange = viewModel::updateQuery,
                placeholder = { Text(stringResource(R.string.breeding_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateQuery("") }) { Icon(Icons.Rounded.Close, contentDescription = null) }
                    }
                },
                singleLine = true, shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = status == null, onClick = { viewModel.selectStatus(null) }, label = { Text(stringResource(R.string.action_filter_all)) })
                PythonCatalog.breedingStatuses.forEach { st ->
                    FilterChip(selected = status == st, onClick = { viewModel.selectStatus(if (status == st) null else st) }, label = { Text(st) })
                }
            }

            when (val state = uiState) {
                is BreedingListUiState.Loading -> LoadingView()
                is BreedingListUiState.Error -> ErrorBanner(state.message, onRetry = viewModel::observeList)
                is BreedingListUiState.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.Egg,
                            title = stringResource(R.string.breeding_empty_title),
                            subtitle = stringResource(R.string.breeding_empty_sub),
                            actionLabel = stringResource(R.string.action_add),
                            onAction = onAddNew
                        )
                    } else {
                        LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)) {
                            items(state.items, key = { it.id }) { b ->
                                val hatchPct = DomainCalculators.calculateHatchRatePercent(b.fertileEggs, b.hatchedCount).toInt()
                                SwipeToDeleteItem(onSwipedDelete = { viewModel.archive(b.id) }) {
                                    ItemCard(
                                        title = "${b.batchCode} (${b.genus})",
                                        subtitle = "${b.malePythonName} × ${b.femalePythonName} • ${b.fertileEggs}/${b.totalEggs} trứng hữu thụ",
                                        secondaryInfo = "Nở: ${b.hatchedCount} con ($hatchPct%) • Ấp ${b.incubationTempC}°C",
                                        leadingIcon = Icons.Rounded.Egg,
                                        badgeLabel = b.status,
                                        badgeIsWarning = b.status == "Đang ấp",
                                        onClick = { onOpenDetail(b.id) }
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

