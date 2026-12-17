package com.nongnghiepviet.tranviet.presentation.screens.python.form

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.model.PythonModel
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.domain.repository.PythonRepository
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

data class PythonFormState(
    val id: Long = 0L,
    val code: String = "",
    val name: String = "",
    val genus: String = PythonCatalog.genusNames.first(),
    val species: String = "Trăn gấm",
    val gender: String = PythonCatalog.genders.first(),
    val birthDate: Long = System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000L,
    val initialWeightText: String = "",
    val currentWeightText: String = "",
    val lengthText: String = "",
    val enclosureId: Long? = null,
    val status: String = PythonCatalog.pythonStatuses.first(),
    val notes: String = "",
    val enclosures: List<EnclosureModel> = emptyList(),
    val isLoading: Boolean = false,
    val isDirty: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    // Validation errors
    val nameError: Int? = null,
    val codeError: Int? = null,
    val speciesError: Int? = null,
    val birthDateError: Int? = null,
    val initialWeightError: Int? = null,
    val currentWeightError: Int? = null,
    val lengthError: Int? = null
)

sealed class PythonFormEffect {
    data object Saved : PythonFormEffect()
    data class ShowError(val msg: String) : PythonFormEffect()
}

@HiltViewModel
class PythonFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val pythonRepository: PythonRepository,
    private val enclosureRepository: EnclosureRepository
) : ViewModel() {

    private val editId: Long = savedStateHandle["pythonId"] ?: 0L

    private val _state = MutableStateFlow(PythonFormState())
    val state: StateFlow<PythonFormState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<PythonFormEffect>()
    val effect: SharedFlow<PythonFormEffect> = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            enclosureRepository.getAll().collect { list ->
                _state.update { it.copy(enclosures = list) }
            }
        }
        if (editId > 0L) {
            viewModelScope.launch {
                pythonRepository.getById(editId).onSuccess { p ->
                    if (p != null) {
                        _state.update {
                            it.copy(
                                id = p.id,
                                code = p.code,
                                name = p.name,
                                genus = p.genus,
                                species = p.species,
                                gender = p.gender,
                                birthDate = p.birthDate,
                                initialWeightText = p.initialWeightKg.toString(),
                                currentWeightText = p.currentWeightKg.toString(),
                                lengthText = p.lengthMeters.toString(),
                                enclosureId = p.enclosureId,
                                status = p.status,
                                notes = p.notes,
                                createdAt = p.createdAt,
                                isDirty = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateCode(v: String) = _state.update { it.copy(code = v, codeError = null, isDirty = true) }
    fun updateName(v: String) = _state.update { it.copy(name = v, nameError = null, isDirty = true) }
    fun updateGenus(v: String) = _state.update { it.copy(genus = v, isDirty = true) }
    fun updateSpecies(v: String) = _state.update { it.copy(species = v, speciesError = null, isDirty = true) }
    fun updateGender(v: String) = _state.update { it.copy(gender = v, isDirty = true) }
    fun updateBirthDate(v: Long) = _state.update {
        val err = if (DomainCalculators.isBirthDateValid(v)) null else R.string.val_future_date
        it.copy(birthDate = v, birthDateError = err, isDirty = true)
    }
    fun updateInitialWeight(v: String) = _state.update { it.copy(initialWeightText = v, initialWeightError = null, isDirty = true) }
    fun updateCurrentWeight(v: String) = _state.update { it.copy(currentWeightText = v, currentWeightError = null, isDirty = true) }
    fun updateLength(v: String) = _state.update { it.copy(lengthText = v, lengthError = null, isDirty = true) }
    fun updateEnclosure(id: Long?) = _state.update { it.copy(enclosureId = id, isDirty = true) }
    fun updateStatus(v: String) = _state.update { it.copy(status = v, isDirty = true) }
    fun updateNotes(v: String) = _state.update { it.copy(notes = v, isDirty = true) }

    fun save() {
        val s = _state.value
        val nameErr = if (s.name.trim().isEmpty()) R.string.val_required else null
        val codeErr = if (s.code.trim().isEmpty()) R.string.val_required else null
        val speciesErr = if (s.species.trim().isEmpty()) R.string.val_required else null
        val birthErr = if (!DomainCalculators.isBirthDateValid(s.birthDate)) R.string.val_future_date else null

        val initW = s.initialWeightText.replace(',', '.').toDoubleOrNull()
        val initWErr = when {
            initW == null -> R.string.val_number_invalid
            initW < 0.0 -> R.string.val_number_negative
            else -> null
        }

        val curW = s.currentWeightText.replace(',', '.').toDoubleOrNull()
        val curWErr = when {
            curW == null -> R.string.val_number_invalid
            curW < 0.0 -> R.string.val_number_negative
            else -> null
        }

        val len = s.lengthText.replace(',', '.').toDoubleOrNull()
        val lenErr = when {
            len == null -> R.string.val_number_invalid
            len < 0.0 -> R.string.val_number_negative
            else -> null
        }

        if (listOf(nameErr, codeErr, speciesErr, birthErr, initWErr, curWErr, lenErr).any { it != null }) {
            _state.update {
                it.copy(
                    nameError = nameErr,
                    codeError = codeErr,
                    speciesError = speciesErr,
                    birthDateError = birthErr,
                    initialWeightError = initWErr,
                    currentWeightError = curWErr,
                    lengthError = lenErr
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val model = PythonModel(
                id = s.id,
                code = s.code.trim(),
                name = s.name.trim(),
                genus = s.genus,
                species = s.species.trim(),
                gender = s.gender,
                birthDate = s.birthDate,
                initialWeightKg = initW!!,
                currentWeightKg = curW!!,
                lengthMeters = len!!,
                enclosureId = s.enclosureId,
                status = s.status,
                notes = s.notes.trim(),
                createdAt = s.createdAt
            )
            pythonRepository.save(model)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, isDirty = false) }
                    _effect.emit(PythonFormEffect.Saved)
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false) }
                    _effect.emit(PythonFormEffect.ShowError(e.message ?: "Lỗi lưu dữ liệu"))
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonFormScreen(
    onBack: () -> Unit,
    viewModel: PythonFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val handleBack = {
        if (state.isDirty) showDiscardDialog = true else onBack()
    }

    BackHandler(onBack = handleBack)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { eff ->
            when (eff) {
                is PythonFormEffect.Saved -> onBack()
                is PythonFormEffect.ShowError -> snackbarHostState.showSnackbar(eff.msg)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (state.id == 0L) stringResource(R.string.python_form_add_title)
                        else stringResource(R.string.python_form_edit_title)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.code,
                onValueChange = viewModel::updateCode,
                label = { Text(stringResource(R.string.python_field_code)) },
                isError = state.codeError != null,
                supportingText = state.codeError?.let { { Text(stringResource(it)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                label = { Text(stringResource(R.string.python_field_name)) },
                isError = state.nameError != null,
                supportingText = state.nameError?.let { { Text(stringResource(it)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            AppDropdownField(
                label = stringResource(R.string.python_field_genus),
                selectedValue = state.genus,
                options = PythonCatalog.genusNames,
                onSelected = viewModel::updateGenus
            )
            OutlinedTextField(
                value = state.species,
                onValueChange = viewModel::updateSpecies,
                label = { Text(stringResource(R.string.python_field_species)) },
                isError = state.speciesError != null,
                supportingText = state.speciesError?.let { { Text(stringResource(it)) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            AppDropdownField(
                label = stringResource(R.string.python_field_gender),
                selectedValue = state.gender,
                options = PythonCatalog.genders,
                onSelected = viewModel::updateGender
            )
            AppDatePickerField(
                label = stringResource(R.string.python_field_birth_date),
                dateMillis = state.birthDate,
                errorText = state.birthDateError?.let { stringResource(it) },
                onDateSelected = viewModel::updateBirthDate
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.initialWeightText,
                    onValueChange = viewModel::updateInitialWeight,
                    label = { Text(stringResource(R.string.python_field_initial_weight)) },
                    isError = state.initialWeightError != null,
                    supportingText = state.initialWeightError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.currentWeightText,
                    onValueChange = viewModel::updateCurrentWeight,
                    label = { Text(stringResource(R.string.python_field_current_weight)) },
                    isError = state.currentWeightError != null,
                    supportingText = state.currentWeightError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            val initVal = state.initialWeightText.replace(',', '.').toDoubleOrNull()
            val curVal = state.currentWeightText.replace(',', '.').toDoubleOrNull()
            if (initVal != null && curVal != null && DomainCalculators.isWeightDropWarning(initVal, curVal)) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Text(
                        text = stringResource(R.string.val_weight_drop_warning),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = state.lengthText,
                onValueChange = viewModel::updateLength,
                label = { Text(stringResource(R.string.python_field_length)) },
                isError = state.lengthError != null,
                supportingText = state.lengthError?.let { { Text(stringResource(it)) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            AppDropdownField(
                label = stringResource(R.string.python_field_status),
                selectedValue = state.status,
                options = PythonCatalog.pythonStatuses,
                onSelected = viewModel::updateStatus
            )

            val noEncLabel = stringResource(R.string.python_no_enclosure)
            val encOptions = listOf(noEncLabel) + state.enclosures.map { "${it.name} (${it.code})" }
            val currentEncLabel = state.enclosures.firstOrNull { it.id == state.enclosureId }
                ?.let { "${it.name} (${it.code})" } ?: noEncLabel
            AppDropdownField(
                label = stringResource(R.string.python_field_enclosure),
                selectedValue = currentEncLabel,
                options = encOptions,
                onSelected = { label ->
                    val found = state.enclosures.firstOrNull { "${it.name} (${it.code})" == label }
                    viewModel.updateEnclosure(found?.id)
                }
            )

            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::updateNotes,
                label = { Text(stringResource(R.string.python_field_notes)) },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = viewModel::save,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_discard_title),
            message = stringResource(R.string.dialog_discard_message),
            confirmText = stringResource(R.string.dialog_discard_confirm),
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

