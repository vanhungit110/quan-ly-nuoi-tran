package com.nongnghiepviet.tranviet.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.domain.model.CareScheduleModel
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.InventoryRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeDashboardData(
    val pythonCount: Int = 0,
    val enclosureCount: Int = 0,
    val breedingCount: Int = 0,
    val lowStockCount: Int = 0,
    val largePythonCount: Int = 0,
    val dueSoonCount: Int = 0,
    val todayTasks: List<CareScheduleModel> = emptyList(),
    val last7DaysActivity: List<Int> = List(7) { 0 }
)

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val data: HomeDashboardData) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val pythonRepository: PythonRepository,
    private val enclosureRepository: EnclosureRepository,
    private val breedingRepository: BreedingRepository,
    private val inventoryRepository: InventoryRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
    }

    fun observeDashboard() {
        viewModelScope.launch {
            val countsFlow = combine(
                pythonRepository.getAll(),
                enclosureRepository.getCount(),
                breedingRepository.getCount(),
                inventoryRepository.getLowStockCount()
            ) { pythons, encCount, breedCount, lowStock ->
                listOf(pythons, encCount, breedCount, lowStock)
            }

            combine(
                countsFlow,
                scheduleRepository.getAll(),
                pythonRepository.getAllLogs()
            ) { counts, schedules, logs ->
                @Suppress("UNCHECKED_CAST")
                val pythons = counts[0] as List<com.nongnghiepviet.tranviet.domain.model.PythonModel>
                val encCount = counts[1] as Int
                val breedCount = counts[2] as Int
                val lowStock = counts[3] as Int
                val now = System.currentTimeMillis()

                val largeCount = pythons.count { DomainCalculators.requiresConstrictorSafetyWarning(it.lengthMeters) }
                val pendingSchedules = schedules.filter { !it.isCompleted }
                val dueSoon = pendingSchedules.count { DomainCalculators.daysUntil(it.scheduledDate, now) <= 3 }
                val todayTasks = pendingSchedules
                    .filter { DomainCalculators.daysUntil(it.scheduledDate, now) <= 0 }
                    .take(5)

                val last7 = MutableList(7) { 0 }
                logs.forEach { log ->
                    val diff = DomainCalculators.daysUntil(log.eventDate, now)
                    if (diff in -6..0) {
                        last7[6 + diff] = last7[6 + diff] + 1
                    }
                }

                HomeDashboardData(
                    pythonCount = pythons.size,
                    enclosureCount = encCount,
                    breedingCount = breedCount,
                    lowStockCount = lowStock,
                    largePythonCount = largeCount,
                    dueSoonCount = dueSoon,
                    todayTasks = todayTasks,
                    last7DaysActivity = last7
                )
            }
                .catch { e -> _uiState.value = HomeUiState.Error(e.message ?: "Lỗi tải bảng điều khiển") }
                .collect { data -> _uiState.value = HomeUiState.Success(data) }
        }
    }

    fun toggleTaskDone(task: CareScheduleModel) {
        viewModelScope.launch {
            scheduleRepository.toggleCompleted(task)
        }
    }
}

