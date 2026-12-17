package com.nongnghiepviet.tranviet.presentation.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import com.nongnghiepviet.tranviet.presentation.common.PythonIcon
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.CareScheduleModel
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.model.SupplyModel
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import com.nongnghiepviet.tranviet.presentation.common.EmptyStateView
import com.nongnghiepviet.tranviet.presentation.common.ItemCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class GlobalSearchResult(
    val pythons: List<PythonModel> = emptyList(),
    val enclosures: List<EnclosureModel> = emptyList(),
    val batches: List<BreedingBatchModel> = emptyList(),
    val supplies: List<SupplyModel> = emptyList(),
    val schedules: List<CareScheduleModel> = emptyList()
) {
    val isEmpty: Boolean
        get() = pythons.isEmpty() && enclosures.isEmpty() && batches.isEmpty() &&
            supplies.isEmpty() && schedules.isEmpty()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class GlobalSearchViewModel @Inject constructor(
    private val pythonRepo: PythonRepository,
    private val enclosureRepo: EnclosureRepository,
    private val breedingRepo: BreedingRepository,
    private val inventoryRepo: InventoryRepository,
    private val scheduleRepo: ScheduleRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val results: StateFlow<GlobalSearchResult> = _query
        .debounce(300)
        .flatMapLatest { q ->
            val trimmed = q.trim()
            if (trimmed.isEmpty()) {
                flowOf(GlobalSearchResult())
            } else {
                combine(
                    pythonRepo.search(trimmed),
                    enclosureRepo.search(trimmed),
                    breedingRepo.search(trimmed),
                    inventoryRepo.search(trimmed),
                    scheduleRepo.search(trimmed)
                ) { p, e, b, s, c ->
                    GlobalSearchResult(p, e, b, s, c)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSearchResult())

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    onBack: () -> Unit,
    onOpenPython: (Long) -> Unit,
    onOpenEnclosure: (Long) -> Unit,
    onOpenBreeding: (Long) -> Unit,
    onOpenOperations: () -> Unit,
    onOpenSchedule: () -> Unit,
    viewModel: GlobalSearchViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val result by viewModel.results.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.global_search_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateQuery,
                placeholder = { Text(stringResource(R.string.global_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateQuery("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            when {
                query.isBlank() -> {
                    EmptyStateView(
                        icon = Icons.Rounded.Search,
                        title = stringResource(R.string.global_search_title),
                        subtitle = stringResource(R.string.global_search_empty)
                    )
                }
                result.isEmpty -> {
                    EmptyStateView(
                        icon = Icons.Rounded.Search,
                        title = stringResource(R.string.global_search_title),
                        subtitle = stringResource(R.string.global_search_no_results)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (result.pythons.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.home_card_pythons),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(result.pythons, key = { "p_${it.id}" }) { p ->
                                ItemCard(
                                    title = "${p.name} (${p.code})",
                                    subtitle = "${p.genus} • ${p.species} • ${p.currentWeightKg} kg",
                                    leadingIcon = PythonIcon,
                                    badgeLabel = p.status,
                                    onClick = { onOpenPython(p.id) }
                                )
                            }
                        }
                        if (result.enclosures.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.home_card_enclosures),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(result.enclosures, key = { "e_${it.id}" }) { e ->
                                ItemCard(
                                    title = "${e.name} (${e.code})",
                                    subtitle = "${e.temperatureC}°C • ${e.humidityPercent}% • ${e.lockType}",
                                    leadingIcon = Icons.Rounded.GridView,
                                    badgeLabel = e.status,
                                    onClick = { onOpenEnclosure(e.id) }
                                )
                            }
                        }
                        if (result.batches.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.home_card_breeding),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(result.batches, key = { "b_${it.id}" }) { b ->
                                ItemCard(
                                    title = b.batchCode,
                                    subtitle = "${b.malePythonName} × ${b.femalePythonName} • ${b.totalEggs} trứng",
                                    leadingIcon = Icons.Rounded.Egg,
                                    badgeLabel = b.status,
                                    onClick = { onOpenBreeding(b.id) }
                                )
                            }
                        }
                        if (result.supplies.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.inventory_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(result.supplies, key = { "s_${it.id}" }) { s ->
                                ItemCard(
                                    title = s.name,
                                    subtitle = "${s.quantity} ${s.unit} • ${s.category}",
                                    leadingIcon = Icons.Rounded.Inventory2,
                                    badgeIsError = s.isLowStock,
                                    badgeLabel = if (s.isLowStock) stringResource(R.string.inventory_badge_low) else stringResource(R.string.inventory_badge_ok),
                                    onClick = onOpenOperations
                                )
                            }
                        }
                        if (result.schedules.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.schedule_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            items(result.schedules, key = { "c_${it.id}" }) { c ->
                                ItemCard(
                                    title = c.title,
                                    subtitle = "${c.taskType} • ${c.targetName}",
                                    leadingIcon = Icons.Rounded.CalendarMonth,
                                    onClick = onOpenSchedule
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

