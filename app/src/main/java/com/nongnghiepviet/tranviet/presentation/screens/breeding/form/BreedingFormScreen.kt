package com.nongnghiepviet.tranviet.presentation.screens.breeding.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.nongnghiepviet.tranviet.domain.model.BreedingBatchModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.BreedingRepository
import com.nongnghiepviet.tranviet.domain.util.DomainCalculators
import com.nongnghiepviet.tranviet.presentation.common.AppDatePickerField
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.ConfirmDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BreedingFormState(
    val id: Long = 0L,
    val batchCode: String = "",
    val maleName: String = "",
    val femaleName: String = "",
    val genus: String = PythonCatalog.genusNames.first(),
    val matingDate: Long = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000L,
    val layDate: Long = System.currentTimeMillis(),
    val totalEggsText: String = "0",
    val fertileEggsText: String = "0",
    val hatchedText: String = "0",
    val tempText: String = "31.5",
    val status: String = PythonCatalog.breedingStatuses[1],
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val isDirty: Boolean = false,
    val codeError: Int? = null,
    val maleError: Int? = null,
    val femaleError: Int? = null,
    val layDateError: Int? = null,
    val totalError: Int? = null,
    val fertileError: Int? = null,
    val hatchedError: Int? = null,
    val tempError: Int? = null
)

@HiltViewModel
class BreedingFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BreedingRepository
) : ViewModel() {

    private val editId: Long = savedStateHandle["batchId"] ?: 0L
    private val _state = MutableStateFlow(BreedingFormState())
    val state: StateFlow<BreedingFormState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    init {
        if (editId > 0L) {
            viewModelScope.launch {
                repository.getById(editId).onSuccess { b ->
                    if (b != null) {
                        _state.update {
                            it.copy(
                                id = b.id, batchCode = b.batchCode,
                                maleName = b.malePythonName, femaleName = b.femalePythonName,
                                genus = b.genus, matingDate = b.matingDate,
                                layDate = b.layDate ?: System.currentTimeMillis(),
                                totalEggsText = b.totalEggs.toString(),
                                fertileEggsText = b.fertileEggs.toString(),
                                hatchedText = b.hatchedCount.toString(),
                                tempText = b.incubationTempC.toString(),
                                status = b.status, notes = b.notes, createdAt = b.createdAt,
                                isDirty = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateCode(v: String) = _state.update { it.copy(batchCode = v, codeError = null, isDirty = true) }
    fun updateMale(v: String) = _state.update { it.copy(maleName = v, maleError = null, isDirty = true) }
    fun updateFemale(v: String) = _state.update { it.copy(femaleName = v, femaleError = null, isDirty = true) }
    fun updateGenus(v: String) = _state.update { it.copy(genus = v, isDirty = true) }
    fun updateMatingDate(v: Long) = _state.update { it.copy(matingDate = v, isDirty = true) }
    fun updateLayDate(v: Long) = _state.update {
        val err = if (DomainCalculators.isBirthDateValid(v)) null else R.string.val_future_date
        it.copy(layDate = v, layDateError = err, isDirty = true)
    }
    fun updateTotalEggs(v: String) = _state.update { it.copy(totalEggsText = v, totalError = null, isDirty = true) }
    fun updateFertileEggs(v: String) = _state.update { it.copy(fertileEggsText = v, fertileError = null, isDirty = true) }
    fun updateHatched(v: String) = _state.update { it.copy(hatchedText = v, hatchedError = null, isDirty = true) }
    fun updateTemp(v: String) = _state.update { it.copy(tempText = v, tempError = null, isDirty = true) }
    fun updateStatus(v: String) = _state.update { it.copy(status = v, isDirty = true) }
    fun updateNotes(v: String) = _state.update { it.copy(notes = v, isDirty = true) }

    fun save() {
        val s = _state.value
        val codeErr = if (s.batchCode.isBlank()) R.string.val_required else null
        val maleErr = if (s.maleName.isBlank()) R.string.val_required else null
        val femaleErr = if (s.femaleName.isBlank()) R.string.val_required else null
        val layErr = if (!DomainCalculators.isBirthDateValid(s.layDate)) R.string.val_future_date else null

        val total = s.totalEggsText.toIntOrNull()
        val totalErr = when {
            total == null -> R.string.val_number_invalid
            total < 0 -> R.string.val_number_negative
            else -> null
        }
        val fertile = s.fertileEggsText.toIntOrNull()
        val fertileErr = when {
            fertile == null -> R.string.val_number_invalid
            fertile < 0 -> R.string.val_number_negative
            total != null && fertile > total -> R.string.val_fertile_exceeds_total
            else -> null
        }
        val hatched = s.hatchedText.toIntOrNull()
        val hatchedErr = when {
            hatched == null -> R.string.val_number_invalid
            hatched < 0 -> R.string.val_number_negative
            fertile != null && hatched > fertile -> R.string.val_hatched_exceeds_fertile
            else -> null
        }
        val temp = s.tempText.replace(',', '.').toDoubleOrNull()
        val tempErr = when {
            temp == null -> R.string.val_number_invalid
            temp !in 15.0..45.0 -> R.string.val_temp_range
            else -> null
        }

        if (listOf(codeErr, maleErr, femaleErr, layErr, totalErr, fertileErr, hatchedErr, tempErr).any { it != null }) {
            _state.update {
                it.copy(
                    codeError = codeErr, maleError = maleErr, femaleError = femaleErr,
                    layDateError = layErr, totalError = totalErr, fertileError = fertileErr,
                    hatchedError = hatchedErr, tempError = tempErr
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.save(
                BreedingBatchModel(
                    id = s.id, batchCode = s.batchCode.trim(),
                    malePythonName = s.maleName.trim(), femalePythonName = s.femaleName.trim(),
                    genus = s.genus, matingDate = s.matingDate, layDate = s.layDate,
                    expectedHatchDate = DomainCalculators.calculateExpectedHatchDate(s.layDate),
                    totalEggs = total!!, fertileEggs = fertile!!, hatchedCount = hatched!!,
                    incubationTempC = temp!!, status = s.status, notes = s.notes.trim(),
                    createdAt = s.createdAt
                )
            ).onSuccess {
                _state.update { it.copy(isLoading = false, isDirty = false) }
                _saved.emit(Unit)
            }.onFailure { _state.update { it.copy(isLoading = false) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedingFormScreen(
    onBack: () -> Unit,
    viewModel: BreedingFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDiscard by remember { mutableStateOf(false) }
    val handleBack = { if (state.isDirty) showDiscard = true else onBack() }

    BackHandler(onBack = handleBack)
    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (state.id == 0L) stringResource(R.string.breeding_form_add_title)
                        else stringResource(R.string.breeding_form_edit_title)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.batchCode, onValueChange = viewModel::updateCode,
                label = { Text(stringResource(R.string.breeding_field_code)) },
                isError = state.codeError != null, supportingText = state.codeError?.let { { Text(stringResource(it)) } },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            AppDropdownField(stringResource(R.string.python_field_genus), state.genus, PythonCatalog.genusNames, viewModel::updateGenus)
            OutlinedTextField(
                value = state.maleName, onValueChange = viewModel::updateMale,
                label = { Text(stringResource(R.string.breeding_field_male)) },
                isError = state.maleError != null, supportingText = state.maleError?.let { { Text(stringResource(it)) } },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.femaleName, onValueChange = viewModel::updateFemale,
                label = { Text(stringResource(R.string.breeding_field_female)) },
                isError = state.femaleError != null, supportingText = state.femaleError?.let { { Text(stringResource(it)) } },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            AppDatePickerField(stringResource(R.string.breeding_field_mating_date), state.matingDate, onDateSelected = viewModel::updateMatingDate)
            AppDatePickerField(
                stringResource(R.string.breeding_field_lay_date), state.layDate,
                errorText = state.layDateError?.let { stringResource(it) },
                onDateSelected = viewModel::updateLayDate
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.totalEggsText, onValueChange = viewModel::updateTotalEggs,
                    label = { Text(stringResource(R.string.breeding_field_total_eggs)) },
                    isError = state.totalError != null, supportingText = state.totalError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.fertileEggsText, onValueChange = viewModel::updateFertileEggs,
                    label = { Text(stringResource(R.string.breeding_field_fertile_eggs)) },
                    isError = state.fertileError != null, supportingText = state.fertileError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.hatchedText, onValueChange = viewModel::updateHatched,
                    label = { Text(stringResource(R.string.breeding_field_hatched)) },
                    isError = state.hatchedError != null, supportingText = state.hatchedError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.tempText, onValueChange = viewModel::updateTemp,
                    label = { Text(stringResource(R.string.breeding_field_temp)) },
                    isError = state.tempError != null, supportingText = state.tempError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
            }
            AppDropdownField(stringResource(R.string.breeding_field_status), state.status, PythonCatalog.breedingStatuses, viewModel::updateStatus)
            OutlinedTextField(
                value = state.notes, onValueChange = viewModel::updateNotes,
                label = { Text(stringResource(R.string.python_field_notes)) },
                minLines = 3, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = viewModel::save, enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                else Text(stringResource(R.string.action_save))
            }
        }
    }

    if (showDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_discard_title),
            message = stringResource(R.string.dialog_discard_message),
            confirmText = stringResource(R.string.dialog_discard_confirm),
            isDestructive = true,
            onConfirm = { showDiscard = false; onBack() },
            onDismiss = { showDiscard = false }
        )
    }
}

